package uz.gita.moneynote.domain.usecase

import kotlinx.coroutines.flow.Flow

interface RegisterUseCase {
    operator fun invoke(username: String, password: String, email: String, familyId: String?, familyName: String?): Flow<Result<String>>
}