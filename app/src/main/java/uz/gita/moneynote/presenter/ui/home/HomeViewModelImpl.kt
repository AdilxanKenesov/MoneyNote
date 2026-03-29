package uz.gita.moneynote.presenter.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import uz.gita.moneynote.data.local.LocalStroge
import uz.gita.moneynote.data.model.FamilyInfo
import uz.gita.moneynote.data.model.PorductUIData
import uz.gita.moneynote.data.networking.response.CategoriesResponse
import uz.gita.moneynote.domain.repository.ExpenseRepository
import uz.gita.moneynote.domain.usecase.*

class HomeViewModelImpl(
    private val familyInfoUseCase: FamilyInfoUseCase,
    private val getCategoryUseCase: GetCategoryUseCase,
    private val payExpenseUseCase: PayExpenseUseCase,
    private val repo: ExpenseRepository
) : HomeViewModel, ViewModel() {

    private val _products = MutableStateFlow<List<PorductUIData>>(emptyList())
    override val products: StateFlow<List<PorductUIData>> = _products.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoriesResponse>>(emptyList())
    override val categories: StateFlow<List<CategoriesResponse>> = _categories.asStateFlow()

    private val _familyInfo = MutableStateFlow<FamilyInfo?>(null)
    override val familyInfo: StateFlow<FamilyInfo?> = _familyInfo.asStateFlow()


    private val _error = MutableSharedFlow<String>()
    override val error: SharedFlow<String> = _error.asSharedFlow()

    override val isAnySelected: StateFlow<Boolean> = _products.map { list ->
        list.any { it.isBought }
    }.stateIn(viewModelScope, SharingStarted.Lazily, false)

    override val totalSum: StateFlow<Double> = _products.map { list ->
        list.filter { it.isBought }.sumOf {
            it.count * it.amount
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    init {
        loadInitialData()
    }

    override fun loadInitialData() {
        viewModelScope.launch {
            familyInfoUseCase.getFamilyName()
                .onSuccess { _familyInfo.emit(it) }
                .onFailure { _error.emit(it.message ?: "Xato") }
        }

        viewModelScope.launch {
            getCategoryUseCase().collect { result ->
                result.onSuccess { _categories.emit(it) }
            }
        }

        viewModelScope.launch {
            repo.getExpensesFlow().collect { result ->
                result.onSuccess { _products.emit(it) }
                result.onFailure { _error.emit(it.message ?: "Xatolik") }
            }
        }
    }

    private fun fetchExpenses() {
        viewModelScope.launch {
            repo.getExpensesFlow().collect { result ->
                result.onSuccess { _products.emit(it) }
                result.onFailure { _error.emit(it.message ?: "Xatolik") }
            }
        }
    }

    override fun logout() {
        LocalStroge.clearUserData()
    }
    override fun payProduct(productId: String) {
        viewModelScope.launch {
            val product = _products.value.find { it.id == productId } ?: return@launch
            val newStatus = !product.isBought

            repo.updateProductStatus(productId, newStatus).onFailure {
                _error.emit("Holatni yangilashda xatolik")
            }
        }
    }

    override fun clearBoughtProducts() {
        viewModelScope.launch {
            repo.clearBoughtProducts().onSuccess {
                fetchExpenses()
            }.onFailure {
                _error.emit("O'chirishda xatolik yuz berdi")
            }
        }
    }

    override fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repo.deleteExpense(productId).onSuccess { fetchExpenses() }
        }
    }
}