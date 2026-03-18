package uz.gita.moneynote.data.networking.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import uz.gita.moneynote.data.networking.request.AuthRequest
import uz.gita.moneynote.data.networking.response.LoginResponse
import uz.gita.moneynote.data.networking.response.RegisterResponse

interface AuthApi {
    @POST("signup")
    suspend fun register(@Body request: AuthRequest): Response<RegisterResponse>

    @POST("login")
    suspend fun login(@Body request: AuthRequest): Response<LoginResponse>
}

