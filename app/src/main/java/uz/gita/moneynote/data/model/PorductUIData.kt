package uz.gita.moneynote.data.model

data class PorductUIData(
    val id: String = "",
    val name: String = "",
    val count: Double = 0.0,
    val amount: Double = 0.0,
    val categoryId: Int = 0,
    val isBought: Boolean = false,
    val date: String = "",
    val additionalInfo: String = ""
)
