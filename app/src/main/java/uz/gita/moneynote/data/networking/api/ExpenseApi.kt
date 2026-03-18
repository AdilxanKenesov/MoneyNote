package uz.gita.moneynote.data.networking.api

import retrofit2.Response
import retrofit2.http.*
import uz.gita.moneynote.data.networking.request.ExpenseRequest
import uz.gita.moneynote.data.networking.response.CategoriesResponse
import uz.gita.moneynote.data.networking.response.ExpenseResponse
import uz.gita.moneynote.data.networking.response.MessageResponse

interface ExpenseApi {

    @GET("categories")
    suspend fun getCategories(): Response<List<CategoriesResponse>>

    @GET("expenses")
    suspend fun getExpenses(@Header("Authorization") token: String): Response<List<ExpenseResponse>>

    @POST("expenses")
    suspend fun addExpense(@Header("Authorization") token: String, @Body request: ExpenseRequest): Response<MessageResponse>

    @PUT("expenses/{id}")
    suspend fun updateExpense(@Header("Authorization") token: String, @Path("id") id: Int, @Body request: ExpenseRequest): Response<MessageResponse>

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Header("Authorization") token: String, @Path("id") id: Int): Response<MessageResponse>
}