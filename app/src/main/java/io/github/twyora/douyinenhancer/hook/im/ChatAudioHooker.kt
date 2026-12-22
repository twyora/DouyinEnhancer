package io.github.twyora.douyinenhancer.hook.im

import android.content.Context
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.core.view.descendants
import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.hook.log.YLog
import io.github.twyora.douyinenhancer.R
import io.github.twyora.douyinenhancer.config.ConfigManager
import io.github.twyora.douyinenhancer.hook.DouyinBaseHooker
import io.github.twyora.douyinenhancer.hook.HookOnMainProcess
import io.github.twyora.douyinenhancer.utils.Android.toast
import io.github.twyora.douyinenhancer.utils.Reflect.getField
import io.github.twyora.douyinenhancer.utils.Reflect.invokeMethod
import io.github.twyora.douyinenhancer.utils.Reflect.invokeMethodOnly
import io.github.twyora.douyinenhancer.utils.Reflect.invokeStaticMethod
import io.github.twyora.douyinenhancer.utils.Reflect.resolveMethod
import io.github.twyora.douyinenhancer.utils.Reflect.setField
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HookOnMainProcess
object ChatAudioHooker : DouyinBaseHooker() {
    private val TAG = this::class.simpleName

    override fun onHook() {
        if (!ConfigManager.save.downloadChatAudio.value) return

        runCatching {
            val menu = douyin.chatLongPressMenu
            val manager = requireNotNull(menu.selfClass)
            val width = manager.resolveMethod(menu.calculateWidth())
            require(width.self.declaringClass == manager)
            requireNotNull(douyin.chatAudio.selfClass)
            requireNotNull(douyin.chatAudio.parser)

            width.intercept {
                runCatching { addDownloadAction(instance) }.onFailure {
                    YLog.warn("$TAG: cannot add voice download action (${it.javaClass.simpleName})")
                }
                proceed()
            }
        }.onFailure {
            YLog.error("$TAG: failed to install chat audio hook", it)
        }
    }

    private fun addDownloadAction(manager: Any) {
        val menu = douyin.chatLongPressMenu
        val group = manager.invokeMethod(menu.getButtonGroup()) ?: return
        val layout = group.getField<ViewGroup>(menu.layout) ?: return
        // The host clears the group on every bind and uses the unkeyed view tag for layout coordinates.
        if (layout.childCount == 0 || layout.getChildAt(layout.childCount - 1) is DownloadButton) return
        val message = group.getField(menu.message) ?: return
        val audio = douyin.chatAudio
        if (audio.parser?.invokeStaticMethod(audio.audioContent(), message) == null || !isAvailable(message)) return

        val sample = layout.descendants.filterIsInstance<TextView>().firstOrNull() ?: return
        val size = layout.getChildAt(0).layoutParams
        val label = TextView(layout.context).apply {
            gravity = Gravity.CENTER
            text = module.resources.getString(R.string.chat_audio_download)
            setTextColor(sample.textColors)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, sample.textSize)
            compoundDrawablePadding = sample.compoundDrawablePadding
            val icon = module.resources.getDrawable(R.drawable.ic_chat_audio_download, null).mutate()
            icon.setTint(sample.currentTextColor)
            setCompoundDrawablesRelativeWithIntrinsicBounds(null, icon, null, null)
        }
        val button = DownloadButton(layout.context).apply {
            // Center the icon and text as one unit, while keeping the whole menu cell clickable.
            addView(label, FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, Gravity.CENTER))
            setOnClickListener {
                isEnabled = false
                runCatching { manager.invokeMethod<PopupWindow>(menu.getPopup())?.dismiss() }.onFailure {
                    YLog.warn("$TAG: cannot dismiss chat menu (${it.javaClass.simpleName})")
                }
                download(context.applicationContext, message)
            }
        }
        // Use the layout's own LayoutParams implementation and let the host calculate wrapping and positioning.
        layout.addView(button, size.width, size.height)
        try {
            group.setField(menu.buttonCount, layout.childCount)
        } catch (error: Throwable) {
            layout.removeView(button)
            throw error
        }
    }

    private fun isAvailable(message: Any): Boolean {
        val audio = douyin.chatAudio
        return audio.selfClass?.invokeStaticMethod<Boolean>(audio.isAvailable(), message) == true
    }

    private fun download(context: Context, message: Any) {
        CoroutineScope(Dispatchers.IO).launch {
            val result = runCatching {
                val file = getAudioFile(message)
                if (file == null || !isAvailable(message)) {
                    R.string.chat_audio_unavailable
                } else {
                    ChatAudioSaver.save(context, file)
                    R.string.chat_audio_saved
                }
            }.getOrElse {
                YLog.warn("$TAG: voice download failed (${it.javaClass.simpleName})")
                R.string.chat_audio_save_failed
            }
            context.toast(module.resources.getString(result))
        }
    }

    private suspend fun getAudioFile(message: Any): File? {
        val audio = douyin.chatAudio
        val cache = requireNotNull(audio.selfClass)
        fun localFile() = cache.invokeStaticMethod<File>(audio.localFile(), message)?.takeIf { it.isFile && it.length() > 0 }

        if (!isAvailable(message)) return null
        localFile()?.let { return it }
        // Use the host's prefetch path. Registering a download callback would replace the active playback callback.
        val downloader = audio.downloader ?: return null
        withContext(Dispatchers.Main.immediate) {
            val processor = requireNotNull(downloader.invokeStaticMethod(audio.downloaderInstance()))
            processor.invokeMethodOnly(audio.preDownload(), message)
        }
        repeat(24) {
            delay(500)
            localFile()?.let { return it }
        }
        return null
    }

    private class DownloadButton(context: Context) : FrameLayout(context)
}
