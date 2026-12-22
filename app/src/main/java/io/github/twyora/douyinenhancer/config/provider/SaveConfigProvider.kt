package io.github.twyora.douyinenhancer.config.provider

import io.github.twyora.douyinenhancer.config.kvstorage.IKVStorage
import io.github.twyora.douyinenhancer.config.rule.IRule

class SaveConfigProvider(
    kvConfig: IKVStorage,
    ruleContextProvider: () -> IRule.Context = {
        IRule.Context(hiddenFeatureEnabled = true)
    }
) : AbsConfigProvider(kvConfig, ruleContextProvider) {
    val purifyCommentImage = configItem(PURIFY_COMMENT_IMAGE, false)
    val unlockCommentEmoji = configItem(UNLOCK_COMMENT_EMOJI, false)
    val downloadCommentAudio = configItem(DOWNLOAD_COMMENT_AUDIO, false)
    val downloadChatAudio = configItem(DOWNLOAD_CHAT_AUDIO, false)
    val feedVideoRemoveWatermark = configItem(FEED_VIDEO_REMOVE_WATERMARK, false)
    val feedMultiImageRemoveWatermark = configItem(FEED_MULTI_IMAGE_REMOVE_WATERMARK, false)
    val feedDownloadBypass = configItem(FEED_DOWNLOAD_BYPASS, false)
    val unfilterTodayPubDownload = configItem(UNFILTER_TODAY_PUB_DOWNLOAD, false)
    val preserveOfflineCache = configItem(PRESERVE_OFFLINE_CACHE, false)

    // Storing the value as a number makes it easier to support custom cache limits later.
    // A value of 0 or less leaves the cache limit untouched.
    val offlineCacheCountLimit = configItem(OFFLINE_CACHE_COUNT_LIMIT, 0)

    companion object {
        const val PURIFY_COMMENT_IMAGE = "purify_comment_image"
        const val UNLOCK_COMMENT_EMOJI = "unlock_comment_emoji"
        const val DOWNLOAD_COMMENT_AUDIO = "download_comment_audio"
        const val DOWNLOAD_CHAT_AUDIO = "download_chat_audio"
        const val FEED_VIDEO_REMOVE_WATERMARK = "feed_video_remove_watermark"
        const val FEED_MULTI_IMAGE_REMOVE_WATERMARK = "feed_multi_image_remove_watermark"
        const val FEED_DOWNLOAD_BYPASS = "feed_download_bypass"
        const val UNFILTER_TODAY_PUB_DOWNLOAD = "unfilter_today_pub_download"
        const val PRESERVE_OFFLINE_CACHE = "preserve_offline_cache"
        const val OFFLINE_CACHE_COUNT_LIMIT = "offline_cache_count_limit"
    }
}
