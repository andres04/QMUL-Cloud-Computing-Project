package qmul.marketplace.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive
import qmul.marketplace.domain.model.CartItem
import qmul.marketplace.domain.model.Product

@Serializable
data class CartItemDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("product") val product: Long,
    @SerialName("product_title") val productTitle: String? = null,
    @SerialName("product_price") val productPriceRaw: JsonElement? = null,
    @SerialName("product_image") val productImage: String? = null,
    @SerialName("quantity") val quantity: Int = 1,
    @SerialName("subtotal") val subtotalRaw: JsonElement? = null
) {
    val productPrice: Double
        get() = productPriceRaw?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0

    fun toDomain(): CartItem {
        return CartItem(
            product = Product(
                id = product.toString(),
                title = productTitle ?: "Product #$product",
                price = productPrice,
                rating = 3.0,
                imageUrl = productImage ?: "",
                category = "Bags",
                merchantName = "QMUL Merchant",
                stock = 10
            ),
            quantity = quantity
        )
    }
}

@Serializable
data class CartDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("total_items") val totalItems: Int = 0,
    @SerialName("total_price") val totalPriceRaw: JsonElement? = null,
    @SerialName("items") val items: List<CartItemDto> = emptyList()
) {
    val totalPrice: Double
        get() = totalPriceRaw?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0
}

@Serializable
data class AddCartItemRequestDto(
    @SerialName("product_id") val productId: Long,
    @SerialName("quantity") val quantity: Int = 1
)

@Serializable
data class UpdateCartItemRequestDto(
    @SerialName("product_id") val productId: Long,
    @SerialName("quantity") val quantity: Int = 1
)
