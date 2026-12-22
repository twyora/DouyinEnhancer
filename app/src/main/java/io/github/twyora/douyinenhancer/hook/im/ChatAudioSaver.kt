package io.github.twyora.douyinenhancer.hook.im

import android.content.ContentValues
import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileDescriptor
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import java.util.UUID

internal object ChatAudioSaver {
    private const val DIRECTORY = "douyin/audio"

    fun save(context: Context, file: File) {
        require(file.isFile)
        file.inputStream().use { input ->
            val size = input.channel.size()
            require(size > 0)
            val mimeType = audioMimeType(input.fd)
            val extension = when (mimeType) {
                "audio/mp4" -> "m4a"
                "audio/mpeg" -> "mp3"
                else -> requireNotNull(MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType))
            }
            val name = "voice_${UUID.randomUUID()}.$extension"

            fun copyTo(output: OutputStream) {
                output.use {
                    input.channel.position(0)
                    check(input.copyTo(it) == size && input.channel.size() == size)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_MUSIC}/$DIRECTORY")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val uri = checkNotNull(resolver.insert(collection, values))
                try {
                    copyTo(checkNotNull(resolver.openOutputStream(uri)))
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    check(resolver.update(uri, values, null, null) == 1)
                } catch (error: Throwable) {
                    runCatching { resolver.delete(uri, null, null) }.onFailure(error::addSuppressed)
                    throw error
                }
            } else {
                @Suppress("DEPRECATION")
                val folder = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), DIRECTORY)
                check(folder.mkdirs() || folder.isDirectory)
                val target = File(folder, name).toPath()
                val output = Files.newOutputStream(target, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
                try {
                    copyTo(output)
                    MediaScannerConnection.scanFile(context, arrayOf(target.toString()), arrayOf(mimeType), null)
                } catch (error: Throwable) {
                    runCatching { Files.deleteIfExists(target) }.onFailure(error::addSuppressed)
                    throw error
                }
            }
        }
    }

    private fun audioMimeType(fd: FileDescriptor): String {
        val metadata = MediaMetadataRetriever()
        try {
            metadata.setDataSource(fd)
            require(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) == "yes")
            require(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) != "yes")
            return when (val type = metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)) {
                "video/mp4", "audio/x-m4a" -> "audio/mp4"
                "video/3gpp" -> "audio/3gpp"
                else -> requireNotNull(type?.takeIf { it.startsWith("audio/") })
            }
        } finally {
            metadata.release()
        }
    }
}
