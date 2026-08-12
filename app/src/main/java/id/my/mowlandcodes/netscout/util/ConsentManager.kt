package id.my.mowlandcodes.netscout.util

import android.content.Context
import android.content.SharedPreferences

class ConsentManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    var hasAcceptedConsent: Boolean
        get() = prefs.getBoolean(KEY_CONSENT_ACCEPTED, false)
        set(value) = prefs.edit().putBoolean(KEY_CONSENT_ACCEPTED, value).apply()

    companion object {
        private const val PREF_NAME = "netscout_consent_prefs"
        private const val KEY_CONSENT_ACCEPTED = "consent_accepted"
    }
}
