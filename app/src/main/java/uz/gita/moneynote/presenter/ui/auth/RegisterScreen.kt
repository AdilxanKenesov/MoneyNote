package uz.gita.moneynote.presenter.ui.auth

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dev.androidbroadcast.vbpd.viewBinding
import uz.gita.moneynote.R
import uz.gita.moneynote.databinding.RegisterScreenBinding
import uz.gita.moneynote.util.NotificationType
import uz.gita.moneynote.util.showNotification

class RegisterScreen: Fragment(R.layout.register_screen) {
    private val binding by viewBinding(RegisterScreenBinding::bind)
    private val viewModel: AuthViewModel by viewModels<AuthViewModelImpl>{ AuthViewModelFactory() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imgNoSelected.setOnClickListener {
            showFamilyNameContainer()
        }

        binding.imgSelected.setOnClickListener {
            showFamilyIdContainer()
        }

        binding.btnLogin.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnStart.setOnClickListener {
            if (textInputError()) {
                val userName = binding.etName.text.toString().trim()
                val email = binding.etEmail.text.toString().trim()
                val password = binding.etPassword.text.toString().trim()

                var familyId: String? = null
                var familyName: String? = null
                if (binding.containerFmId.visibility == View.VISIBLE) {
                    familyId = binding.etFamilyId.text.toString().trim()
                } else {
                    familyName = binding.etFamilyName.text.toString().trim()
                }

                viewModel.register(username = userName, email = email, password = password, familyId = familyId, familyName = familyName)
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.registerMessage.collect { message ->
                message?.let {
                    if (it.equals("Register Success", ignoreCase = true)) {
                        requireActivity().showNotification(it, NotificationType.SUCCESS)

                        viewModel.clearMessages()

                        findNavController().navigate(R.id.action_registerScreen_to_loginScreen)
                    } else {
                        requireActivity().showNotification(it, NotificationType.WARNING)

                        viewModel.clearMessages()
                    }
                }
            }
        }
    }


    private fun showFamilyNameContainer() {
        binding.containerFmId.visibility = View.GONE
        binding.containerFmName.visibility = View.VISIBLE
        binding.etFamilyId.text?.clear()


    }

    private fun showFamilyIdContainer() {
        binding.containerFmName.visibility = View.GONE
        binding.containerFmId.visibility = View.VISIBLE
        binding.etFamilyName.text?.clear()
    }

    private fun textInputError(): Boolean {
        var isValid = true
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (name.isEmpty()) {
            binding.layoutName.error = "Ismni kiriting"
            isValid = false
        } else {
            binding.layoutName.error = null
        }

        if (email.isEmpty()) {
            binding.layoutEmail.error = "Emailni kiriting"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.layoutEmail.error = "Email formatini noto'g'ri (masalan: namuna@gmail.com)"
            isValid = false
        } else {
            binding.layoutEmail.error = null
        }

        if (password.isEmpty()) {
            binding.layoutPassword.error = "Parol kiriting"
            isValid = false
        } else if (password.length < 6) {
            binding.layoutPassword.error = "Parol kamida 6 belgidan iborat bo'lishi kerak"
            isValid = false
        } else {
            binding.layoutPassword.error = null
        }

        if (binding.containerFmId.visibility == View.VISIBLE) {
            val familyId = binding.etFamilyId.text.toString().trim()
            if (familyId.isEmpty()) {
                binding.layoutFamilyId.error = "Oila ID-sini kiriting"
                isValid = false
            } else {
                binding.layoutFamilyId.error = null
            }
        } else if (binding.containerFmName.visibility == View.VISIBLE) {
            val familyName = binding.etFamilyName.text.toString().trim()
            if (familyName.isEmpty()) {
                binding.layoutFamilyName.error = "Oila nomini kiriting"
                isValid = false
            } else {
                binding.layoutFamilyName.error = null
            }
        }

        return isValid
    }
}