package uz.gita.moneynote.domain.repository

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<String>
    suspend fun register(username: String, password: String, email: String, familyId: String?, familyName: String?): Result<String>

}