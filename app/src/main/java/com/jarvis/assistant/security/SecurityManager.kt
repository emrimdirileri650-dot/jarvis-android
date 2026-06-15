package com.jarvis.assistant.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import java.security.KeyPairGenerator
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val AES_KEY_ALIAS = "jarvis_aes_key"
        private const val RSA_KEY_ALIAS = "jarvis_rsa_key"
        private const val AES_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_LENGTH = 128
    }

    init { ensureKeysExist() }

    private fun ensureKeysExist() {
        try {
            generateAesKey()
        } catch (e: Exception) {
            Timber.e(e, "Anahtar oluşturulamadı")
        }
    }

    private fun generateAesKey() {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        if (ks.containsAlias(AES_KEY_ALIAS)) return

        val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        kg.init(
            KeyGenParameterSpec.Builder(
                AES_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        kg.generateKey()
        Timber.i("AES anahtarı oluşturuldu")
    }

    fun encrypt(plainText: String): String {
        return try {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val key = ks.getKey(AES_KEY_ALIAS, null) as SecretKey
            val cipher = Cipher.getInstance(AES_TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plainText.toByteArray())
            val combined = iv + encrypted
            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            Timber.e(e, "Şifreleme hatası")
            plainText
        }
    }

    fun decrypt(cipherText: String): String {
        return try {
            val combined = Base64.decode(cipherText, Base64.NO_WRAP)
            val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
            val encrypted = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val key = ks.getKey(AES_KEY_ALIAS, null) as SecretKey
            val cipher = Cipher.getInstance(AES_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
            String(cipher.doFinal(encrypted))
        } catch (e: Exception) {
            Timber.e(e, "Şifre çözme hatası")
            cipherText
        }
    }

    fun generateDeviceToken(): String {
        val random = java.security.SecureRandom()
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP)
    }

    fun hashPin(pin: String, salt: String = ""): String {
        val input = (pin + salt).toByteArray()
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input)
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    fun generateQrPayload(ip: String, port: Int, token: String): String {
        val payload = "$ip:$port:$token"
        return encrypt(payload)
    }

    fun parseQrPayload(qrData: String): Triple<String, Int, String>? {
        return try {
            val decrypted = decrypt(qrData)
            val parts = decrypted.split(":")
            if (parts.size < 3) return null
            Triple(parts[0], parts[1].toInt(), parts[2])
        } catch (e: Exception) {
            Timber.e(e, "QR payload parse hatası")
            null
        }
    }
}
