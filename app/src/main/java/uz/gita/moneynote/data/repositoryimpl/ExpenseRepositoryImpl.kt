package uz.gita.moneynote.data.repositoryimpl

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import uz.gita.moneynote.data.local.LocalStroge
import uz.gita.moneynote.data.model.FamilyInfo
import uz.gita.moneynote.data.model.PorductUIData
import uz.gita.moneynote.data.networking.ApiClient
import uz.gita.moneynote.data.networking.api.ExpenseApi
import uz.gita.moneynote.data.networking.request.ExpenseRequest
import uz.gita.moneynote.data.networking.response.CategoriesResponse
import uz.gita.moneynote.domain.repository.ExpenseRepository
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Date
import java.util.Locale

class ExpenseRepositoryImpl(private val expenseApi: ExpenseApi, private val fireStore: FirebaseFirestore) : ExpenseRepository {

    private val username get() = LocalStroge.username ?: ""
    private val token get() = "Bearer ${LocalStroge.token ?: ""}"

    private val userProductsCollection get() = fireStore.collection("users")
        .document(username)
        .collection("products")

    companion object {
        private lateinit var instance: ExpenseRepository
        fun getInstance(): ExpenseRepository {
            if (!(::instance.isInitialized)) {
                instance = ExpenseRepositoryImpl(ApiClient.expenseApi, FirebaseFirestore.getInstance())
            }
            return instance
        }
    }

    override suspend fun getCategories(): Result<List<CategoriesResponse>> {
        val start = System.currentTimeMillis()

        return try {
            val response = expenseApi.getCategories()

            val end = System.currentTimeMillis()
            val duration = end - start

            Log.d("TTT", "Backend response time: ${duration} ms")

            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Xatolik: ${response.code()}"))
            }
        } catch (e: Exception) {
            val end = System.currentTimeMillis()
            Log.d("TTT", "Failed after: ${end - start} ms")

            Result.failure(e)
        }
    }

    override fun getExpensesFlow(): Flow<Result<List<PorductUIData>>> = callbackFlow {
        if (username.isEmpty()) {
            trySend(Result.failure(Exception("Foydalanuvchi aniqlanmadi")))
            return@callbackFlow
        }

        val listener = userProductsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Result.failure(error))
                return@addSnapshotListener
            }

            val products = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(PorductUIData::class.java)?.copy(id = doc.id)
            } ?: emptyList()

            trySend(Result.success(products))
        }

        awaitClose { listener.remove() }
    }

//    override suspend fun getExpenses(): Result<List<PorductUIData>> {
//        return try {
//            if (username.isEmpty()) return Result.failure(Exception("Foydalanuvchi aniqlanmadi"))
//
//            val snapshot = userProductsCollection
//                .get()
//                .await()
//
//            val products = snapshot.toObjects(PorductUIData::class.java)
//            Result.success(products)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }

    override suspend fun addProduct(productName: String, categoryId: Int, count: Int, description: String): Result<String> {
        return try {
            if (username.isEmpty()) return Result.failure(Exception("Username topilmadi"))

            val productRef = userProductsCollection.document()
            val newProduct = PorductUIData(
                id = productRef.id,
                name = productName,
                count = count,
                categoryId = categoryId,
                additionalInfo = description,
                isBought = false,
                date = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
            )

            productRef.set(newProduct).await()
            Result.success("Mahsulot ro'yxatga qo'shildi")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProductStatus(productId: String, isBought: Boolean): Result<String> {
        return try {
            userProductsCollection.document(productId)
                .update("isBought", isBought)
                .await()
            Result.success("Holat yangilandi")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearBoughtProducts(): Result<String> {
        return try {
            val boughtProducts = userProductsCollection
                .whereEqualTo("isBought", true)
                .get()
                .await()

            if (boughtProducts.isEmpty) return Result.success("Tanlangan mahsulotlar yo'q")

            val batch = fireStore.batch()
            for (doc in boughtProducts.documents) {
                batch.delete(doc.reference)
            }
            batch.commit().await()
            Result.success("Xarid yakunlandi va ro'yxat tozalandi")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addExpense(product: PorductUIData, paidAmount: Double): Result<String> {
        return try {
            val request = ExpenseRequest(
                categoryId = product.categoryId,
                amount = paidAmount,
                description = product.name,
                date = product.date
            )

            val response = expenseApi.addExpense(token, request)

            if (response.isSuccessful) {
                userProductsCollection.document(product.id)
                    .update(mapOf(
                        "isBought" to true,
                        "amount" to paidAmount
                    ))
                    .await()
                Result.success("To'lov saqlandi")
            } else {
                Result.failure(Exception("Server xatosi: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteExpense(productId: String): Result<String> {
        return try {
            userProductsCollection.document(productId).delete().await()
            Result.success("O'chirildi")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteHistory(): Result<String> {
        return clearBoughtProducts()
    }
    override suspend fun getRemoteFamilyName(): Result<FamilyInfo> {
        return try {
            val fId = LocalStroge.familyId ?: return Result.failure(Exception("ID topilmadi"))

            val document = fireStore.collection("families")
                .document(fId)
                .get()
                .await()

            val name = document.getString("name") ?: "Noma'lum oila"

            Result.success(FamilyInfo(fId, name))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}