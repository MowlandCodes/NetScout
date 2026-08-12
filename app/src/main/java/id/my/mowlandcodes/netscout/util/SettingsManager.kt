package id.my.mowlandcodes.netscout.util

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

class SettingsManager(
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

    var nvdApiKey: String?
        get() = prefs.getString(KEY_NVD_API_KEY, null)
        set(value) {
            if (value.isNullOrEmpty()) {
                prefs.edit().remove(KEY_NVD_API_KEY).apply()
            } else {
                prefs.edit().putString(KEY_NVD_API_KEY, value).apply()
            }
        }

    companion object {
        private const val PREF_NAME = "netscout_encrypted_settings"
        private const val KEY_NVD_API_KEY = "nvd_api_key"
    }
}
