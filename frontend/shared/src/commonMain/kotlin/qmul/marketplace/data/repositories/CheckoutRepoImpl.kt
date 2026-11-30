package qmul.marketplace.data.repositories

import kotlinx.coroutines.delay
import qmul.marketplace.domain.model.CartSummary
import qmul.marketplace.domain.model.CreditCard
import qmul.marketplace.domain.model.OrderResult
import qmul.marketplace.domain.model.ShippingAddress
import qmul.marketplace.domain.repository.CheckoutRepository

/**
 * Implementation of CheckoutRepository simulating REST API endpoints for online payment validation and transaction processing.
 */
class CheckoutRepoImpl : CheckoutRepository {

    override suspend fun validateCreditCard(card: CreditCard): Result<Unit> {
        return runCatching {
            val cleanCardNumber = card.cardNumber.replace(" ", "").replace("-", "")
            if (cleanCardNumber.isEmpty()) {
                throw IllegalArgumentException("Please enter a valid credit card number")
            }
            if (cleanCardNumber.length != 16 || !cleanCardNumber.all { it.isDigit() }) {
                throw IllegalArgumentException("Credit card number must be exactly 16 digits")
            }
            if (card.cardHolder.isBlank()) {
                throw IllegalArgumentException("Cardholder name is required")
            }
            if (!card.expiryDate.matches(Regex("""^(0[1-9]|1[0-2])/[0-9]{2}$"""))) {
                throw IllegalArgumentException("Expiry date must be in MM/YY format (e.g. 12/28)")
            }
            if (card.cvv.length !in 3..4 || !card.cvv.all { it.isDigit() }) {
                throw IllegalArgumentException("CVV must be 3 or 4 digits")
            }
        }
    }

    override suspend fun validateAddress(address: ShippingAddress): Result<Unit> {
        return runCatching {
            if (address.addressLine1.isBlank()) {
                throw IllegalArgumentException("Address Line 1 is required")
            }
            if (address.city.isBlank()) {
                throw IllegalArgumentException("City is required")
            }
            val cleanPostcode = address.postcode.trim()
            if (cleanPostcode.isBlank()) {
                throw IllegalArgumentException("Postcode is required")
            }
            if (cleanPostcode.length < 5 || cleanPostcode.length > 8) {
                throw IllegalArgumentException("Please enter a valid UK postcode (e.g. E1 4NS)")
            }
        }
    }

    override suspend fun processPayment(
        card: CreditCard,
        address: ShippingAddress,
        summary: CartSummary
    ): Result<OrderResult> {
        return runCatching {
            // Validate credit card details
            validateCreditCard(card).getOrThrow()

            // Validate UK shipping address
            validateAddress(address).getOrThrow()

            if (summary.total <= 0) {
                throw IllegalArgumentException("Your shopping basket is empty")
            }

            // Simulate online REST payment processing delay
            delay(800)

            // Simulated failure scenario if card number ends in 9999
            val cleanCardNumber = card.cardNumber.replace(" ", "")
            if (cleanCardNumber.endsWith("9999")) {
                throw IllegalStateException("Payment declined: Insufficient funds or card restriction")
            }

            val orderId = "UK-" + (100000..999999).random()
            val formattedDate = "Today, " + getCurrentTimeFormatted()

            OrderResult(
                orderId = orderId,
                totalAmount = summary.total,
                date = formattedDate,
                itemCount = summary.totalItems
            )
        }
    }

    private fun getCurrentTimeFormatted(): String {
        return "London GMT"
    }
}
