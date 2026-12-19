package io.github.twyora.douyinenhancer.hook.ui

import android.view.View
import androidx.collection.ArraySet
import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

@HookOnMainProcess
object DanmakuViewHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    private val danmakuViewIds = ArraySet<Int>().apply {
        add(View.generateViewId())
    }

    override fun onHook() {
        if (!ConfigManager.ui.keepDanmakuVisible.value) {
            YLog.info("$TAG: keep danmaku visible disabled, skipping hook")
            return
        }
        installAssignDanmakuViewIdHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install danmaku view id assignment hook", throwable)
        }
        installBlockDanmakuContainerVisibilityChangeHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install block danmaku container visibility change hook", throwable)
        }
    }

    private fun installAssignDanmakuViewIdHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.danmakuView.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.danmakuView.onAttachedToWindow()
        ).intercept {
            val result = proceed()

            val danmakuView = instanceOrNull<View>() ?: run {
                YLog.error("$TAG: ${instance::class.qualifiedName} is not View")
                return@intercept result
            }

            if (danmakuView.id == View.NO_ID) {
                val danmakuViewId = danmakuViewIds.first()
                YLog.info("$TAG: assign danmaku view ID ($danmakuViewId) to the view without an ID")
                danmakuView.id = danmakuViewId
            } else {
                YLog.info("$TAG: collect existing danmaku view id(${danmakuView.id})")
                danmakuViewIds.add(danmakuView.id)
            }
            result
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to assign danmaku view id", throwable)
            }
        }
    }

    private fun installBlockDanmakuContainerVisibilityChangeHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.cleanModePresenter.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.cleanModePresenter.manageViewVisibility()
        ).intercept {
            val managedView = args.firstNotNullOfOrNull {
                it as? View
            } ?: run {
                YLog.error("$TAG: managed view not found in argument list")
                return@intercept proceed()
            }

            YLog.debug("$TAG: danmaku view ids: $danmakuViewIds")
            if (danmakuViewIds.none {
                    managedView.findViewById<View?>(it) != null
                }
            ) {
                YLog.warn("$TAG: no danmaku view found in managed view")
                return@intercept proceed()
            }

            YLog.info(
                "$TAG: ${managedView::class.qualifiedName}{id=0x${managedView.id.toString(16)}} is" +
                    " a danmaku view container; will intercept to block visibility state change"
            )
            null
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to block danmaku container visibility change", throwable)
            }
        }
    }
}
