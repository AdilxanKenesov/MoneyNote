package uz.gita.moneynote.domain.usecase.usecaseimpl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import uz.gita.moneynote.domain.repository.ExpenseRepository
import uz.gita.moneynote.domain.usecase.AddProductUseCase

class AddProductUseCaseImpl(private val repo: ExpenseRepository) : AddProductUseCase {
    override fun invoke(name: String, catId: Int, count: Double, desc: String): Flow<Result<String>> = flow {
        emit(repo.addProduct(name, catId, count, desc))
    }
}