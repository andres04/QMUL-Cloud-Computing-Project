package qmul.marketplace.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AuthApi(
    private val client: HttpClient,
    private val baseUrl: String = "http://127.0.0.1:8000"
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
}
