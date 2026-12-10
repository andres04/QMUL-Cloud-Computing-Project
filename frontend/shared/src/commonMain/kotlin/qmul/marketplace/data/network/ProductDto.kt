package qmul.marketplace.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import qmul.marketplace.domain.model.Product

@Serializable
data class ProductDto(
    @SerialName("id") val id: Long,
    @SerialName("title") val title: String? = null,
    @SerialName("price") val price: String? = null,
    @SerialName("size") val size: Int? = null,
    @SerialName("color") val color: String? = null,
    @SerialName("leather") val leather: String? = null,
    @SerialName("condition") val condition: String? = null,
    @SerialName("image") val image: String? = null,
    @SerialName("owner_username") val ownerUsername: String? = null,
    @SerialName("merchant_name") val merchantName: String? = null,
    @SerialName("stock") val stock: Int? = 10
) {
    fun toDomain(): Product = Product(
        id = id.toString(),
        title = title ?: "Product #$id",
        price = price?.toDoubleOrNull() ?: 0.0,
        rating = 3.0,
        imageUrl = image ?: "",
        category = leather ?: "Bags",
        merchantName = ownerUsername ?: merchantName ?: "Cartera Merchant",
        stock = stock ?: 10
    )
}

@Serializable
data class CreateProductRequestDto(
    @SerialName("title") val title: String,
    @SerialName("price") val price: String,
    @SerialName("size") val size: Int? = 30,
    @SerialName("color") val color: String? = null,
    @SerialName("leather") val leather: String? = null,
    @SerialName("condition") val condition: String? = "New",
    @SerialName("image") val image: String? = null,
    @SerialName("stock") val stock: Int? = null
)

@Serializable
data class DjangoPaginatedResponseDto<T>(
    @SerialName("count") val count: Int = 0,
    @SerialName("total_pages") val totalPages: Int? = null,
    @SerialName("page_size") val pageSize: Int? = null,
    @SerialName("current_page") val currentPage: Int? = null,
    @SerialName("next") val next: String? = null,
    @SerialName("previous") val previous: String? = null,
    @SerialName("results") val results: List<T> = emptyList()
)
