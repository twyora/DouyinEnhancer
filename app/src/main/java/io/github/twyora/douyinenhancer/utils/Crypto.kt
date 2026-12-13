package io.github.twyora.douyinenhancer.utils

import com.highcapable.yukihookapi.hook.log.YLog
import java.io.InputStream
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

object Crypto {
    fun String.md5Hex(): String {
        val digest = MessageDigest.getInstance("MD5")
        return digest.digest(this.toByteArray(Charsets.UTF_8)).joinToString("") {
            "%02x".format(it)
        }
    }

    fun InputStream.sha256Hex(): String {
        val digest = MessageDigest.getInstance("SHA-256")
        this.use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var read = input.read(buffer)
            while (read != -1) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
        }
        return digest.digest().joinToString("") {
            "%02x".format(it)
        }
    }

    fun verifySha256RsaSignature(dataStream: InputStream, signatureBytes: ByteArray, publicKeyBytes: ByteArray): Boolean = runCatching {
        val publicKey = KeyFactory.getInstance("RSA").generatePublic(
            X509EncodedKeySpec(publicKeyBytes)
        )

        val sig = Signature.getInstance("SHA256withRSA")
        sig.initVerify(publicKey)

        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var read = 0
        while (
            dataStream.read(buffer).also {
                read = it
            } != -1
        ) {
            sig.update(buffer, 0, read)
        }

        sig.verify(signatureBytes)
    }.onFailure {
        YLog.error("failed to verify SHA256-RSA signature", it)
    }.getOrDefault(false)
}
