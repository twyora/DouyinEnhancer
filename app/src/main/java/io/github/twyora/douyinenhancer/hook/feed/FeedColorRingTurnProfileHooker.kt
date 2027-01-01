package io.github.twyora.douyinenhancer.hook.feed

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

/**
 * Prevents the color ring avatar extension from hijacking avatar clicks to the story feed.
 */
@HookOnMainProcess
object FeedColorRingTurnProfileHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.feed.blockStoryTurnProfile.value) {
            YLog.info("$TAG: block story turn profile is disabled, skipping hook")
            return
        }

        installBlockAvatarStoryHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install block avatar story hook", throwable)
        }
    }

    private fun installBlockAvatarStoryHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.colorRingAvatarExtension.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.colorRingAvatarExtension.interceptTurnProfile()
        ).intercept {
            YLog.info("$TAG: blocked avatar click to story")
            // Not consuming the click lets the host continue to the profile page.
            false
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to block avatar click to story", throwable)
            }
        }
    }
}
