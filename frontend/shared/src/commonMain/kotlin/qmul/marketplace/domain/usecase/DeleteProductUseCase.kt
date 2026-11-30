package qmul.marketplace.domain.usecase

import qmul.marketplace.domain.repository.MerchantRepository

class DeleteProductUseCase(
    private val merchantRepository: MerchantRepository
) {
    suspend operator fun invoke(productId: String): Result<Unit> {
        return merchantRepository.deleteProduct(productId)
    }
}
