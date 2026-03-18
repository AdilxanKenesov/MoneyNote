package uz.gita.moneynote.domain.usecase

import kotlinx.coroutines.flow.Flow
import uz.gita.moneynote.data.networking.response.CategoriesResponse

interface GetCategoryUseCase {
    operator fun invoke(): Flow<Result<List<CategoriesResponse>>>
}