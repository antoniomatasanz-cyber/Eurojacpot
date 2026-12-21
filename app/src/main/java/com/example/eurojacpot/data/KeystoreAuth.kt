package com.example.eurojacpot.data

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Hardware-backed unlock protection using the Android Keystore.
 *
 * A 256-bit AES key is generated in the Keystore (StrongBox when available)
 * with biometric authentication required on EVERY use. A fixed token is
 * encrypted with that key at setup; unlocking requires decrypting it again
 * through a BiometricPrompt CryptoObject, so possession of the hardware key
 * plus a fresh biometric is mandatory.
 */
class KeystoreAuth(context: Context) {
    private val prefs = context.getSharedPreferences("eurojackpot_security", Context.MODE_PRIVATE)
    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private val keyAlias = "eurojacpot_unlock_key"
    private val dataPrefKey = "unlock_ciphertext"
    private val unlockToken = "EUROJACKPOT_UNLOCK_OK".toByteArray(Charsets.UTF_8)

    fun isConfigured(): Boolean =
        keyStore.containsAlias(keyAlias) && prefs.contains(dataPrefKey)

    fun ensureKey() {
        if (keyStore.containsAlias(keyAlias)) return

        // Try StrongBox + current auth type first; fall back to regular Keystore
        // and to the legacy fingerprint auth type on older Keystore implementations.
        val attempts = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                add(true to KeyProperties.AUTH_BIOMETRIC_STRONG)
            }
            add(false to KeyProperties.AUTH_BIOMETRIC_STRONG)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                add(true to LEGACY_FINGERPRINT_AUTH)
            }
            add(false to LEGACY_FINGERPRINT_AUTH)
        }

        var lastError: Exception? = null
        for ((strongBox, authType) in attempts) {
            try {
                generateKey(strongBox, authType)
                return
            } catch (e: Exception) {
                Log.w("Eurojacpot", "Fallo generar clave strongBox=$strongBox authType=$authType", e)
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("No se pudo generar la clave del Keystore")
    }

    private fun generateKey(strongBox: Boolean, authType: Int) {
        val builder = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(true)
            .setUserAuthenticationParameters(0, authType)
            .setInvalidatedByBiometricEnrollment(false)

        if (strongBox && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            builder.setIsStrongBoxBacked(true)
        }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(builder.build())
        generator.generateKey()
    }

    fun newEncryptCipher(): Cipher {
        val key = keyStore.getKey(keyAlias, null) as SecretKey
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, key)
        }
    }

    fun newDecryptCipher(): Cipher? {
        val data = storedData() ?: return null
        val iv = data.copyOfRange(0, GCM_IV_SIZE)
        val key = keyStore.getKey(keyAlias, null) as SecretKey
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        }
    }

    /** Call with the cipher from a successful setup CryptoObject. */
    fun saveEncryptedToken(cipher: Cipher) {
        val ciphertext = cipher.doFinal(unlockToken)
        val payload = cipher.iv + ciphertext
        prefs.edit()
            .putString(dataPrefKey, Base64.encodeToString(payload, Base64.NO_WRAP))
            .apply()
    }

    /** Call with the cipher from a successful unlock CryptoObject. */
    fun verifyUnlocked(cipher: Cipher): Boolean {
        val data = storedData() ?: return false
        val ciphertext = data.copyOfRange(GCM_IV_SIZE, data.size)
        val plain = cipher.doFinal(ciphertext)
        return plain.contentEquals(unlockToken)
    }

    private fun storedData(): ByteArray? {
        val encoded = prefs.getString(dataPrefKey, null) ?: return null
        return try {
            Base64.decode(encoded, Base64.NO_WRAP)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    private companion object {
        const val GCM_IV_SIZE = 12
        /** Legacy KeyProperties.AUTHENTICATION_TYPE_FINGERPRINT value. */
        const val LEGACY_FINGERPRINT_AUTH = 1
    }
}
