package uz.gita.moneynote.data.repositoryimpl

import com.google.firebase.firestore.FirebaseFirestore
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

    override suspend fun register(username: String, password: String, email: String, familyId: String?, familyName: String?): Result<String> {
        return try {
            val response = authApi.register(AuthRequest(username = username, password = password))
            if (!response.isSuccessful){
                return Result.failure(Exception(response.errorBody()?.string()))
            }
            val userData = mapOf("username" to username)
            if (familyId != null){
                val familyDoc = fireStore
                    .collection("families")
                    .document(familyId)
                    .get()
                    .await()
                if (!familyDoc.exists()){
                    return Result.failure(Exception("Family not found"))
                }
                fireStore.collection("families")
                    .document(familyId)
                    .collection("members")
                    .document(username)
                    .set(userData)
                    .await()
                LocalStroge.saveUserData(
                    username = username,
                    familyId = familyDoc.id,
                    token = null
                )
            }

            if (familyName!= null){
                val family = mapOf("name" to familyName)

                val doc = fireStore
                    .collection("families")
                    .add(family)
                    .await()
                fireStore.collection("families")
                    .document(doc.id)
                    .collection("members")
                    .document(username)
                    .set(userData)
                    .await()

                LocalStroge.saveUserData(
                    username = username,
                    familyId = doc.id,
                    token = null
                )
            }
            fireStore.collection("users")
                .document(username)
                .set(mapOf("familyId" to familyId, "email" to email))

            Result.success("Register Success")
        }catch (e: Exception){
            Result.failure(e)
        }

    }

}