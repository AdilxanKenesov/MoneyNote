package uz.gita.moneynote.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.gita.moneynote.data.model.FamilyInfo
import uz.gita.moneynote.data.model.PorductUIData
import uz.gita.moneynote.data.networking.response.CategoriesResponse
import uz.gita.moneynote.data.networking.response.ExpenseResponse

interface ExpenseRepository {
    suspend fun getCategories(): Result<List<CategoriesResponse>>
//    suspend fun getExpenses(): Result<List<PorductUIData>>
    fun getExpensesFlow(): Flow<Result<List<PorductUIData>>>

    suspend fun deleteExpense(productId: String): Result<String>

    suspend fun addProduct(productName: String, categoryId: Int, count: Int, description: String): Result<String>

    suspend fun addExpense(product: PorductUIData, paidAmount: Double): Result<String>

    suspend fun deleteHistory(): Result<String>
    suspend fun clearBoughtProducts(): Result<String>
    suspend fun updateProductStatus(productId: String, isBought: Boolean): Result<String>
    suspend fun getRemoteFamilyName(): Result<FamilyInfo>
}