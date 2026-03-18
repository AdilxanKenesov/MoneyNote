package uz.gita.moneynote.presenter.ui.addproduct

import kotlinx.coroutines.flow.StateFlow
import uz.gita.moneynote.data.networking.response.CategoriesResponse

interface AddProductViewModel {
    val message: StateFlow<String?>
    val categories: StateFlow<List<CategoriesResponse>>
    fun addProduct(name: String, catId: Int, count: Double, desc: String)
    fun getCategories()
}