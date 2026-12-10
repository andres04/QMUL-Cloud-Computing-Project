package qmul.marketplace.domain.usecase

import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.repository.MerchantRepository

class GetMerchantProductsUseCase(
    private val merchantRepository: MerchantRepository
) {
    suspend operator fun invoke(merchantName: String): Result<List<Product>> {
        return merchantRepository.getMerchantProducts(merchantName)
    }
}
