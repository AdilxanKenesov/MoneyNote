package uz.gita.moneynote.data.networking.response

data class ExpenseResponse(
    val id: Int,
    val categoryId: Int,
    val amount: Double,
    val description: String,
    val date: String
)
