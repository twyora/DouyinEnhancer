package io.github.twyora.douyinenhancer.hook.feed

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.getFieldOrNull
import io.github.twyora.douyinenhancer.utils.Reflect.invokeMethod
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod
import io.github.twyora.douyinenhancer.utils.Reflect.setField
import io.github.twyora.douyinenhancer.utils.RegionResolver

/**
 * This hook uses the administrative division code to show a finer-grained region name in the UI.
 */
@HookOnMainProcess
object FeedRefineIpAttributionHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.feed.refineIpAttribution.value) {
            YLog.info("$TAG: refine IP attribution is disabled, skipping hook")
            return
        }

        installRefineIpAttributionHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install IP attribution hook", throwable)
        }
    }

    private fun installRefineIpAttributionHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.feedBellowDescTimePresenter.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.feedBellowDescTimePresenter.onBindSafe()
        ).intercept {
            val videoItemParams = args.firstOrNull {
                douyin.videoItemParams.selfClass?.isInstance(it) == true
            } ?: run {
                YLog.error("$TAG: video item params not found in argument list")
                return@intercept proceed()
            }

            val aweme = videoItemParams.invokeMethod(
                douyin.videoItemParams.getAweme()
            ) ?: run {
                YLog.error("$TAG: aweme is null in video item params")
                return@intercept proceed()
            }

            val city = aweme.getFieldOrNull<String>(douyin.aweme.city) ?: run {
                YLog.error("$TAG: city code is null")
                return@intercept proceed()
            }
            YLog.debug("$TAG: city code: $city")

            RegionResolver.default.resolve(city)?.fullName?.let {
                aweme.setField(douyin.aweme.ipAttribution, it)
                YLog.info("$TAG: refined IP attribution to $it")
            }

            proceed()
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error(
                    "$TAG: failed to refine IP attribution",
                    throwable
                )
            }
        }
    }
}
