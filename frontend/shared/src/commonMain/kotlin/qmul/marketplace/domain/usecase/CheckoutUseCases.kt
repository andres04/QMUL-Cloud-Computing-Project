package qmul.marketplace.domain.usecase

import qmul.marketplace.domain.model.CartSummary
import qmul.marketplace.domain.model.CreditCard
import qmul.marketplace.domain.model.OrderResult
import qmul.marketplace.domain.model.ShippingAddress
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.domain.repository.CheckoutRepository

class ValidateCreditCardUseCase(
    private val checkoutRepository: CheckoutRepository
) {
    suspend operator fun invoke(card: CreditCard): Result<Unit> {
        return checkoutRepository.validateCreditCard(card)
    }
}

class ValidateAddressUseCase(
    private val checkoutRepository: CheckoutRepository
) {
    suspend operator fun invoke(address: ShippingAddress): Result<Unit> {
        return checkoutRepository.validateAddress(address)
    }
}

class ProcessPaymentUseCase(
    private val checkoutRepository: CheckoutRepository
) {
    suspend operator fun invoke(
        card: CreditCard,
        address: ShippingAddress,
        summary: CartSummary
    ): Result<OrderResult> {
        return checkoutRepository.processPayment(card, address, summary)
    }
}

class CheckAuthStatusUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Boolean {
        return authRepository.isLoggedIn()
    }
}
