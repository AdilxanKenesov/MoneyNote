package uz.gita.moneynote.domain.usecase

import kotlinx.coroutines.flow.Flow

interface AddProductUseCase {
    operator fun invoke(name: String, catId: Int, count: Int, desc: String): Flow<Result<String>>
}