package id.co.suskacoffee.kopikas.data.remote.dto

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String?,
    val errors: Map<String, List<String>>? = null
)
