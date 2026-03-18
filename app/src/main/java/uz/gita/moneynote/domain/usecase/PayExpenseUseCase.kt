package uz.gita.moneynote.domain.usecase

import kotlinx.coroutines.flow.Flow
import uz.gita.moneynote.data.model.PorductUIData

interface PayExpenseUseCase {
    operator fun invoke(product: PorductUIData, amount: Double): Flow<Result<String>>
}