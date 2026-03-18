package uz.gita.moneynote.domain.usecase

import kotlinx.coroutines.flow.Flow
import uz.gita.moneynote.data.model.PorductUIData

interface GetExpensesUseCase {
    operator fun invoke(): Flow<Result<List<PorductUIData>>>
}