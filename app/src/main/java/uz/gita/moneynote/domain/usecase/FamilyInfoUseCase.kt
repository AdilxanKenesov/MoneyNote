package uz.gita.moneynote.domain.usecase

import uz.gita.moneynote.data.model.FamilyInfo

interface FamilyInfoUseCase {
    suspend fun getFamilyName(): Result<FamilyInfo>
}