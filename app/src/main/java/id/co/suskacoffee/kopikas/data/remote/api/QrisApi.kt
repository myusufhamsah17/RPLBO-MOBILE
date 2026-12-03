package id.co.suskacoffee.kopikas.data.remote.api

import id.co.suskacoffee.kopikas.data.remote.dto.CreateQrisRequest
import id.co.suskacoffee.kopikas.data.remote.dto.QrisStatusRequest
import id.co.suskacoffee.kopikas.data.remote.dto.QrisStatusResponse
import id.co.suskacoffee.kopikas.data.remote.dto.QrisTransactionResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface QrisApi {
    @POST("pos-create-qris")
    suspend fun createQris(@Body request: CreateQrisRequest): QrisTransactionResponse

    @POST("pos-qris-status")
    suspend fun getStatus(@Body request: QrisStatusRequest): QrisStatusResponse
}
