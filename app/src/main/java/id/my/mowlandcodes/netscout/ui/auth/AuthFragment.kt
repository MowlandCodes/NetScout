package id.my.mowlandcodes.netscout.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import id.my.mowlandcodes.netscout.R
import id.my.mowlandcodes.netscout.databinding.FragmentAuthBinding
import id.my.mowlandcodes.netscout.util.AuthManager

class AuthFragment : Fragment() {
    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!

    private lateinit var authManager: AuthManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authManager = AuthManager(requireContext())

        setupListeners()
        promptBiometricIfAvailable()
    }

    private fun setupListeners() {
        binding.btnUnlockWithPin.setOnClickListener {
            val enteredPin = binding.etPinInput.text.toString().trim()
            if (authManager.verifyPin(enteredPin)) {
                onAuthenticationSuccess()
            } else {
                Toast.makeText(requireContext(), "Invalid PIN. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnUnlockWithBiometric.setOnClickListener {
            showBiometricPrompt()
        }
    }

    private fun promptBiometricIfAvailable() {
        showBiometricPrompt()
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(requireContext())
        val biometricPrompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onAuthenticationSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // User can fall back to PIN entry
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(requireContext(), "Biometric authentication failed", Toast.LENGTH_SHORT).show()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("NetScout Security Gate")
            .setSubtitle("Authenticate to access network audit history")
            .setNegativeButtonText("Use PIN")
            .build()

        try {
            biometricPrompt.authenticate(promptInfo)
        } catch (e: Exception) {
            // Biometric not supported or configured on device
        }
    }

    private fun onAuthenticationSuccess() {
        Toast.makeText(requireContext(), "Authentication Successful", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
