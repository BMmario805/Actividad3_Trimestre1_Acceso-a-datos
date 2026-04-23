package com.example.login.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.login.MainActivity
import com.example.login.R
import com.example.login.databinding.FragmentRegisterBinding
import com.example.login.util.FirebaseInitializer
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().title = getString(R.string.register_title)

        binding.tvFirebaseNotice.isVisible = !FirebaseInitializer.hasValidConfig(requireContext())
        binding.tvFirebaseNotice.text = getString(R.string.firebase_not_configured)

        binding.btnRegister.setOnClickListener { submitRegister() }
        binding.tvGoToLogin.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun submitRegister() {
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString()?.trim().orEmpty()
        val confirmPassword = binding.etConfirmPassword.text?.toString()?.trim().orEmpty()

        binding.emailLayout.error = null
        binding.passwordLayout.error = null
        binding.confirmPasswordLayout.error = null

        var hasError = false
        if (email.isBlank()) {
            binding.emailLayout.error = getString(R.string.required_field)
            hasError = true
        }
        if (password.isBlank()) {
            binding.passwordLayout.error = getString(R.string.required_field)
            hasError = true
        }
        if (confirmPassword.isBlank()) {
            binding.confirmPasswordLayout.error = getString(R.string.required_field)
            hasError = true
        }
        if (password != confirmPassword) {
            binding.confirmPasswordLayout.error = getString(R.string.password_mismatch)
            hasError = true
        }
        if (hasError) {
            showMessage(R.string.invalid_credentials)
            return
        }

        if (!FirebaseInitializer.initialize(requireContext())) {
            showMessage(R.string.firebase_not_configured)
            return
        }

        setLoading(true)
        FirebaseAuth.getInstance()
            .createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(requireActivity()) { result ->
                setLoading(false)
                if (result.isSuccessful) {
                    showMessage(R.string.register_success)
                    (activity as? MainActivity)?.onAuthenticationSuccessful()
                } else {
                    showMessage(result.exception?.localizedMessage ?: getString(R.string.auth_error))
                }
            }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.progressBar.isVisible = isLoading
        binding.btnRegister.isEnabled = !isLoading
        binding.tvGoToLogin.isEnabled = !isLoading
    }

    private fun showMessage(messageRes: Int) {
        Snackbar.make(binding.root, messageRes, Snackbar.LENGTH_LONG).show()
    }

    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
