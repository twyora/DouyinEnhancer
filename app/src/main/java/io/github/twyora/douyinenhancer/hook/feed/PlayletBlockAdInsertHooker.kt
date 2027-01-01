package io.github.twyora.douyinenhancer.hook.feed

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

/**
 * Prevents playlet ads from being inserted into playback.
 *
 * Ad insertion takes two separate paths in the host: the episode list insertion used by
 * normal and landscape playback, and the continue-play flow component used by common feed.
 * Both are rejected before they write ad entries or ad slots.
 */
@HookOnMainProcess
object PlayletBlockAdInsertHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        installBlockSeriesAdInsertHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install playlet series ad insertion hook", throwable)
        }
        installBlockFeedAdInsertHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install playlet feed ad insertion hook", throwable)
        }
    }

    private fun installBlockSeriesAdInsertHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.seriesViewModel.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.seriesViewModel.insertAd()
        ).intercept {
            YLog.info("$TAG: blocked playlet ad insertion into episode list")
            // The host treats a negative result as an insertion failure;
            //  returning -1 skips the list change and drives callers down their existing failure path.
            -1
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to block playlet ad insertion into episode list", throwable)
            }
        }
    }

    private fun installBlockFeedAdInsertHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.playletFeedInsertAdComponent.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.playletFeedInsertAdComponent.insertAd()
        ).intercept {
            YLog.info("$TAG: blocked playlet ad insertion into continue-play flow")
            null
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to block playlet ad insertion into continue-play flow", throwable)
            }
        }
    }
}