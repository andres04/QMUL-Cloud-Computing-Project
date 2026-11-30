package qmul.marketplace.domain.repository

import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.model.ProductDetail

interface MerchantRepository {
    suspend fun getMerchantProducts(merchantName: String): Result<List<Product>>
    suspend fun getMerchantProductDetail(productId: String): Result<ProductDetail?>
    suspend fun createProduct(product: ProductDetail): Result<Product>
    suspend fun updateProduct(product: ProductDetail): Result<Product>
    suspend fun deleteProduct(productId: String): Result<Unit>
}
