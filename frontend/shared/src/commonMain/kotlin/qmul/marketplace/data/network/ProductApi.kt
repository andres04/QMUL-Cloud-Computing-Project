package qmul.marketplace.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class ProductApi(
    private val client: HttpClient,
    private val baseUrl: String = "https://34-95-105-139.sslip.io"
) {
    suspend fun fetchProducts(
        query: String? = null,
        category: String? = null,
        categories: Set<String> = emptySet(),
        colors: Set<String> = emptySet(),
        minPrice: Double? = null,
        maxPrice: Double? = null,
        rating: Double? = null,
        location: String? = null,
        sortBy: String? = null,
        page: Int = 1,
        pageSize: Int = 8
    ): DjangoPaginatedResponseDto<ProductDto> {
        val orderingParam = when (sortBy) {
            "Price: Low to High" -> "price"
            "Price: High to Low" -> "-price"
            "Newest arrivals" -> "-created_at"
            else -> null
        }

        val primaryCategory = category?.takeIf { it !in listOf("All", "Custom") }
            ?: categories.firstOrNull { it !in listOf("All", "Custom") }

        val primaryColor = colors.firstOrNull()

        return client.get("$baseUrl/inventory/") {
            if (!query.isNullOrBlank()) parameter("search", query)
            if (!primaryCategory.isNullOrBlank()) parameter("leather", primaryCategory)
            if (!primaryColor.isNullOrBlank()) parameter("color", primaryColor)
            if (orderingParam != null) parameter("ordering", orderingParam)
            parameter("page", page)
        }.body()
    }

    suspend fun fetchProductById(id: String): ProductDto {
        return client.get("$baseUrl/inventory/$id/").body()
    }

    suspend fun createProduct(request: CreateProductRequestDto, token: String? = null): ProductDto {
        return client.post("$baseUrl/inventory/") {
            contentType(ContentType.Application.Json)
            if (!token.isNullOrBlank()) {
                header("Authorization", "Bearer $token")
            }
            setBody(request)
        }.body()
    }

    suspend fun updateProduct(id: String, request: CreateProductRequestDto, token: String? = null): ProductDto {
        return client.put("$baseUrl/inventory/$id/") {
            contentType(ContentType.Application.Json)
            if (!token.isNullOrBlank()) {
                header("Authorization", "Bearer $token")
            }
            setBody(request)
        }.body()
    }

    suspend fun deleteProduct(id: String, token: String? = null) {
        client.delete("$baseUrl/inventory/$id/") {
            if (!token.isNullOrBlank()) {
                header("Authorization", "Bearer $token")
            }
        }
    }
}
