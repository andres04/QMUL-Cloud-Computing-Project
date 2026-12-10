package qmul.marketplace.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive
import qmul.marketplace.domain.model.OrderDetail
import qmul.marketplace.domain.model.OrderItem
import qmul.marketplace.domain.model.ShippingAddress

@Serializable
data class OrderItemDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("product") val product: Long? = null,
    @SerialName("product_title") val productTitle: String? = null,
    @SerialName("product_image") val productImage: String? = null,
    @SerialName("price_at_purchase") val priceAtPurchaseRaw: JsonElement? = null,
    @SerialName("quantity") val quantity: Int = 1,
    @SerialName("subtotal") val subtotalRaw: JsonElement? = null
) {
    val priceAtPurchase: Double
        get() = priceAtPurchaseRaw?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0

    fun toDomain(): OrderItem {
        return OrderItem(
            productId = product?.toString() ?: id?.toString() ?: "",
            title = productTitle ?: "Product Item",
            quantity = quantity,
            price = priceAtPurchase,
            imageUrl = productImage ?: ""
        )
    }
}

@Serializable
data class OrderResponseDto(
    @SerialName("id") val id: Long,
    @SerialName("user") val user: Long? = null,
    @SerialName("username") val username: String? = null,
    @SerialName("total_price") val totalPriceRaw: JsonElement? = null,
    @SerialName("status") val status: String? = "pending",
    @SerialName("shipping_address") val shippingAddress: String? = null,
    @SerialName("items") val items: List<OrderItemDto> = emptyList(),
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
) {
    val totalPrice: Double
        get() = totalPriceRaw?.jsonPrimitive?.content?.toDoubleOrNull()
            ?: items.sumOf { it.priceAtPurchase * it.quantity }

    fun toDomain(): OrderDetail {
        val domainItems = items.map { it.toDomain() }
        val totalVal = totalPrice
        val dateFormatted = createdAt?.take(10) ?: "Recent"

        val addrParts = shippingAddress?.split(",")?.map { it.trim() } ?: emptyList()
        val parsedAddress = ShippingAddress(
            addressLine1 = addrParts.getOrNull(0) ?: shippingAddress ?: "123 High St",
            addressLine2 = addrParts.getOrNull(1) ?: "",
            city = addrParts.getOrNull(2) ?: "London",
            postcode = addrParts.getOrNull(3) ?: "E1 4NS",
            country = addrParts.getOrNull(4) ?: "United Kingdom"
        )

        return OrderDetail(
            orderId = "UK-$id",
            date = dateFormatted,
            status = status?.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } ?: "Pending",
            items = domainItems,
            subtotal = totalVal,
            deliveryFee = 0.0,
            estimatedTax = (totalVal * 0.08).let { (it * 100).toInt() / 100.0 },
            total = totalVal,
            shippingAddress = parsedAddress,
            paymentMethod = "Credit Card (Online Payment)",
            buyerUsername = username ?: "Customer"
        )
    }
}

@Serializable
data class CheckoutRequestDto(
    @SerialName("shipping_address") val shippingAddress: String
)
