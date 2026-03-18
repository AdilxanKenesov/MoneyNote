package uz.gita.moneynote.domain.usecase.usecaseimpl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import uz.gita.moneynote.domain.repository.AuthRepository
import uz.gita.moneynote.domain.usecase.RegisterUseCase

class RegisterUseCaseImpl(private val repo: AuthRepository): RegisterUseCase{
    override fun invoke(username: String, password: String, email: String, familyId: String?, familyName: String?): Flow<Result<String>> = flow {
        emit(repo.register(username = username, password = password, email = email, familyId = familyId, familyName = familyName))
    }
}