package qmul.marketplace.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header

class OrderApi(
    private val client: HttpClient,
    private val baseUrl: String = "https://34-95-105-139.sslip.io"
) {
    suspend fun getOrders(token: String): DjangoPaginatedResponseDto<OrderResponseDto> {
        return client.get("$baseUrl/inventory/orders/") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun getOrderById(id: String, token: String): OrderResponseDto {
        val rawId = id.replace("UK-", "")
        return client.get("$baseUrl/inventory/orders/$rawId/") {
            header("Authorization", "Bearer $token")
        }.body()
    }
}
