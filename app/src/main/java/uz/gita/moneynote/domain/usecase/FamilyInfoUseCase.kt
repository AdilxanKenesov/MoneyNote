package uz.gita.moneynote.domain.usecase

interface FamilyInfoUseCase {
    fun getFamilyId(): String?
    suspend fun getFamilyName(): Result<String>
}