package uz.gita.moneynote.presenter.ui.home

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import uz.gita.moneynote.data.model.FamilyInfo
import uz.gita.moneynote.data.model.PorductUIData
import uz.gita.moneynote.data.networking.response.CategoriesResponse

interface HomeViewModel {
    val products: StateFlow<List<PorductUIData>>
    val categories: StateFlow<List<CategoriesResponse>>
    val familyInfo: StateFlow<FamilyInfo?>
    val error: SharedFlow<String>

    val isAnySelected: StateFlow<Boolean>
    val totalSum: StateFlow<Double>

    fun loadInitialData()
    fun logout()
    fun payProduct(productId: String)
    fun deleteProduct(productId: String)
    fun clearBoughtProducts()
}