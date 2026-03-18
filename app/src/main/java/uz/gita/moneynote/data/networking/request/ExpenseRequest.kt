package uz.gita.moneynote.data.networking.request

data class ExpenseRequest(
    val categoryId: Int,
    val amount: Double,
    val description: String,
    val date: String
)
