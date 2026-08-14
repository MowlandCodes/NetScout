package id.my.mowlandcodes.netscout.util

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

class AuthManager(
    context: Context,
    customPrefs: SharedPreferences? = null
) {
    private val prefs: SharedPreferences = customPrefs ?: try {
        val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
        EncryptedSharedPreferences.create(
            PREF_NAME,
            masterKeyAlias,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Throwable) {
        context.getSharedPreferences("${PREF_NAME}_fallback", Context.MODE_PRIVATE)
    }

    var isSecurityPinEnabled: Boolean
        get() = prefs.getBoolean(KEY_PIN_ENABLED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_PIN_ENABLED, value).apply()
        }

    fun setPin(pin: String): Boolean {
        if (pin.length < 4) return false
        prefs.edit().putString(KEY_USER_PIN, pin).apply()
        isSecurityPinEnabled = true
        return true
    }

    fun verifyPin(pin: String): Boolean {
        val storedPin = prefs.getString(KEY_USER_PIN, null)
        return storedPin != null && storedPin == pin
    }

    fun clearPin() {
        prefs.edit().remove(KEY_USER_PIN).apply()
        isSecurityPinEnabled = false
    }

    fun isPinSet(): Boolean {
        return !prefs.getString(KEY_USER_PIN, null).isNullOrEmpty()
    }

    companion object {
        private const val PREF_NAME = "netscout_auth_encrypted_prefs"
        private const val KEY_PIN_ENABLED = "key_pin_enabled"
        private const val KEY_USER_PIN = "key_user_pin"
    }
}
