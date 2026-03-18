package uz.gita.moneynote.domain.usecase.usecaseimpl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import uz.gita.moneynote.domain.repository.AuthRepository
import uz.gita.moneynote.domain.usecase.LoginUseCase

class LoginUseCaseImpl(private val repo: AuthRepository): LoginUseCase{
    override fun invoke(username: String, password: String): Flow<Result<String>> = flow {
        emit(repo.login(username = username, password = password))
    }
}