package qmul.marketplace.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class CartApi(
    private val client: HttpClient,
    private val baseUrl: String = "https://34-95-105-139.sslip.io"
) {
    suspend fun getCart(token: String): CartDto {
        return client.get("$baseUrl/inventory/cart/") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun addToCart(productId: Long, quantity: Int, token: String): CartDto {
        return client.post("$baseUrl/inventory/cart/add/") {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer $token")
            setBody(AddCartItemRequestDto(productId = productId, quantity = quantity))
        }.body()
    }

    suspend fun updateCartItem(productId: Long, quantity: Int, token: String): CartDto {
        return client.patch("$baseUrl/inventory/cart/update-item/") {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer $token")
            setBody(UpdateCartItemRequestDto(productId = productId, quantity = quantity))
        }.body()
    }

    suspend fun removeCartItem(productId: String, token: String): CartDto {
        return client.delete("$baseUrl/inventory/cart/remove/$productId/") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun clearCart(token: String): CartDto {
        return client.delete("$baseUrl/inventory/cart/clear/") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun checkoutCart(shippingAddress: String, token: String): OrderResponseDto {
        return client.post("$baseUrl/inventory/cart/checkout/") {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer $token")
            setBody(CheckoutRequestDto(shippingAddress = shippingAddress))
        }.body()
    }
}
