package io.github.twyora.douyinenhancer.hook.feed

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

/**
 * Prevents feed videos from automatically resuming playback when returning to the foreground.
 */
@HookOnMainProcess
object FeedResumeHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.feed.blockResumePlayback.value) {
            YLog.info("$TAG: block resume playback is disabled, skipping hook")
            return
        }

        installBlockResumePlaybackHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install block resume playback hook", throwable)
        }

        // Host 41.1.0 splits the player controller into V1 and V2;
        //  the V2 controller does not exist on earlier versions.
        if (douyin.hostVersionCode() >= 410101) {
            installBlockResumePlaybackV2Hook().onFailure { throwable ->
                YLog.error("$TAG: failed to install block resume playback V2 hook", throwable)
            }
        }
    }

    private fun installBlockResumePlaybackHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.playerController.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.playerController.tryResumePlay()
        ).intercept {
            YLog.info("$TAG: blocked automatic playback resume")
            null
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to intercept automatic playback resume", throwable)
            }
        }
    }

    private fun installBlockResumePlaybackV2Hook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        check(douyin.hostVersionCode() >= 410101)

        requireNotNull(
            douyin.playerControllerV2.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.playerControllerV2.tryResumePlay()
        ).intercept {
            YLog.info("$TAG: blocked automatic playback resume on V2 player controller")
            null
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to intercept automatic playback resume on V2 player controller", throwable)
            }
        }
    }
}
