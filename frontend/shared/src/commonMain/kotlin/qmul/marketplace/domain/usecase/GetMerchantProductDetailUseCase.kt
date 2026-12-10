package qmul.marketplace.domain.usecase

import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.domain.repository.MerchantRepository

class GetMerchantProductDetailUseCase(
    private val merchantRepository: MerchantRepository
) {
    suspend operator fun invoke(productId: String): Result<ProductDetail?> {
        return merchantRepository.getMerchantProductDetail(productId)
    }
}
