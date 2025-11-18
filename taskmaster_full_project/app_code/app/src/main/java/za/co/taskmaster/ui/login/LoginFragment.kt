package za.co.taskmaster.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import za.co.taskmaster.databinding.FragmentLoginBinding
import za.co.taskmaster.R
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import android.content.Context

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString()
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill email + password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            findNavController().navigate(R.id.dashboardFragment)
        }

        binding.btnGoogle.setOnClickListener {
            Toast.makeText(requireContext(),"Google Sign-In (placeholder)", Toast.LENGTH_SHORT).show()
        }

        binding.btnBiometric.setOnClickListener { tryBiometricLogin() }
    }


    private fun tryBiometricLogin() {
        val prefs = requireContext().getSharedPreferences("task_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("biometrics_enabled", false)
        if (!enabled) {
            Toast.makeText(requireContext(), "Biometrics not enabled", Toast.LENGTH_SHORT).show()
            return
        }
        val biometricManager = BiometricManager.from(requireContext())
        if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL) != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(requireContext(), "Biometric not available on this device", Toast.LENGTH_SHORT).show()
            return
        }
        val executor = ContextCompat.getMainExecutor(requireContext())
        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                // navigate to dashboard on success
                findNavController().navigate(za.co.taskmaster.R.id.action_global_dashboardFragment)
            }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(requireContext(), "Authentication error: $errString", Toast.LENGTH_SHORT).show()
            }
            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Toast.makeText(requireContext(), "Authentication failed", Toast.LENGTH_SHORT).show()
            }
        })
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock TaskMaster")
            .setSubtitle("Use fingerprint or face to sign in")
            .setNegativeButtonText("Use password")
            .build()
        prompt.authenticate(promptInfo)
    }

    override fun onDestroyView() {

        super.onDestroyView()
        _binding = null
    }
}
