package io.github.twyora.douyinenhancer.hook.feed

import android.app.Activity
import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.invokeStaticMethod
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

@HookOnMainProcess
object FeedAutoPlayHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.feed.autoPlayOnStartup.value) {
            YLog.info("$TAG: auto-play on startup is disabled, skipping hook")
            return
        }

        installAutoPlayOnStartupHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install auto-play on startup hook", throwable)
        }
    }

    private fun installAutoPlayOnStartupHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        val bridge = douyin.feedAutoPlayBridge
        val service = requireNotNull(bridge.selfClass)
        val mainActivity = requireNotNull(douyin.mainActivity.selfClass)
        val onResume = mainActivity.resolveMethod(douyin.mainActivity.onResume().copy(parameters = emptyList()))
        require(onResume.self.declaringClass == mainActivity && onResume.self.returnType == Void.TYPE)

        onResume.intercept {
            val result = proceed()
            val activity = instance as Activity
            if (activity.isFinishing || activity.isDestroyed) return@intercept result

            // Only the first resume should change playback. Respect later changes from the long-press panel.
            removeSelf()
            if (service.invokeStaticMethod<Boolean>(bridge.isEnabled(), activity) != false) return@intercept result

            if (service.invokeStaticMethod<Boolean>(bridge.toggle(), activity) != true) {
                YLog.warn("$TAG: auto-play was not enabled on startup")
            }
            result
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to enable auto-play on startup", throwable)
            }
        }
    }
}
