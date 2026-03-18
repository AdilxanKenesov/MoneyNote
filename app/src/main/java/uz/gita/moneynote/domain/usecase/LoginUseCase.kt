package uz.gita.moneynote.domain.usecase

import kotlinx.coroutines.flow.Flow

interface LoginUseCase {
    operator fun invoke(username: String, password: String): Flow<Result<String>>
}