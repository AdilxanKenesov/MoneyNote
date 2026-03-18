package uz.gita.moneynote.presenter.ui.auth

import kotlinx.coroutines.flow.StateFlow

interface AuthViewModel {
    val loginMessage: StateFlow<String?>
    val registerMessage: StateFlow<String?>

    fun login(username: String, password: String)
    fun register(username: String, password: String,email: String, familyId: String?, familyName: String?)
    fun clearMessages()
}