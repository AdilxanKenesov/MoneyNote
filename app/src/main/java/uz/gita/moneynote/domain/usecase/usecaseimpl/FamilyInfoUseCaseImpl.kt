package uz.gita.moneynote.domain.usecase.usecaseimpl

import uz.gita.moneynote.domain.repository.ExpenseRepository
import uz.gita.moneynote.domain.usecase.FamilyInfoUseCase

class FamilyInfoUseCaseImpl(private val repo: ExpenseRepository) : FamilyInfoUseCase {
    override fun getFamilyId(): String? = repo.getLocalFamilyId()

    override suspend fun getFamilyName(): Result<String> = repo.getRemoteFamilyName()
}
