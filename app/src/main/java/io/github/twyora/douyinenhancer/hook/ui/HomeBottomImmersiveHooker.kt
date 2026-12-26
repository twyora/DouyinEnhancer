package io.github.twyora.douyinenhancer.hook.ui

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.HookTransaction
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

@HookOnMainProcess
object HomeBottomImmersiveHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.ui.immersiveBottomBar.value) {
            YLog.info("$TAG: immersive bottom bar disabled, skipping hook")
            return
        }

        HookTransaction.begin {
            install {
                installBottomTabTransparentHook()
            }
            install {
                installBottomSpaceImmersiveHook()
            }
        }.onFailure { throwable ->
            YLog.error("$TAG: failed to install immersive bottom bar hooks", throwable)
        }
    }

    private fun installBottomTabTransparentHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.mainBottomTabViewNew.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.mainBottomTabViewNew.setBackgroundColor()
        ).intercept {
            YLog.info("$TAG: suppressing bottom tab bar background color updates")
            null
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to suppress bottom tab bar background", throwable)
            }
        }
    }

    private fun installBottomSpaceImmersiveHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.mainPageBottomSpaceHelper.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.mainPageBottomSpaceHelper.doAdaptation()
        ).intercept {
            // Feed pages reserve a bottom placeholder so content stops above the bottom tab bar.
            // Collapsing only that height lets content extend behind the tab bar; the tab bar and
            //  the offset feed information uses come from the tab height and stay untouched.
            val bottomSpaceHeightIndex = args.indexOfFirst {
                it is Int
            }.takeIf {
                it >= 0
            } ?: run {
                YLog.error("$TAG: bottom space height not found in argument list")
                return@intercept proceed()
            }

            YLog.info("$TAG: clearing bottom space height")
            proceed(
                args.toTypedArray().apply {
                    set(bottomSpaceHeightIndex, 0)
                }
            )
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to clear bottom space height", throwable)
            }
        }
    }
}
