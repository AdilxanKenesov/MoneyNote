package uz.gita.moneynote.presenter.ui.auth

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dev.androidbroadcast.vbpd.viewBinding
import uz.gita.moneynote.R
import uz.gita.moneynote.databinding.LoginScreenBinding
import uz.gita.moneynote.util.NotificationType
import uz.gita.moneynote.util.showNotification
import kotlin.getValue

class LoginScreen: Fragment(R.layout.login_screen) {
    private val binding by viewBinding(LoginScreenBinding::bind)
    private val viewModel: AuthViewModel by viewModels<AuthViewModelImpl>{ AuthViewModelFactory() }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginScreen_to_registerScreen)
        }

        binding.btnStart.setOnClickListener {
            if (textInputlayoutError()) {
                val name = binding.etName.text.toString().trim()
                val password = binding.etPassword.text.toString().trim()

                viewModel.login(username = name, password = password)
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.loginMessage.collect { message ->
                message?.let {
                    if (it.equals("Login success", ignoreCase = true)) {
                        requireActivity().showNotification(it, NotificationType.SUCCESS)

                        viewModel.clearMessages()

                        findNavController().navigate(R.id.action_loginScreen_to_homeScreen)
                    } else {
                        requireActivity().showNotification(it, NotificationType.WARNING)

                        viewModel.clearMessages()
                    }
                }
            }
        }

    }

    private fun textInputlayoutError(): Boolean{
        var isValid = true

        val name = binding.etName.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (name.isEmpty()){
            binding.layoutEmail.error = "Ismn kiriting"
            isValid = false
        }else{
            binding.layoutEmail.error = null
        }
        if (password.isEmpty()){
            binding.layoutPassword.error = "Parol kiriting"
            isValid = false
        }else if (password.length < 6){
            binding.layoutPassword.error = "Parol kamida 6 belgidan iborat bolishi kerak"
        }else{
            binding.layoutPassword.error = null
        }

        return isValid

    }
}