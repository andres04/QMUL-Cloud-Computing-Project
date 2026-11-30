package qmul.marketplace.domain.usecase

import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.domain.repository.MerchantRepository

class UpdateProductUseCase(
    private val merchantRepository: MerchantRepository
) {
    suspend operator fun invoke(product: ProductDetail): Result<Product> {
        return merchantRepository.updateProduct(product)
    }
}
