package io.github.twyora.douyinenhancer.hook.feed

import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.DouyinPackage
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Reflect.getField
import io.github.twyora.douyinenhancer.utils.Reflect.getFieldOrNull
import io.github.twyora.douyinenhancer.utils.Reflect.invokeMethod
import io.github.twyora.douyinenhancer.utils.Reflect.invokeMethodOrNull
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod

@HookOnMainProcess
object RecommendedFeedHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    private val kwdFilterTitleRegexes by lazy {
        val titleList = ConfigManager.recommendedFeedFilter.titleKeywords.value
        val regexMode = ConfigManager.recommendedFeedFilter.titleRegexMode.value
        if (regexMode) {
            titleList.map {
                it.toRegex()
            }
        } else {
            titleList.map {
                Regex.escape(it).toRegex()
            }
        }
    }

    private val kwdFilterAuthorNicknameRegexes by lazy {
        val nicknameList = ConfigManager.recommendedFeedFilter.authorNicknameKeywords.value
        val regexMode = ConfigManager.recommendedFeedFilter.authorNicknameRegexMode.value
        if (regexMode) {
            nicknameList.map {
                it.toRegex()
            }
        } else {
            nicknameList.map {
                Regex.escape(it).toRegex()
            }
        }
    }

    private val kwdFilterDescRegexes by lazy {
        val descList = ConfigManager.recommendedFeedFilter.descKeywords.value
        val regexMode = ConfigManager.recommendedFeedFilter.descRegexMode.value
        if (regexMode) {
            descList.map {
                it.toRegex()
            }
        } else {
            descList.map {
                Regex.escape(it).toRegex()
            }
        }
    }

    override fun onHook() {
        if (!ConfigManager.recommendedFeedFilter.mainSwitch.value) {
            YLog.info("$TAG: recommended feed filter master switch disabled, skip feed filter hook")
            return
        }

        installFilterRecommendedFeedAwemeHook().onFailure { throwable ->
            YLog.error("$TAG: failed to install recommended feed aweme filter hook", throwable)
        }
    }

    private fun installFilterRecommendedFeedAwemeHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.feedResponseHandler.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.feedResponseHandler.processAwemeList()
        ).intercept {
            val awemeList = args.firstNotNullOfOrNull {
                it as? MutableList<*>
            } ?: run {
                YLog.error("$TAG: aweme list not found in argument list")
                return@intercept proceed()
            }

            val removed = awemeList.removeIf { aweme ->
                if (aweme == null) {
                    return@removeIf false
                }

                with(ConfigManager.recommendedFeedFilter) {
                    if (blockAd.value && aweme.invokeMethodOrNull<Boolean>(douyin.aweme.getAd()) == true) {
                        YLog.info("$TAG: filtered aweme by ad")
                        return@removeIf true
                    }
                    if (blockEcom.value && aweme.invokeMethodOrNull<Boolean>(douyin.aweme.isEcomAweme()) == true) {
                        YLog.info("$TAG: filtered aweme by ecommerce")
                        return@removeIf true
                    }
                    if (blockGrouponLargeCard.value && aweme.getFieldOrNull(douyin.aweme.grouponLargeCard) != null) {
                        YLog.info("$TAG: filtered aweme by groupon large card")
                        return@removeIf true
                    }
                    if (blockLive.value && aweme.invokeMethodOrNull<Boolean>(douyin.aweme.isLive()) == true) {
                        YLog.info("$TAG: filtered aweme by live")
                        return@removeIf true
                    }
                    if (blockMultiImage.value && aweme.invokeMethodOrNull<Boolean>(douyin.aweme.isMultiImage()) == true) {
                        YLog.info("$TAG: filtered aweme by multi image")
                        return@removeIf true
                    }
                    if (blockFollowedAuthor.value &&
                        aweme.invokeMethodOrNull<Int>(douyin.aweme.getFollowStatus())
                            ?.takeIf { status ->
                                status != DouyinPackage.UserModule.FOLLOW_STATUS_UNFOLLOWED
                            } != null
                    ) {
                        YLog.info("$TAG: filtered aweme by followed author")
                        return@removeIf true
                    }

                    if (shouldFilterByDuration(aweme).onFailure { throwable ->
                            YLog.error("$TAG: failed to filter aweme by duration", throwable)
                        }.getOrDefault(false)
                    ) {
                        YLog.info("$TAG: filtered aweme by duration")
                        return@removeIf true
                    }

                    val stats = runCatching {
                        aweme.getField(douyin.aweme.statistics)
                    }.onFailure { throwable ->
                        YLog.error("$TAG: failed to get statistics from aweme", throwable)
                    }.getOrNull()
                    if (stats != null) {
                        if (shouldFilterByCollectCount(stats).onFailure { throwable ->
                                YLog.error("$TAG: failed to filter aweme by collect count", throwable)
                            }.getOrDefault(false)
                        ) {
                            YLog.info("$TAG: filtered aweme by collect count")
                            return@removeIf true
                        }
                        if (shouldFilterByCommentCount(stats).onFailure { throwable ->
                                YLog.error("$TAG: failed to filter aweme by comment count", throwable)
                            }.getOrDefault(false)
                        ) {
                            YLog.info("$TAG: filtered aweme by comment count")
                            return@removeIf true
                        }
                        if (shouldFilterByDiggCount(stats).onFailure { throwable ->
                                YLog.error("$TAG: failed to filter aweme by digg count", throwable)
                            }.getOrDefault(false)
                        ) {
                            YLog.info("$TAG: filtered aweme by digg count")
                            return@removeIf true
                        }
                        if (shouldFilterByShareCount(stats).onFailure { throwable ->
                                YLog.error("$TAG: failed to filter aweme by share count", throwable)
                            }.getOrDefault(false)
                        ) {
                            YLog.info("$TAG: filtered aweme by share count")
                            return@removeIf true
                        }
                    }

                    if (shouldFilterByTitleKeyword(aweme).onFailure { throwable ->
                            YLog.error("$TAG: failed to filter aweme by title keyword", throwable)
                        }.getOrDefault(false)
                    ) {
                        YLog.info("$TAG: filtered aweme by title keyword")
                        return@removeIf true
                    }

                    val author = runCatching {
                        aweme.getField(douyin.aweme.author)
                    }.onFailure { throwable ->
                        YLog.error("$TAG: failed to get author from aweme", throwable)
                    }.getOrNull()
                    if (author != null) {
                        if (shouldFilterByAuthorUidKeyword(author).onFailure { throwable ->
                                YLog.error("$TAG: failed to filter aweme by author uid", throwable)
                            }.getOrDefault(false)
                        ) {
                            YLog.info("$TAG: filtered aweme by author uid")
                            return@removeIf true
                        }
                        if (shouldFilterByAuthorNicknameKeyword(author).onFailure { throwable ->
                                YLog.error("$TAG: failed to filter aweme by author nickname", throwable)
                            }.getOrDefault(false)
                        ) {
                            YLog.info("$TAG: filtered aweme by author nickname")
                            return@removeIf true
                        }
                    }

                    if (shouldFilterByDescKeyword(aweme).onFailure { throwable ->
                            YLog.error("$TAG: failed to filter aweme by desc keyword", throwable)
                        }.getOrDefault(false)
                    ) {
                        YLog.info("$TAG: filtered aweme by desc keyword")
                        return@removeIf true
                    }
                }

                false
            }
            if (!removed) {
                YLog.warn("$TAG: no recommended feed aweme removed")
            }

            proceed()
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to filter recommended feed aweme", throwable)
            }
        }
    }

    private fun shouldFilterByDuration(aweme: Any): Result<Boolean> = runCatching {
        require(douyin.aweme.selfClass?.isInstance(aweme) == true) {
            "not an aweme object"
        }

        with(ConfigManager.recommendedFeedFilter) {
            if (shortDurationLimit.value > longDurationLimit.value) {
                return@runCatching false
            }
            if (aweme.invokeMethod<Boolean>(douyin.aweme.isNormalVideo()) == false) {
                return@runCatching false
            }

            aweme.getField<Int>(douyin.aweme.duration)?.let {
                it != 0 && it !in shortDurationLimit.value..longDurationLimit.value
            } ?: false
        }
    }

    private fun shouldFilterByCollectCount(stats: Any): Result<Boolean> = runCatching {
        require(douyin.awemeStatistics.selfClass?.isInstance(stats) == true) {
            "not an aweme statistics object"
        }

        with(ConfigManager.recommendedFeedFilter) {
            if (collectCountMin.value > collectCountMax.value) {
                return@runCatching false
            }

            stats.getField<Long>(douyin.awemeStatistics.collectCount)?.let {
                it !in collectCountMin.value..collectCountMax.value
            } ?: false
        }
    }

    private fun shouldFilterByCommentCount(stats: Any): Result<Boolean> = runCatching {
        require(douyin.awemeStatistics.selfClass?.isInstance(stats) == true) {
            "not an aweme statistics object"
        }

        with(ConfigManager.recommendedFeedFilter) {
            if (commentCountMin.value > commentCountMax.value) {
                return@runCatching false
            }

            stats.getField<Long>(douyin.awemeStatistics.commentCount)?.let {
                it !in commentCountMin.value..commentCountMax.value
            } ?: false
        }
    }

    private fun shouldFilterByDiggCount(stats: Any): Result<Boolean> = runCatching {
        require(douyin.awemeStatistics.selfClass?.isInstance(stats) == true) {
            "not an aweme statistics object"
        }

        with(ConfigManager.recommendedFeedFilter) {
            if (diggCountMin.value > diggCountMax.value) {
                return@runCatching false
            }

            stats.getField<Long>(douyin.awemeStatistics.diggCount)?.let {
                it !in diggCountMin.value..diggCountMax.value
            } ?: false
        }
    }

    private fun shouldFilterByShareCount(stats: Any): Result<Boolean> = runCatching {
        require(douyin.awemeStatistics.selfClass?.isInstance(stats) == true) {
            "not an aweme statistics object"
        }

        with(ConfigManager.recommendedFeedFilter) {
            if (shareCountMin.value > shareCountMax.value) {
                return@runCatching false
            }

            stats.getField<Long>(douyin.awemeStatistics.shareCount)?.let {
                it !in shareCountMin.value..shareCountMax.value
            } ?: false
        }
    }

    private fun shouldFilterByTitleKeyword(aweme: Any): Result<Boolean> = runCatching {
        require(douyin.aweme.selfClass?.isInstance(aweme) == true) {
            "not an aweme object"
        }

        val titleRegexes = kwdFilterTitleRegexes
        if (titleRegexes.isEmpty()) {
            return@runCatching false
        }

        aweme.getField<String>(douyin.aweme.itemTitle)?.let { title ->
            title.isNotBlank() && titleRegexes.any {
                title.contains(it)
            }
        } ?: false
    }

    private fun shouldFilterByAuthorUidKeyword(author: Any): Result<Boolean> = runCatching {
        require(douyin.user.selfClass?.isInstance(author) == true) {
            "not a user object"
        }

        val uidFilters = ConfigManager.recommendedFeedFilter.authorUidKeywords.value
        if (uidFilters.isEmpty()) {
            return@runCatching false
        }

        author.getField<String>(douyin.user.uid)?.let {
            it.isNotBlank() && it in uidFilters
        } ?: false
    }

    private fun shouldFilterByAuthorNicknameKeyword(author: Any): Result<Boolean> = runCatching {
        require(douyin.user.selfClass?.isInstance(author) == true) {
            "not a user object"
        }

        val nicknameRegexes = kwdFilterAuthorNicknameRegexes
        if (nicknameRegexes.isEmpty()) {
            return@runCatching false
        }

        author.getField<String>(douyin.user.nickname)?.let { nickname ->
            nickname.isNotBlank() && nicknameRegexes.any {
                nickname.contains(it)
            }
        } ?: false
    }

    private fun shouldFilterByDescKeyword(aweme: Any): Result<Boolean> = runCatching {
        require(douyin.aweme.selfClass?.isInstance(aweme) == true) {
            "not an aweme object"
        }

        val descRegexes = kwdFilterDescRegexes
        if (descRegexes.isEmpty()) {
            return@runCatching false
        }

        aweme.getField<String>(douyin.aweme.desc)?.let { desc ->
            desc.isNotBlank() && descRegexes.any {
                desc.contains(it)
            }
        } ?: false
    }
}
