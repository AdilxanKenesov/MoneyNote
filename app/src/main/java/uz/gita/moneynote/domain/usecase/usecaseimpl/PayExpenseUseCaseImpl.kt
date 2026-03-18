package uz.gita.moneynote.domain.usecase.usecaseimpl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import uz.gita.moneynote.data.model.PorductUIData
import uz.gita.moneynote.domain.repository.ExpenseRepository
import uz.gita.moneynote.domain.usecase.PayExpenseUseCase

class PayExpenseUseCaseImpl(private val repo: ExpenseRepository) : PayExpenseUseCase {
    override fun invoke(product: PorductUIData, amount: Double): Flow<Result<String>> = flow {
        emit(repo.addExpense(product, amount))
    }
}