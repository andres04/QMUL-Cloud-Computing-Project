package qmul.marketplace.domain.repository

import qmul.marketplace.domain.model.CartSummary
import qmul.marketplace.domain.model.CreditCard
import qmul.marketplace.domain.model.OrderResult
import qmul.marketplace.domain.model.ShippingAddress

interface CheckoutRepository {
    suspend fun validateCreditCard(card: CreditCard): Result<Unit>
    suspend fun validateAddress(address: ShippingAddress): Result<Unit>
    suspend fun processPayment(
        card: CreditCard,
        address: ShippingAddress,
        summary: CartSummary
    ): Result<OrderResult>
}
