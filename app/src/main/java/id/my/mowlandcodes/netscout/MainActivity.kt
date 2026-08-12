package id.my.mowlandcodes.netscout

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import id.my.mowlandcodes.netscout.databinding.ActivityMainBinding
import id.my.mowlandcodes.netscout.util.ConsentManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var consentManager: ConsentManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        consentManager = ConsentManager(this)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigation.setupWithNavController(navController)

        checkFirstRunConsent()
    }

    private fun checkFirstRunConsent() {
        if (!consentManager.hasAcceptedConsent) {
            showConsentDialog()
        }
    }

    private fun showConsentDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.consent_dialog_title)
            .setMessage(R.string.consent_dialog_message)
            .setCancelable(false)
            .setPositiveButton(R.string.consent_dialog_accept) { dialog, _ ->
                consentManager.hasAcceptedConsent = true
                dialog.dismiss()
            }
            .setNegativeButton(R.string.consent_dialog_decline) { _, _ ->
                finish()
            }
            .show()
    }
}
