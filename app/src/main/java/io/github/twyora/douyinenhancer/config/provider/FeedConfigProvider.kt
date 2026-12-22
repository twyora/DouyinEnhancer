package io.github.twyora.douyinenhancer.config.provider

import io.github.twyora.douyinenhancer.config.kvstorage.IKVStorage
import io.github.twyora.douyinenhancer.config.rule.IRule

class FeedConfigProvider(
    kvConfig: IKVStorage,
    ruleContextProvider: () -> IRule.Context = {
        IRule.Context(hiddenFeatureEnabled = true)
    }
) : AbsConfigProvider(kvConfig, ruleContextProvider) {
    val bypassListenAwemeRestriction = configItem(BYPASS_LISTEN_AWEME_RESTRICTION, false)
    val preserveAwemeRevision = configItem(PRESERVE_AWEME_REVISION, false)
    val forceProgressSeekBarVisible = configItem(FEED_FORCE_PROGRESS_SEEK_BAR_VISIBLE, false)
    val forceDescTimeVisible = configItem(FEED_FORCE_DESC_TIME_VISIBLE, false)
    val purifyShareLink = configItem(PURIFY_SHARE_LINK, false)
    val interceptDoubleTapDigg = configItem(FEED_DOUBLE_TAP_DIGG, false)
    val doubleTapOpenComment = configItem(FEED_DOUBLE_TAP_OPEN_COMMENT, false)
    val blockAutoReplay = configItem(FEED_BLOCK_AUTO_REPLAY, false)
    val autoPlayOnStartup = configItem(FEED_AUTO_PLAY_ON_STARTUP, false)
    val blockResumePlayback = configItem(FEED_BLOCK_RESUME_PLAYBACK, false)
    val keepInheritedSpeed = configItem(KEEP_INHERITED_SPEED, false)

    fun setBlockAutoReplay(enabled: Boolean) = setPlaybackOption(blockAutoReplay, autoPlayOnStartup, enabled)

    fun setAutoPlayOnStartup(enabled: Boolean) = setPlaybackOption(autoPlayOnStartup, blockAutoReplay, enabled)

    private fun setPlaybackOption(option: ConfigItem<Boolean>, other: ConfigItem<Boolean>, enabled: Boolean) {
        if (enabled) {
            kvConfig.putAll(mapOf(other.key to false, option.key to true))
        } else {
            option.value = false
        }
    }

    // Older settings and backups can have both flags enabled. Prefer the explicit request to advance.
    fun resolvePlaybackConflict() {
        if (autoPlayOnStartup.value && blockAutoReplay.value) blockAutoReplay.value = false
    }

    companion object {
        const val BYPASS_LISTEN_AWEME_RESTRICTION = "bypass_listen_aweme_restriction"
        const val PRESERVE_AWEME_REVISION = "preserve_aweme_revision"
        const val FEED_FORCE_PROGRESS_SEEK_BAR_VISIBLE = "feed_force_progress_seek_bar_visible"
        const val FEED_FORCE_DESC_TIME_VISIBLE = "feed_force_desc_time_visible"
        const val PURIFY_SHARE_LINK = "purify_share_link"
        const val FEED_DOUBLE_TAP_DIGG = "disable_feed_double_tap_digg"
        const val FEED_DOUBLE_TAP_OPEN_COMMENT = "feed_double_tap_open_comment"
        const val FEED_BLOCK_AUTO_REPLAY = "block_feed_auto_replay"
        const val FEED_AUTO_PLAY_ON_STARTUP = "feed_auto_play_on_startup"
        const val FEED_BLOCK_RESUME_PLAYBACK = "block_feed_resume_playback"
        const val KEEP_INHERITED_SPEED = "keep_inherited_speed"
    }
}
