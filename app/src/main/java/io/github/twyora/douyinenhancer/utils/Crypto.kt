package io.github.twyora.douyinenhancer.utils

import java.io.InputStream
import java.io.StringReader
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import org.apache.commons.io.input.ReaderInputStream

object Crypto {
    private fun ByteArray.hex(): String = this.joinToString("") {
        "%02x".format(it.toInt() and 0xff)
    }

    private fun InputStream.forEachChunk(bufferSize: Int = DEFAULT_BUFFER_SIZE, block: (ByteArray, Int) -> Unit) {
        val buf = ByteArray(bufferSize)
        var len = -1
        while (
            this.read(buf).also {
                len = it
            } != -1
        ) {
            block(buf, len)
        }
    }

    private fun InputStream.forEachChunk(bufferSize: Int = DEFAULT_BUFFER_SIZE, block: (ByteArray) -> Unit) {
        this.forEachChunk(bufferSize) { buf, len ->
            block(buf.copyOfRange(0, len))
        }
    }

    private fun InputStream.digest(algorithm: String): ByteArray {
        val md = MessageDigest.getInstance(algorithm)

        this.forEachChunk { buf, len ->
            md.update(buf, 0, len)
        }

        return md.digest()
    }

    fun InputStream.md5(): ByteArray = this.digest("MD5")

    fun InputStream.md5Hex(): String = this.md5().hex()

    fun String.md5(): ByteArray {
        ReaderInputStream.builder().apply {
            reader = StringReader(this@md5)
            charset = Charsets.UTF_8
        }.get().use {
            return it.md5()
        }
    }

    fun String.md5Hex(): String = this.md5().hex()

    fun InputStream.sha256(): ByteArray = this.digest("SHA-256")

    fun InputStream.sha256Hex(): String = this.sha256().hex()

    fun String.sha256(): ByteArray {
        ReaderInputStream.builder().apply {
            reader = StringReader(this@sha256)
            charset = Charsets.UTF_8
        }.get().use {
            return it.sha256()
        }
    }

    fun String.sha256Hex(): String = this.sha256().hex()

    fun InputStream.verifySha256RsaSignature(signatureBytes: ByteArray, publicKeyBytes: ByteArray): Result<Boolean> = runCatching {
        val publicKey = KeyFactory.getInstance("RSA").generatePublic(
            X509EncodedKeySpec(publicKeyBytes)
        )

        val sig = Signature.getInstance("SHA256withRSA")
        sig.initVerify(publicKey)

        this.forEachChunk { buf, len ->
            sig.update(buf, 0, len)
        }

        sig.verify(signatureBytes)
    }
}
