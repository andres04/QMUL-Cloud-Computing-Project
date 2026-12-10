package qmul.marketplace.data.repositories

import qmul.marketplace.data.network.CreateProductRequestDto
import qmul.marketplace.data.network.ProductApi
import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.model.ProductColor
import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.domain.repository.MerchantRepository

class MerchantRepoImpl(
    private val productApi: ProductApi,
    private val authRepository: AuthRepository
) : MerchantRepository {

    override suspend fun getMerchantProducts(merchantName: String): Result<List<Product>> {
        return runCatching {
            try {
                val response = productApi.fetchProducts(pageSize = 100)
                response.results.map { it.toDomain() }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    override suspend fun getMerchantProductDetail(productId: String): Result<ProductDetail?> {
        return runCatching {
            val dto = productApi.fetchProductById(productId)
            val product = dto.toDomain()
            val originalPrice = (product.price * 1.2).let { (it * 100).toInt() / 100.0 }

            ProductDetail(
                id = product.id,
                title = product.title,
                brand = dto.ownerUsername ?: "Hermès",
                price = product.price,
                originalPrice = originalPrice,
                discountPercentage = 15,
                rating = 3.0,
                reviewCount = 120,
                description = "Condition: ${dto.condition ?: "Pre-owned"}, Leather: ${dto.leather ?: "Leather"}.",
                colorName = dto.color ?: "Gold",
                sizeInfo = dto.size?.let { "$it cm" } ?: "35 cm",
                colors = listOf(
                    ProductColor(dto.color ?: "Gold", "#D4AF37")
                ),
                images = listOf(product.imageUrl),
                category = product.category,
                merchantName = dto.ownerUsername ?: "Bob's Store",
                stock = product.stock
            )
        }
    }

    override suspend fun createProduct(product: ProductDetail): Result<Product> {
        return runCatching {
            val token = authRepository.getCurrentUser()?.token
            val req = CreateProductRequestDto(
                title = product.title,
                price = product.price.toString(),
                size = product.sizeInfo?.replace(Regex("[^0-9]"), "")?.toIntOrNull() ?: 30,
                color = product.colorName ?: "Gold",
                leather = product.category,
                condition = "New",
                image = product.images.firstOrNull() ?: "",
                stock = product.stock
            )

            val dto = productApi.createProduct(req, token)
            dto.toDomain()
        }
    }

    override suspend fun updateProduct(product: ProductDetail): Result<Product> {
        return runCatching {
            val token = authRepository.getCurrentUser()?.token
            val req = CreateProductRequestDto(
                title = product.title,
                price = product.price.toString(),
                size = product.sizeInfo?.replace(Regex("[^0-9]"), "")?.toIntOrNull() ?: 30,
                color = product.colorName ?: "Gold",
                leather = product.category,
                condition = "New",
                image = product.images.firstOrNull() ?: "",
                stock = product.stock
            )

            val dto = productApi.updateProduct(product.id, req, token)
            dto.toDomain()
        }
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> {
        return runCatching {
            val token = authRepository.getCurrentUser()?.token
            productApi.deleteProduct(productId, token)
            Unit
        }
    }
}
