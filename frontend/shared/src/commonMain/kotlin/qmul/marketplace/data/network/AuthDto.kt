package qmul.marketplace.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    @SerialName("username") val username: String,
    @SerialName("password") val password: String
)

@Serializable
data class RegisterRequestDto(
    @SerialName("username") val username: String,
    @SerialName("email") val email: String,
    @SerialName("password") val password: String,
    @SerialName("role") val role: String = "customer"
)

@Serializable
data class LoginResponseDto(
    @SerialName("access") val access: String,
    @SerialName("refresh") val refresh: String? = null
)

@Serializable
data class RegisterResponseDto(
    @SerialName("id") val id: Long,
    @SerialName("username") val username: String,
    @SerialName("email") val email: String? = null,
    @SerialName("role") val role: String? = "customer"
)
