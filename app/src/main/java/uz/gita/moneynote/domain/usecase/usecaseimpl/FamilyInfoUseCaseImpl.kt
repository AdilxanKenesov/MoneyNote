package uz.gita.moneynote.domain.usecase.usecaseimpl

import uz.gita.moneynote.data.model.FamilyInfo
import uz.gita.moneynote.domain.repository.ExpenseRepository
import uz.gita.moneynote.domain.usecase.FamilyInfoUseCase

class FamilyInfoUseCaseImpl(private val repo: ExpenseRepository) : FamilyInfoUseCase {
    override suspend fun getFamilyName(): Result<FamilyInfo> = repo.getRemoteFamilyName()
}
