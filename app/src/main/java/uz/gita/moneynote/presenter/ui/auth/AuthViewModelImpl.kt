package uz.gita.moneynote.presenter.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import uz.gita.moneynote.domain.usecase.LoginUseCase
import uz.gita.moneynote.domain.usecase.RegisterUseCase

class AuthViewModelImpl(private val registerUseCase: RegisterUseCase, private val loginUseCase: LoginUseCase): AuthViewModel, ViewModel() {
    private val _loginMessage = MutableStateFlow<String?>(null)
    override val loginMessage: StateFlow<String?> get() = _loginMessage
    private val _registerMessage = MutableStateFlow<String?>(null)
    override val registerMessage: StateFlow<String?>
        get() = _registerMessage


    override fun login(username: String, password: String) {
        viewModelScope.launch {
            val result = loginUseCase(username, password).first()
            result.fold(
                onSuccess = {_loginMessage.value = "Login success"},
                onFailure = {_loginMessage.value = it.message ?: "Login failed"}
            )
        }
    }

    override fun register(username: String, password: String,email: String, familyId: String?, familyName: String?) {
        viewModelScope.launch {
            val result = registerUseCase(username = username, password = password, email = email, familyId = familyId, familyName = familyName).first()
            result.fold(
                onSuccess = {_registerMessage.value = "Register success"},
                onFailure = {_registerMessage.value = it.message ?: "Register failed"}
            )
        }
    }

    override fun clearMessages() {
        _registerMessage.value = null
        _loginMessage.value = null
    }


}