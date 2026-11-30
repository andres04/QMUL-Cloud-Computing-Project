package qmul.marketplace.domain.usecase

import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.domain.repository.ProductRepository

class GetProductDetailUseCase(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(id: String): Result<ProductDetail> {
        return productRepository.getProductById(id)
    }
}
