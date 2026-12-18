package io.github.twyora.douyinenhancer.hook.feed

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

/**
 * This hook removes the host offline cache count limit.
 */
@HookOnMainProcess
object FeedUnlimitedOfflineCacheHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    // It is reasonable to cache the custom cache limit from the config as a member variable
    //  for the lifetime of the hooker.
    // The host cannot observe config changes made on the module side in real time
    //  and has no permission to modify the config.
    private val limit = ConfigManager.save.offlineCacheCountLimit.value

    override fun onHook() {
        if (limit <= 0) {
            YLog.info("$TAG: offline cache count limit is disabled, skipping hook")
            return
        }

        installUnlimitedOfflineCacheHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install unlimited offline cache hook", throwable)
        }
    }

    private fun installUnlimitedOfflineCacheHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.offlineKevaUtils.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.offlineKevaUtils.getCacheCount()
        ).intercept {
            if (limit <= 0) {
                return@intercept proceed<Int>()
            }

            YLog.info("$TAG: overriding offline cache count limit to $limit")
            limit
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to override offline cache count limit", throwable)
            }
        }
    }
}
