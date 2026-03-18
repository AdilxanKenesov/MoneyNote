//package uz.gita.moneynote.domain.usecase.usecaseimpl
//
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.flow
//import uz.gita.moneynote.data.model.PorductUIData
//import uz.gita.moneynote.domain.repository.ExpenseRepository
//import uz.gita.moneynote.domain.usecase.GetExpensesUseCase
//
//class GetExpensesUseCaseImpl(private val repo: ExpenseRepository) : GetExpensesUseCase {
//    override fun invoke(): Flow<Result<List<PorductUIData>>> = flow {
//        emit(repo.getExpensesFlow())
//    }
//}