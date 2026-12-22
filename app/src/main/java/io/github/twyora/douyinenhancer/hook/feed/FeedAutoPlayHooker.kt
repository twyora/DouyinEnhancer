package io.github.twyora.douyinenhancer.hook.feed

import android.app.Activity
import com.highcapable.yukihookapi.extension.kavaref.intercept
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
        if (!ConfigManager.feed.autoPlayOnStartup.value) return

        runCatching {
            val bridge = douyin.feedAutoPlayBridge
            val service = requireNotNull(bridge.selfClass)
            val mainActivity = requireNotNull(douyin.mainActivity.selfClass)
            val onResume = mainActivity.resolveMethod(douyin.mainActivity.onResume())
            require(onResume.self.declaringClass == mainActivity) { "Host MainActivity does not declare onResume" }

            onResume.intercept {
                val result = proceed()
                val activity = instance as Activity
                if (activity.isFinishing || activity.isDestroyed) return@intercept result

                // Leave subsequent resumes and manual changes entirely to the host.
                runCatching {
                    removeSelf()
                    if (service.invokeStaticMethod<Boolean>(bridge.isEnabled(), activity) == false) {
                        // The long-press panel uses this bridge for both native and KMP playback.
                        check(service.invokeStaticMethod<Boolean>(bridge.toggle(), activity) == true) {
                            "Host auto-play bridge did not confirm activation"
                        }
                    }
                }.onFailure {
                    YLog.error("$TAG: failed to enable feed auto-play on startup", it)
                }
                result
            }
        }.onFailure {
            YLog.error("$TAG: failed to install feed auto-play hook", it)
        }
    }
}
