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
    val refineIpAttribution = configItem(REFINE_IP_ATTRIBUTION, false)
    val purifyShareLink = configItem(PURIFY_SHARE_LINK, false)
    val interceptDoubleTapDigg = configItem(FEED_DOUBLE_TAP_DIGG, false)
    val doubleTapOpenComment = configItem(FEED_DOUBLE_TAP_OPEN_COMMENT, false)
    val blockAutoReplay = configItem(FEED_BLOCK_AUTO_REPLAY, false)
    val toggleAutoPlay = configItem(TOGGLE_AUTOPLAY, false)
    val blockResumePlayback = configItem(FEED_BLOCK_RESUME_PLAYBACK, false)
    val keepInheritedSpeed = configItem(KEEP_INHERITED_SPEED, false)
    val blockStoryTurnProfile = configItem(FEED_BLOCK_STORY_REDIRECT, false)
    val blockLiveTurnProfile = configItem(FEED_BLOCK_LIVE_REDIRECT, false)

    companion object {
        const val BYPASS_LISTEN_AWEME_RESTRICTION = "bypass_listen_aweme_restriction"
        const val PRESERVE_AWEME_REVISION = "preserve_aweme_revision"
        const val FEED_FORCE_PROGRESS_SEEK_BAR_VISIBLE = "feed_force_progress_seek_bar_visible"
        const val FEED_FORCE_DESC_TIME_VISIBLE = "feed_force_desc_time_visible"
        const val REFINE_IP_ATTRIBUTION = "refine_ip_attribution"
        const val PURIFY_SHARE_LINK = "purify_share_link"
        const val FEED_DOUBLE_TAP_DIGG = "disable_feed_double_tap_digg"
        const val FEED_DOUBLE_TAP_OPEN_COMMENT = "feed_double_tap_open_comment"
        const val FEED_BLOCK_AUTO_REPLAY = "block_feed_auto_replay"
        const val TOGGLE_AUTOPLAY = "toggle_autoplay"
        const val FEED_BLOCK_RESUME_PLAYBACK = "block_feed_resume_playback"
        const val KEEP_INHERITED_SPEED = "keep_inherited_speed"
        const val FEED_BLOCK_STORY_REDIRECT = "block_story_redirect"
        const val FEED_BLOCK_LIVE_REDIRECT = "block_live_redirect"
    }
}
