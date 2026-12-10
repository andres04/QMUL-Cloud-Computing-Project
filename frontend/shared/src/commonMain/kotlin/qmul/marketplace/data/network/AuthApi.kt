package qmul.marketplace.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TokenRefreshRequestDto(
    @SerialName("refresh") val refresh: String
)

class AuthApi(
    private val client: HttpClient,
    private val baseUrl: String = "https://34-95-105-139.sslip.io"
) {
    suspend fun login(request: LoginRequestDto): LoginResponseDto {
        return client.post("$baseUrl/accounts/login/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun register(request: RegisterRequestDto): RegisterResponseDto {
        return client.post("$baseUrl/accounts/register/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun refreshToken(refresh: String): LoginResponseDto {
        return client.post("$baseUrl/accounts/token/refresh/") {
            contentType(ContentType.Application.Json)
            setBody(TokenRefreshRequestDto(refresh = refresh))
        }.body()
    }
}
