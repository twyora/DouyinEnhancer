package io.github.twyora.douyinenhancer.hook.ui

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.DouyinPackage
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.getFieldOrNull
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod
import io.github.twyora.douyinenhancer.utils.Reflect.setStaticField

@HookOnMainProcess
object HomeTopCornerEntranceHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    private val blockRightEntranceList by lazy {
        setOfNotNull(
            if (ConfigManager.hideHomeTopCornerEntrance.hideRightSearch.value) {
                DouyinPackage.TopCornerEntranceDataModule.HOMEPAGE_RIGHT_SEARCH
            } else {
                null
            }
        ).takeIf {
            it.isNotEmpty()
        }
    }

    private val blockLeftEntranceList by lazy {
        setOfNotNull(
            if (ConfigManager.hideHomeTopCornerEntrance.hideLeftScan.value) {
                DouyinPackage.TopCornerEntranceDataModule.HOMEPAGE_LEFT_SCAN
            } else {
                null
            },
            if (ConfigManager.hideHomeTopCornerEntrance.hideLeftSidebar.value) {
                DouyinPackage.TopCornerEntranceDataModule.HOMEPAGE_LEFT_SIDEBAR
            } else {
                null
            },
            if (ConfigManager.hideHomeTopCornerEntrance.hideLeftSidebarJx.value) {
                DouyinPackage.TopCornerEntranceDataModule.HOMEPAGE_LEFT_SIDEBAR_JX
            } else {
                null
            },
            if (ConfigManager.hideHomeTopCornerEntrance.hideLeftLogin.value) {
                DouyinPackage.TopCornerEntranceDataModule.HOMEPAGE_LEFT_LOGIN
            } else {
                null
            },
            if (ConfigManager.hideHomeTopCornerEntrance.hideLeftExtensionComponent.value) {
                DouyinPackage.TopCornerEntranceDataModule.HOMEPAGE_LEFT_EXTENSION_COMPONENT
            } else {
                null
            }
        ).takeIf {
            it.isNotEmpty()
        }
    }

    override fun onHook() {
        if (!ConfigManager.hideHomeTopCornerEntrance.rightMainSwitch.value) {
            YLog.info("$TAG: right corner entrance hide is disabled, skipping hook")
        } else {
            installRightCornerEntranceHook().onFailure { throwable ->
                YLog.error("$TAG: failed to install right-corner entrance hook", throwable)
            }
        }
        if (!ConfigManager.hideHomeTopCornerEntrance.leftMainSwitch.value) {
            YLog.info("$TAG: left corner entrance hide is disabled, skipping hook")
        } else {
            installLeftCornerEntranceHook().onFailure { throwable ->
                YLog.error("$TAG: failed to install left-corner entrance hook", throwable)
            }
        }
    }

    private fun installRightCornerEntranceHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.topCornerEntranceDataSource.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.topCornerEntranceDataSource.getRightEntranceList()
        ).intercept {
            val rightEntrances = proceed<MutableList<Any>>() ?: run {
                YLog.error("$TAG: failed to get right-corner entrance list")
                return@intercept null
            }

            blockRightEntranceList?.let {
                val removed = rightEntrances.removeIf { entrance ->
                    entrance.getFieldOrNull<String>(
                        douyin.topCornerEntranceData.entranceId
                    ) in it
                }
                if (!removed) {
                    YLog.warn("$TAG: no blocked right-corner entrances removed! original: $rightEntrances, to remove: $it")
                }
            }

            rightEntrances
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to hook right-corner entrance list", throwable)
            }
        }
    }

    private fun installLeftCornerEntranceHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.topCornerEntranceDataSource.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.topCornerEntranceDataSource.getLeftEntranceList()
        ).intercept {
            // The original method may return SingletonList, which is unmodifiable
            val leftEntrances = proceed<List<Any>>()?.toMutableList() ?: run {
                YLog.error("$TAG: failed to get left-corner entrance list")
                return@intercept null
            }

            blockLeftEntranceList?.let { toRemove ->
                val removed = leftEntrances.removeIf { entrance ->
                    entrance.getFieldOrNull<String>(
                        douyin.topCornerEntranceData.entranceId
                    ) in toRemove
                }
                if (!removed) {
                    YLog.warn("$TAG: no blocked left-corner entrances removed! original: $leftEntrances, to remove: $toRemove")
                } else {
                    YLog.info("$TAG: replace cached left-corner entrances with $leftEntrances")
                    // Host caches the list after `proceed`, and replaces it with the modified one
                    douyin.topCornerEntranceDataSource.selfClass?.setStaticField(
                        douyin.topCornerEntranceDataSource.leftEntranceList,
                        leftEntrances
                    )
                }
            }

            leftEntrances
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to hook left-corner entrance list", throwable)
            }
        }
    }
}
