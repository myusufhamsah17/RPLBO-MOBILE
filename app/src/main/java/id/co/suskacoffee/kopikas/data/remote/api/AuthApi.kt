package id.co.suskacoffee.kopikas.data.remote.api

import id.co.suskacoffee.kopikas.data.remote.dto.AuthSessionDto
import id.co.suskacoffee.kopikas.data.remote.dto.LoginRequest
import id.co.suskacoffee.kopikas.data.remote.dto.RefreshTokenRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("token?grant_type=password")
    suspend fun login(@Body request: LoginRequest): AuthSessionDto

    @POST("token?grant_type=refresh_token")
    suspend fun refresh(@Body request: RefreshTokenRequest): AuthSessionDto
}
