package uz.gita.moneynote.presenter.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uz.gita.moneynote.data.repositoryimpl.ExpenseRepositoryImpl
import uz.gita.moneynote.domain.usecase.usecaseimpl.FamilyInfoUseCaseImpl
import uz.gita.moneynote.domain.usecase.usecaseimpl.GetCategoryUseCaseImpl
import uz.gita.moneynote.domain.usecase.usecaseimpl.PayExpenseUseCaseImpl

@Suppress("UNCHECKED_CAST")
class HomeViewModelFactory: ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repo = ExpenseRepositoryImpl.getInstance()
        return HomeViewModelImpl(FamilyInfoUseCaseImpl(repo), GetCategoryUseCaseImpl(repo),  PayExpenseUseCaseImpl(repo),repo) as T
    }
}