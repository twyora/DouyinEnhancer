package io.github.twyora.douyinenhancer.ui.content.settings

data class SettingsContentSaveConfig(
    val purifyCommentImage: Boolean,
    val unlockCommentEmoji: Boolean,
    val downloadCommentAudio: Boolean,
    val removeVideoWatermark: Boolean,
    val bypassVideoDownload: Boolean,
    val removeMultiImageWatermark: Boolean,
    val unfilterTodayPubDownload: Boolean,
    val preserveOfflineCache: Boolean,
    val offlineCacheCountLimit: Int
)

data class SettingsContentFeedConfig(
    val disableDoubleTapDigg: Boolean,
    val doubleTapOpenComment: Boolean,
    val bypassListenAweme: Boolean,
    val preserveAwemeRevision: Boolean,
    val forceProgressSeekBarVisible: Boolean,
    val forceDescTimeVisible: Boolean,
    val refineIpAttribution: Boolean,
    val purifyShareLink: Boolean,
    val blockAutoReplay: Boolean,
    val toggleAutoPlay: Boolean,
    val blockAutoResumePlayback: Boolean,
    val keepInheritedSpeed: Boolean,
    val blockStoryTurnProfile: Boolean,
    val blockLiveTurnProfile: Boolean
)

data class SettingsContentUiConfig(
    val keepDanmakuVisible: Boolean,
    val hideFollowButton: Boolean,
    val keepCleanMode: Boolean,
    val immersiveBottomBar: Boolean
)

data class SettingsContentModuleConfig(val hiddenFeature: Boolean, val disableVerbose: Boolean)

data class SettingsContentConfig(
    val saveState: SettingsContentSaveConfig,
    val feedState: SettingsContentFeedConfig,
    val uiState: SettingsContentUiConfig,
    val moduleState: SettingsContentModuleConfig
)
