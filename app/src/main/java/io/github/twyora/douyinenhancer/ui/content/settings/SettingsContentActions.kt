package io.github.twyora.douyinenhancer.ui.content.settings

import androidx.compose.runtime.Stable

@Stable
class SettingsContentSaveActions(
    val onPurifyCommentImageChange: (Boolean) -> Unit,
    val onUnlockCommentEmojiChange: (Boolean) -> Unit,
    val onDownloadCommentAudioChange: (Boolean) -> Unit,
    val onRemoveVideoWatermarkChange: (Boolean) -> Unit,
    val onBypassVideoDownloadChange: (Boolean) -> Unit,
    val onRemoveMultiImageWatermarkChange: (Boolean) -> Unit,
    val onUnfilterTodayPubDownloadChange: (Boolean) -> Unit,
    val onPreserveOfflineCacheChange: (Boolean) -> Unit,
    val onOfflineCacheCountLimitChange: (Int) -> Unit
)

@Stable
class SettingsContentFeedActions(
    val onNavigateToRecommendedFeedFilter: () -> Unit,
    val onDisableDoubleTapDiggChange: (Boolean) -> Unit,
    val onDoubleTabOpenCommentChange: (Boolean) -> Unit,
    val onBypassListenAwemeChange: (Boolean) -> Unit,
    val onPreserveAwemeRevisionChange: (Boolean) -> Unit,
    val onForceProgressSeekBarVisibleChange: (Boolean) -> Unit,
    val onForceDescTimeVisibleChange: (Boolean) -> Unit,
    val onRefineIpAttributionChange: (Boolean) -> Unit,
    val onPurifyShareLinkChange: (Boolean) -> Unit,
    val onBlockAutoReplayChange: (Boolean) -> Unit,
    val onToggleAutoPlayChange: (Boolean) -> Unit,
    val onBlockResumePlaybackChange: (Boolean) -> Unit,
    val onKeepInheritedSpeedChange: (Boolean) -> Unit,
    val onBlockStoryTurnProfileChange: (Boolean) -> Unit,
    val onBlockLiveTurnProfileChange: (Boolean) -> Unit
)

@Stable
class SettingsContentUiActions(
    val onNavigateToPlaybackComponent: () -> Unit,
    val onNavigateToHomeTab: () -> Unit,
    val onNavigateToHomeTopCornerEntrance: () -> Unit,
    val onKeepDanmakuVisibleChange: (Boolean) -> Unit,
    val onHideFollowButtonChange: (Boolean) -> Unit,
    val onKeepCleanModeChange: (Boolean) -> Unit,
    val onImmersiveBottomBarChange: (Boolean) -> Unit
)

@Stable
class SettingsContentConfigActions(val onExportConfig: () -> Unit, val onImportConfig: () -> Unit)

@Stable
class SettingsContentModuleActions(
    val onHiddenFeatureChange: (Boolean) -> Unit,
    val onDisableVerboseChange: (Boolean) -> Unit,
    val onResetMapping: () -> Unit,
    val onLoadCustomMapping: () -> Unit,
    val onClearCustomMapping: () -> Unit
)

@Stable
class SettingsContentActions(
    val saveActions: SettingsContentSaveActions,
    val feedActions: SettingsContentFeedActions,
    val uiActions: SettingsContentUiActions,
    val configActions: SettingsContentConfigActions,
    val moduleActions: SettingsContentModuleActions
)
