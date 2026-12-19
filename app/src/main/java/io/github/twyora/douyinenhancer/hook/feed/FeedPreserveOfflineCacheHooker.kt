package io.github.twyora.douyinenhancer.hook.feed

import com.highcapable.kavaref.extension.createInstance
import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.DouyinPackage
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

/**
 * This hook prevents saved content from being marked invalid and removed by the host.
 */
@HookOnMainProcess
object FeedPreserveOfflineCacheHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.save.preserveOfflineCache.value) {
            YLog.info("$TAG: preserve offline cache is disabled, skipping hook")
            return
        }

        installPreserveOfflineCacheHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install preserve offline cache hook", throwable)
        }
    }

    private fun installPreserveOfflineCacheHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.safetyControlManager.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.safetyControlManager.requestVideoSafetyCheck()
        ).intercept {
            val safetyCheckResponse = proceed<Any?>()
            YLog.debug("$TAG: safety check response: $safetyCheckResponse")

            val scene = args.firstNotNullOfOrNull {
                it as? String
            }
            if (scene != DouyinPackage.SafetyControlManagerModule.OFFLINE_CENTER) {
                return@intercept safetyCheckResponse
            }

            val emptyResponse = runCatching {
                // Maintaining the proto definition for the hooked function's return type adds overhead.
                // For simplicity, invoke the no-arg constructor via reflection.
                // VideoSafetyCheckResponse.result is explicitly assigned null in that constructor,
                //  so the host still behaves as expected.
                safetyCheckResponse?.javaClass?.createInstance()
            }.onFailure {
                YLog.error("$TAG: failed to create empty video safety check response", it)
            }.getOrNull()

            if (emptyResponse == null) {
                YLog.error("$TAG: video safety check response is null")
                safetyCheckResponse
            } else {
                YLog.info("$TAG: preserved offline cache")
                emptyResponse
            }
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to preserve offline cache", throwable)
            }
        }
    }
}
