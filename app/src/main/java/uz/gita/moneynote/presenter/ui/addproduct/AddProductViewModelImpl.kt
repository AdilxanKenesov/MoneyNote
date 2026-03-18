package uz.gita.moneynote.presenter.ui.addproduct

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uz.gita.moneynote.data.networking.response.CategoriesResponse
import uz.gita.moneynote.domain.usecase.AddProductUseCase
import uz.gita.moneynote.domain.usecase.GetCategoryUseCase

class AddProductViewModelImpl(private val addProdUseCase: AddProductUseCase, private val getCategoryUseCase: GetCategoryUseCase ) : AddProductViewModel, ViewModel() {

    private val _message = MutableStateFlow<String?>(null)
    override val message: StateFlow<String?> = _message.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoriesResponse>>(emptyList())
    override val categories: StateFlow<List<CategoriesResponse>> = _categories.asStateFlow()

    init {
        getCategories()
    }

    override fun getCategories() {
        viewModelScope.launch {
            getCategoryUseCase().collect { result ->
                result.onSuccess { list ->
                    _categories.value = list
                }.onFailure { throwable ->
                    _message.value = "Kategoriyalarni yuklashda xato: ${throwable.message}"
                }
            }
        }
    }

    override fun addProduct(name: String, catId: Int, count: Double, desc: String) {
        if (name.isBlank()) {
            _message.value = "Mahsulot nomini kiriting"
            return
        }
        viewModelScope.launch {
            addProdUseCase(name, catId, count, desc).collect { result ->
                result.onSuccess { successMsg ->
                    _message.value = successMsg
                }.onFailure { throwable ->
                    _message.value = "Xatolik: ${throwable.message}"
                }
            }
        }
    }
}