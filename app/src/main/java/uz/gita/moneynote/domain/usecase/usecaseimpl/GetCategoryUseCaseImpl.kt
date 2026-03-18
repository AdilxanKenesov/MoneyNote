package uz.gita.moneynote.domain.usecase.usecaseimpl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import uz.gita.moneynote.data.networking.response.CategoriesResponse
import uz.gita.moneynote.domain.repository.ExpenseRepository
import uz.gita.moneynote.domain.usecase.GetCategoryUseCase

class GetCategoryUseCaseImpl(private val repo: ExpenseRepository) : GetCategoryUseCase {

    override fun invoke(): Flow<Result<List<CategoriesResponse>>> = flow {
        val result = repo.getCategories()
        emit(result)
    }
}