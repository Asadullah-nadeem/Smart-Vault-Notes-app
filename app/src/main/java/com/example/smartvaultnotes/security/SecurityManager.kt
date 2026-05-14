package com.example.smartvaultnotes.security

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    private val sharedPrefs: SharedPreferences = context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ALIAS = "SmartVaultKey"
        private const val PIN_KEY = "encrypted_pin"
        private const val IV_KEY = "encryption_iv"
        private const val TRANSFORMATION = "AES/CBC/PKCS7Padding"
    }

    init {
        generateKeyIfNotExists()
    }

    private fun generateKeyIfNotExists() {
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
                .setRandomizedEncryptionRequired(true)
                .build()
            keyGenerator.init(spec)
            keyGenerator.generateKey()
        }
    }

    private fun getSecretKey(): SecretKey {
        return (keyStore.getEntry(KEY_ALIAS, null) as KeyStore.SecretKeyEntry).secretKey
    }

    fun savePin(pin: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
        val iv = cipher.iv
        val encryptedBytes = cipher.doFinal(pin.toByteArray(Charsets.UTF_8))
        
        sharedPrefs.edit()
            .putString(PIN_KEY, Base64.encodeToString(encryptedBytes, Base64.DEFAULT))
            .putString(IV_KEY, Base64.encodeToString(iv, Base64.DEFAULT))
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val encryptedPin = sharedPrefs.getString(PIN_KEY, null) ?: return false
        val ivBase64 = sharedPrefs.getString(IV_KEY, null) ?: return false
        
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val iv = Base64.decode(ivBase64, Base64.DEFAULT)
            cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), IvParameterSpec(iv))
            
            val decryptedBytes = cipher.doFinal(Base64.decode(encryptedPin, Base64.DEFAULT))
            val decryptedPin = String(decryptedBytes, Charsets.UTF_8)
            decryptedPin == pin
        } catch (e: Exception) {
            false
        }
    }

    fun hasPin(): Boolean = sharedPrefs.contains(PIN_KEY)

    fun getDatabasePassphrase(): String {
        // In a real app, this should be more complex and derived securely.
        // For this prototype, we'll use a constant derived from the Keystore.
        return Base64.encodeToString(getSecretKey().encoded, Base64.DEFAULT)
    }
}
