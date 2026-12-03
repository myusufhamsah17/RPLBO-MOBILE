package id.co.suskacoffee.kopikas.data.remote.api

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ProfileStorageApi {
    @POST("object/profile-photos/{objectPath}")
    suspend fun uploadProfilePhoto(
        @Path(value = "objectPath", encoded = true) objectPath: String,
        @Header("Content-Type") contentType: String,
        @Body image: RequestBody
    ): Response<Unit>

    @DELETE("object/profile-photos/{objectPath}")
    suspend fun deleteProfilePhoto(
        @Path(value = "objectPath", encoded = true) objectPath: String
    ): Response<Unit>
}
