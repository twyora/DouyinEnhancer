package io.github.twyora.douyinenhancer.hook.comment

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.graphics.createBitmap
import com.highcapable.kavaref.extension.createInstance
import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.log.YLog
import com.shakster.gifkt.GifEncoder
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Crypto.md5Hex
import io.github.twyora.douyinenhancer.utils.HookTransaction
import io.github.twyora.douyinenhancer.utils.MimeTypeDetector
import io.github.twyora.douyinenhancer.utils.Reflect.getField
import io.github.twyora.douyinenhancer.utils.Reflect.getStaticField
import io.github.twyora.douyinenhancer.utils.Reflect.invokeMethod
import io.github.twyora.douyinenhancer.utils.Reflect.invokeMethodOnly
import io.github.twyora.douyinenhancer.utils.Reflect.invokeMethodOnlyQuietly
import io.github.twyora.douyinenhancer.utils.Reflect.invokeStaticMethod
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod
import io.github.twyora.douyinenhancer.utils.Reflect.setField
import java.io.File
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem

@HookOnMainProcess
object CommentEmojiHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.save.unlockCommentEmoji.value) {
            YLog.info("$TAG: unlock comment emoji is disabled, skipping hook")
            return
        }

        HookTransaction.begin {
            install {
                // Force "save to album" button visible for emoji comments.
                installSaveEmojiToAlbumButtonHook()
            }
            install {
                // Before the save button's download callback fires, inject emoji URLs into
                // comment.imageList[0].downloadUrl so the downloader picks them up.
                // Without it: the downloader fetches nothing because imageList is empty.
                installClickSaveEmojiToAlbumButtonCallbackHook()
            }
            install {
                // Intercept emoji download completion: detect real file type, convert video
                // to GIF if needed, copy to album, show result toast, skip original handler
                // — otherwise every downloaded emoji is saved as .png with MIME image/png.
                installEmojiDownloadedCallbackHook()
            }
            install {
                // The host app does not implement createUri for some file types (e.g. heif), so it
                // returns no URI for them. This hook supplements that missing logic: when createUri
                // yields no URI, it builds one via getImageUri manually and also writes it into the
                // caller's out-parameter array.
                installCreateUriHook()
            }
        }.onFailure { throwable ->
            YLog.error("$TAG: failed to install comment emoji hooks", throwable)
        }
    }

    private fun installSaveEmojiToAlbumButtonHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.saveImageActionItem.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.saveImageActionItem.isVisible()
        ).intercept {
            val comment = instance.getField(
                douyin.commentLongPressItemModel.commentActionParams
            )?.getField(
                douyin.commentActionParams.comment
            ) ?: run {
                YLog.error("$TAG: comment from save image action item is null")
                return@intercept proceed()
            }

            val emojiUrls = comment.getField(
                douyin.comment.emoji
            )?.getField(
                douyin.emoji.animateUrl
            )?.getField<List<String>>(
                douyin.urlModel.urlList
            )?.takeIf {
                it.isNotEmpty()
            }

            if (emojiUrls != null) {
                YLog.info("$TAG: emoji comment detected, forcing save image button visible")
                true
            } else {
                proceed()
            }
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to make save image button visible for emoji", throwable)
            }
        }
    }

    private fun installClickSaveEmojiToAlbumButtonCallbackHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.saveImageActionItem.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.saveImageActionItem.onClick()
        ).intercept {
            val comment = instance.getField(
                douyin.commentLongPressItemModel.commentActionParams
            )?.getField(
                douyin.commentActionParams.comment
            ) ?: run {
                YLog.error("$TAG: comment from ${instance::class.qualifiedName} is null")
                return@intercept proceed()
            }

            val emojiUrls = comment.getField(
                douyin.comment.emoji
            )?.getField(
                douyin.emoji.animateUrl
            )?.getField<List<String>>(
                douyin.urlModel.urlList
            )

            if (emojiUrls.isNullOrEmpty()) {
                YLog.error("$TAG: emoji URL list is null or empty")
                return@intercept proceed()
            }

            injectEmojiUrls(comment, emojiUrls).onFailure {
                YLog.error("$TAG: failed to inject emoji URLs $emojiUrls into comment", it)
            }.onSuccess {
                YLog.info("$TAG: injected emoji URLs $emojiUrls into comment")
            }

            proceed(arrayOf(0))
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to inject emoji URL(s) into save image download pipeline", throwable)
            }
        }
    }

    private fun installEmojiDownloadedCallbackHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.commentImageSaveDownloadListener.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.commentImageSaveDownloadListener.onSuccessed()
        ).intercept {
            val downloadInfo = args.firstOrNull {
                douyin.downloadInfo.selfClass?.isInstance(it) == true
            } ?: run {
                YLog.error("$TAG: downloadInfo not found in argument list")
                return@intercept proceed()
            }

            val dlUrl = downloadInfo.getField<String>(
                douyin.downloadInfo.url
            ) ?: run {
                YLog.error("$TAG: download url from download info is null, skipping emoji handling")
                return@intercept proceed()
            }

            // downloaded file save path
            val sourcePath = downloadInfo.invokeMethod<String?>(
                douyin.downloadInfo.getTargetFilePath()
            ) ?: run {
                YLog.error("$TAG: downloaded emoji file path is null")
                return@intercept proceed()
            }
            val sourceFileInfo = MimeTypeDetector.default.detect(sourcePath).getOrThrow()
            YLog.debug("$TAG: source file type info: $sourceFileInfo")

            val saveFilePrefix = "comment_${
                (dlUrl + System.currentTimeMillis().toString()).md5Hex()
            }"

            // prepare file to save
            var fileToSave = sourcePath
            var saveFileExt = sourceFileInfo.dotExtensions?.firstOrNull() ?: ".png"
            var hasTempFile = false

            if (!sourceFileInfo.mimeType.startsWith("image/heif")) {
                YLog.warn("$TAG: not a emoji file, MIME type: ${sourceFileInfo.mimeType}")
                return@intercept proceed()
            }

            YLog.info("$TAG: detected emoji file, type info: $sourceFileInfo")

            // convert video source to GIF animation
            if (sourceFileInfo.mimeType == "image/heif-sequence") {
                YLog.info("$TAG: source MIME type is animated HEIF, converting to GIF")

                val gifTempPath = "${
                    douyin.ugFileUtils.selfClass?.invokeStaticMethod<String>(
                        douyin.ugFileUtils.getStorageDir(),
                        "/comment/images",
                        false
                    )
                }${File.separator}$saveFilePrefix.gif"

                convertMedia2Gif(sourcePath, gifTempPath).onFailure {
                    YLog.error("$TAG: convert video to GIF failed, falling back to direct copy", it)
                }.onSuccess {
                    fileToSave = gifTempPath
                    saveFileExt = ".gif"
                    hasTempFile = true
                }
            }

            // copy to album
            val saveFilePath = douyin.ugFileUtils.selfClass?.invokeStaticMethod<String>(
                douyin.ugFileUtils.getExternalStorageDir(),
                "/douyin/comment",
                false,
                false
            )?.let {
                "$it${File.separator}$saveFilePrefix$saveFileExt"
            }?.also {
                YLog.debug("$TAG: saving emoji to $it")
            } ?: run {
                YLog.error("$TAG: album save path is null")
                return@intercept proceed()
            }

            val cpRet = douyin.ugFileUtils.selfClass?.invokeStaticMethod<Boolean>(
                douyin.ugFileUtils.copyFile(),
                fileToSave,
                saveFilePath,
                false,
                null,
                instance.getField(
                    douyin.commentImageSaveDownloadListener.listenerProviderParam
                )?.getField(
                    douyin.listenerProviderParam.cert
                )
            )

            // shows success dialog
            val context = instance.getField(
                douyin.commentImageSaveDownloadListener.listenerProviderParam
            )?.getField<Context>(
                douyin.listenerProviderParam.context
            ) ?: run {
                YLog.error("$TAG: Context from download listener is null")
                return@intercept proceed()
            }

            instance.invokeMethodOnly(
                douyin.commentImageSaveDownloadListener.notifyResult(),
                context,
                cpRet
            )

            if (hasTempFile) {
                File(fileToSave).delete()
            }

            null
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to run emoji download completion callback", throwable)
            }
        }
    }

    private fun installCreateUriHook(): Result<YukiHookCreator.MemberHooker<*>.Handle> = runCatching {
        requireNotNull(
            douyin.ugFileUtils.selfClass
        ) {
            "selfClass is null"
        }.resolveMethod(
            douyin.ugFileUtils.createUri()
        ).intercept {
            val uriRet = proceed<Uri?>()
            // original createUri succeeded
            if (uriRet != null && uriRet != Uri.EMPTY) {
                return@intercept uriRet
            }

            // original createUri failed; build a URI manually via getImageUri
            val filePath = args.firstNotNullOfOrNull {
                it as? String
            }
            YLog.debug("$TAG: file path: $filePath")
            if (filePath.isNullOrEmpty()) {
                YLog.error("$TAG: file path is null or empty")
                return@intercept uriRet
            } else if (!File(filePath).canRead()) {
                YLog.error("$TAG: file $filePath is not readable")
                return@intercept uriRet
            }

            val fileExt = filePath.substringAfterLast('.', "")

            val fileMimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExt)
            if (fileMimeType == null) {
                YLog.error("$TAG: unable to resolve MIME type for $fileExt")
                return@intercept uriRet
            } else if (
                !(fileMimeType.startsWith("image/") || fileMimeType.startsWith("video/"))
            ) {
                YLog.error(
                    "$TAG: MIME type restricted: $fileMimeType, not a media file"
                )
                return@intercept uriRet
            }

            val fileName = filePath.substring(filePath.lastIndexOf(File.separator) + 1)
            // ensure the virtual path has no leading '/' but strictly retains a trailing '/'.
            val fileRelPath = filePath.substring(
                1,
                filePath.lastIndexOf(File.separator) + 1
            )

            val context = douyin.ugFileUtils.selfClass?.getStaticField<Context>(
                douyin.ugFileUtils.context
            ) ?: run {
                YLog.error("$TAG: Context from ugFileUtils is null")
                return@intercept uriRet
            }
            val tokenCert = args[3]

            val finalUri = douyin.ugFileUtils.selfClass?.invokeStaticMethod<Uri>(
                douyin.ugFileUtils.getImageUri(),
                context,
                fileName,
                fileMimeType,
                fileRelPath,
                tokenCert
            ) ?: run {
                YLog.error("$TAG: URI for $fileName is null")
                return@intercept uriRet
            }

            // replace the hook's return value with the URI we just created
            args.firstNotNullOfOrNull {
                @Suppress("UNCHECKED_CAST")
                it as? Array<Uri>
            }?.takeIf {
                it.isNotEmpty()
            }?.let {
                it[0] = finalUri
            }
            finalUri
        }.apply {
            onCallbackFailure { _, throwable ->
                YLog.error("$TAG: failed to build URI for image or video", throwable)
            }
        }
    }

    private fun injectEmojiUrls(comment: Any, emojiUrls: List<String>) = runCatching {
        require(douyin.comment.selfClass?.isInstance(comment) == true) {
            "not a comment"
        }

        var imageList = comment.getField<List<*>>(
            douyin.comment.imageList
        )
        if (imageList.isNullOrEmpty()) {
            val newStruct = douyin.commentImageStruct.selfClass?.createInstance()
            imageList = listOf(newStruct)
            comment.setField(
                douyin.comment.imageList,
                imageList
            )
        }

        val targetStruct = imageList.first()
        var urlModel = targetStruct?.getField(
            douyin.commentImageStruct.downloadUrl
        )
        if (urlModel == null) {
            urlModel = douyin.urlModel.selfClass?.createInstance()
            targetStruct?.setField(
                douyin.commentImageStruct.downloadUrl,
                urlModel
            )
        }

        requireNotNull(urlModel) {
            "urlModel is null"
        }.setField(douyin.urlModel.urlList, emojiUrls)
    }

    private fun convertMedia2Gif(mediaPath: String, gifPath: String) = runCatching {
        val heifImage = douyin.heifImage.selfClass?.invokeStaticMethod(
            douyin.heifImage.create(),
            File(mediaPath).readBytes()
        )
        requireNotNull(heifImage) {
            "HeifImage from $mediaPath is null"
        }

        try {
            val frameCount = requireNotNull(
                heifImage.invokeMethod<Int>(
                    douyin.heifImage.getFrameCount()
                )
            ) {
                "frame count is null"
            }
            val frameDuration = requireNotNull(
                heifImage.invokeMethod<IntArray>(
                    douyin.heifImage.getFrameDurations()
                )
            ) {
                "frame durations is null"
            }
            val frameWidth = requireNotNull(
                heifImage.invokeMethod<Int>(
                    douyin.heifImage.getWidth()
                )
            ) {
                "frame width is null"
            }
            val frameHeight = requireNotNull(
                heifImage.invokeMethod<Int>(
                    douyin.heifImage.getHeight()
                )
            ) {
                "frame height is null"
            }

            YLog.info("$TAG: decoding HeifImage ${frameWidth}x$frameHeight, $frameCount frame(s)")

            GifEncoder(SystemFileSystem.sink(Path(gifPath)).buffered()).use { gifEncoder ->
                for (i in 0 until frameCount) {
                    val heifFrame = heifImage.invokeMethod(
                        douyin.heifImage.getFrame(),
                        i
                    )
                    if (heifFrame == null) {
                        YLog.warn("$TAG: frame $i is null, skipping")
                        continue
                    }

                    val frameBitmap = createBitmap(frameWidth, frameHeight)
                    try {
                        heifFrame.invokeMethodOnly(
                            douyin.heifFrame.renderFrame(),
                            frameWidth,
                            frameHeight,
                            frameBitmap
                        )
                        gifEncoder.writeFrame(frameBitmap, frameDuration[i].milliseconds)
                    } catch (e: Exception) {
                        YLog.error("$TAG: failed to render or write frame $i", e)
                    } finally {
                        heifFrame.invokeMethodOnlyQuietly(
                            douyin.heifFrame.dispose()
                        )
                        frameBitmap.recycle()
                    }
                }
            }
        } finally {
            heifImage.invokeMethodOnlyQuietly(
                douyin.heifImage.dispose()
            )
        }
    }
}
