package id.co.suskacoffee.kopikas.presentation.utils

import org.json.JSONException
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

fun Throwable.toUserMessage(fallback: String): String {
    val httpException = this as? HttpException
        ?: return message?.takeIf { it.isNotBlank() } ?: fallback
    val body = try {
        httpException.response()?.errorBody()?.string()
    } catch (_: IOException) {
        null
    }
    if (!body.isNullOrBlank()) {
        try {
            val error = JSONObject(body)
            val message = sequenceOf("message", "error_description", "error")
                .map { error.optString(it) }
                .firstOrNull { it.isNotBlank() }
                ?: httpException.message()
                ?: fallback
            return when {
                message.contains("Invalid login credentials", ignoreCase = true) ->
                    "Email atau kata sandi/PIN tidak cocok. Gunakan kredensial akun yang terdaftar di web."
                message.contains("Email not confirmed", ignoreCase = true) ->
                    "Email akun belum dikonfirmasi. Aktifkan konfirmasi akun di Supabase atau minta administrator memperbarui akun."
                message.contains("too many requests", ignoreCase = true) ->
                    "Terlalu banyak percobaan login. Tunggu beberapa saat lalu coba lagi."
                else -> message
            }
        } catch (_: JSONException) {
            return httpException.message() ?: fallback
        }
    }
    return httpException.message() ?: fallback
}
