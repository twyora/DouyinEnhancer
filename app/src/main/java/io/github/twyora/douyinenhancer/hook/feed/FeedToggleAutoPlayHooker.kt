package io.github.twyora.douyinenhancer.hook.feed

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.invokeStaticMethod
import io.github.twyora.douyinenhancer.utils.Reflect.invokeStaticMethodOnly
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

/**
 * #315: Toggles autoplay once after the host MainActivity resumes.
 */
@HookOnMainProcess
object FeedToggleAutoPlayHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.feed.toggleAutoPlay.value) {
            YLog.info("$TAG: autoplay toggle on startup is disabled, skipping hook")
            return
        }

        installAutoPlayToggleOnStartupHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install autoplay toggle on startup hook", throwable)
        }
    }

    private fun installAutoPlayToggleOnStartupHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.mainActivity.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.mainActivity.onResume()
        ).intercept {
            val result = proceed()

            removeSelf {
                check(it) {
                    "failed to remove self hook before toggling"
                }

                YLog.info("$TAG: removed self hook to prevent repeated toggling")
            }

            // On host versions >= 400301, autoplay gains a KMP branch alongside the native
            // branch, and both are dispatched by FeedAutoPlayBridge.
            if (douyin.hostVersionCode() >= 400301) {
                val enabled = requireNotNull(douyin.feedAutoPlayBridge.selfClass).invokeStaticMethod(
                    douyin.feedAutoPlayBridge.toggle(),
                    instance
                )

                YLog.info("$TAG: toggled autoplay, enabled=$enabled")
            } else {
                val autoPlayViewModel = douyin.autoPlayViewModelProvider.selfClass?.invokeStaticMethod(
                    douyin.autoPlayViewModelProvider.of(),
                    instance
                ) ?: run {
                    YLog.error("$TAG: autoplay viewmodel is null")
                    return@intercept result
                }

                requireNotNull(douyin.autoPlayViewModel.selfClass).invokeStaticMethodOnly(
                    douyin.autoPlayViewModel.toggle(),
                    autoPlayViewModel
                )

                YLog.info("$TAG: toggled autoplay")
            }

            result
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to toggle autoplay on startup", throwable)
            }
        }
    }
}
