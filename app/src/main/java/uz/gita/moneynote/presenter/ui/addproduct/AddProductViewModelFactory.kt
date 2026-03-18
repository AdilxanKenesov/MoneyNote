package uz.gita.moneynote.presenter.ui.addproduct

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uz.gita.moneynote.data.repositoryimpl.ExpenseRepositoryImpl
import uz.gita.moneynote.domain.usecase.usecaseimpl.AddProductUseCaseImpl
import uz.gita.moneynote.domain.usecase.usecaseimpl.GetCategoryUseCaseImpl

@Suppress("UNCHECKED_CAST")
class AddProductViewModelFactory: ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AddProductViewModelImpl(AddProductUseCaseImpl(ExpenseRepositoryImpl.getInstance()),
            GetCategoryUseCaseImpl(ExpenseRepositoryImpl.getInstance())) as T
    }
}