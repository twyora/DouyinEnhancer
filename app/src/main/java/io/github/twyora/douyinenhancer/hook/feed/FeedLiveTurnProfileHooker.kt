package io.github.twyora.douyinenhancer.hook.feed

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

/**
 * Prevents live avatar clicks from being redirected to the live room and keeps them opening the profile page.
 */
@HookOnMainProcess
object FeedLiveTurnProfileHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.feed.blockLiveTurnProfile.value) {
            YLog.info("$TAG: block live turn profile is disabled, skipping hook")
            return
        }

        installBlockAvatarLiveRoomHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install block avatar live room hook", throwable)
        }
    }

    private fun installBlockAvatarLiveRoomHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.feedAvatarPresenter.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.feedAvatarPresenter.showLive()
        ).intercept {
            val showLive = proceed<Boolean>()
            YLog.debug("$TAG: show live for avatar click: $showLive")

            if (showLive != false) {
                YLog.info("$TAG: blocked avatar click to live room")
                false
            } else {
                showLive
            }
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to block avatar click to live room", throwable)
            }
        }
    }
}
