package uz.gita.moneynote.data.repositoryimpl

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import uz.gita.moneynote.data.local.LocalStroge
import uz.gita.moneynote.data.networking.ApiClient
import uz.gita.moneynote.data.networking.api.AuthApi
import uz.gita.moneynote.data.networking.request.AuthRequest
import uz.gita.moneynote.domain.repository.AuthRepository

class AuthRepositoryImpl(private val authApi: AuthApi,private val fireStore: FirebaseFirestore): AuthRepository {
    companion object{
        private lateinit var instance: AuthRepository
        fun getInstance(): AuthRepository{
            if (!(::instance.isInitialized)){
                instance = AuthRepositoryImpl(ApiClient.authApi, FirebaseFirestore.getInstance())
            }
            return instance
        }
    }


    override suspend fun login(username: String, password: String): Result<String> {
        return try {
            val response = authApi.login(AuthRequest(username = username, password = password))
            if (!response.isSuccessful){
                return Result.failure(Exception(response.errorBody()?.string()))
            }

            val token = response.body()?.token ?: return Result.failure(Exception("Token is null"))

            val userDoc = fireStore
                .collection("users")
                .document(username)
                .get()
                .await()

            val familyId = userDoc.getString("familyId")

            LocalStroge.saveUserData(
                username = username,
                familyId = familyId,
                token = token
            )

            Result.success("Login success")
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun register(username: String, password: String, email: String, familyId: String?, familyName: String?): Result<String> = coroutineScope {
        try {
            val response = authApi.register(AuthRequest(username, password))

            if (!response.isSuccessful) {
                return@coroutineScope Result.failure(
                    Exception(response.errorBody()?.string())
                )
            }

            val userData = mapOf("username" to username)

            val finalFamilyId = when {

                !familyId.isNullOrBlank() -> {
                    val doc = fireStore.collection("families")
                        .document(familyId)
                        .get()
                        .await()

                    if (!doc.exists()) {
                        return@coroutineScope Result.failure(Exception("Family not found"))
                    }

                    familyId
                }

                !familyName.isNullOrBlank() -> {

                    var newFamilyId: String

                    do {
                        newFamilyId = (100000..999999).random().toString()
                        val checkDoc = fireStore.collection("families")
                            .document(newFamilyId)
                            .get()
                            .await()

                    } while (checkDoc.exists())

                    fireStore.collection("families")
                        .document(newFamilyId)
                        .set(mapOf("name" to familyName))
                        .await()

                    newFamilyId
                }

                else -> {
                    return@coroutineScope Result.failure(
                        Exception("FamilyId yoki FamilyName kerak")
                    )
                }
            }

            val addMember = async {
                fireStore.collection("families")
                    .document(finalFamilyId)
                    .collection("members")
                    .document(username)
                    .set(userData)
                    .await()
            }

            val saveUser = async {
                fireStore.collection("users")
                    .document(username)
                    .set(
                        mapOf(
                            "familyId" to finalFamilyId,
                            "email" to email
                        )
                    )
                    .await()
            }

            addMember.await()
            saveUser.await()

            LocalStroge.saveUserData(username, finalFamilyId, null)

            Result.success("Register Success")

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}