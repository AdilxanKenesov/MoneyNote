package uz.gita.moneynote.presenter.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uz.gita.moneynote.data.repositoryimpl.AuthRepositoryImpl
import uz.gita.moneynote.domain.usecase.usecaseimpl.LoginUseCaseImpl
import uz.gita.moneynote.domain.usecase.usecaseimpl.RegisterUseCaseImpl

@Suppress("UNCHECKED_CAST")
class AuthViewModelFactory: ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModelImpl(RegisterUseCaseImpl(AuthRepositoryImpl.getInstance()), LoginUseCaseImpl(AuthRepositoryImpl.getInstance())) as T
    }
}

