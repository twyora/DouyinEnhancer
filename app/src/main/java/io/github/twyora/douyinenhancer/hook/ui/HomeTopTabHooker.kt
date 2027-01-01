package io.github.twyora.douyinenhancer.hook.ui

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import com.highcapable.yukihookapi.hook.param.HookChain
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.DouyinPackage
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

@HookOnMainProcess
object HomeTopTabHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    private val tabIdsToRemove by lazy {
        val config = ConfigManager.homeTab
        listOf(
            config.hideHomepageFollow.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_FOLLOW,
            config.hideHomepageFamiliarTop.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_FAMILIAR,
            config.hideHomepageMallTop.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_MALL,
            config.hideHomepageGroupon.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_GROUPON,
            config.hideHomepageHotContainer.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_HOT_CONTAINER,
            config.hideHomepageNearby.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_NEARBY,
            config.hideHomepageMediumvideo.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_MEDIUMVIDEO,
            config.hideHomepagePadHot.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_PAD_HOT,
            config.hideHomepageHangout.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_HANGOUT,
            config.hideHomepageTablive.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_TABLIVE,
            // #326: Hide the theater tab, untested.
            config.hideHomePageTheater.value to DouyinPackage.TabNodeModule.TAB_ID_HOMEPAGE_THEATER
        ).filter {
            it.first
        }.map {
            it.second
        }.toSet().takeIf {
            it.isNotEmpty()
        }
    }

    private val pruneTopTabIds: HookChain.() -> Any? = pruneTop@{
        val result = proceed<MutableList<*>>() ?: run {
            YLog.error("$TAG: original top tab ids is null")
            return@pruneTop null
        }

        tabIdsToRemove?.let {
            result.removeAll(it)
        }

        result
    }

    override fun onHook() {
        if (!ConfigManager.homeTab.topMainSwitch.value) {
            YLog.info("$TAG: top tab hiding disabled, skipping hook")
            return
        }

        installRemoveTopTabItemsRemoteHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install remote top tab items removal hook", throwable)
        }
        installRemoveTopTabItemsDefaultHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install default top tab items removal hook", throwable)
        }
    }

    private fun installRemoveTopTabItemsRemoteHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.homeTabDataSourceServer.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.homeTabDataSourceServer.getShowingTopTabIds()
        ).intercept {
            run(pruneTopTabIds)
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to remove blocklisted ids from top tab", throwable)
            }
        }
    }

    private fun installRemoveTopTabItemsDefaultHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.homeTabDataSourceDefault.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.homeTabDataSourceDefault.getShowingTopTabIds()
        ).intercept {
            run(pruneTopTabIds)
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to remove blocklisted ids from default top tab", throwable)
            }
        }
    }
}
