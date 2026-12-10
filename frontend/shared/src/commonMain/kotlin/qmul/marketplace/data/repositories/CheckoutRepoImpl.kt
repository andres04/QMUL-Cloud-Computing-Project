package qmul.marketplace.data.repositories

import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.first
import qmul.marketplace.data.network.CartApi
import qmul.marketplace.domain.model.CartSummary
import qmul.marketplace.domain.model.CreditCard
import qmul.marketplace.domain.model.OrderResult
import qmul.marketplace.domain.model.ShippingAddress
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.domain.repository.CartRepository
import qmul.marketplace.domain.repository.CheckoutRepository

/**
 * Implementation of CheckoutRepository executing real REST API checkout calls when authenticated or local fallback.
 */
class CheckoutRepoImpl(
    private val authRepository: AuthRepository,
    private val cartRepository: CartRepository,
    private val cartApi: CartApi
) : CheckoutRepository {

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

            val cleanCardNumber = card.cardNumber.replace(" ", "")
            if (cleanCardNumber.endsWith("9999")) {
                throw IllegalStateException("Payment declined: Insufficient funds or card restriction")
            }

            val fullAddress = listOfNotNull(
                address.addressLine1.takeIf { it.isNotBlank() },
                address.addressLine2.takeIf { it.isNotBlank() },
                address.city.takeIf { it.isNotBlank() },
                address.postcode.takeIf { it.isNotBlank() },
                address.country.takeIf { it.isNotBlank() }
            ).joinToString(", ")

            val token = authRepository.getCurrentUser()?.token
            if (!token.isNullOrBlank()) {
                try {
                    // Ensure all cart items are synced to Django online cart before checkout
                    val currentItems = cartRepository.getCartItems().first()
                    for (item in currentItems) {
                        val pId = item.product.id.toLongOrNull()
                        if (pId != null) {
                            try {
                                cartApi.addToCart(pId, item.quantity, token)
                            } catch (e: Throwable) {
                                // Ignore duplicate item sync errors
                            }
                        }
                    }

                    val orderResponse = cartApi.checkoutCart(fullAddress, token)
                    val totalPaid = if (orderResponse.totalPrice > 0) orderResponse.totalPrice else summary.subtotal
                    val itemCount = if (orderResponse.items.isNotEmpty()) orderResponse.items.sumOf { it.quantity } else summary.totalItems
                    val dateString = orderResponse.createdAt?.take(10) ?: "Today"

                    return@runCatching OrderResult(
                        orderId = "UK-${orderResponse.id}",
                        totalAmount = totalPaid,
                        date = dateString,
                        itemCount = itemCount
                    )
                } catch (e: ClientRequestException) {
                    if (e.response.status.value == 401) {
                        val refreshed = authRepository.refreshTokenSilently()
                        if (refreshed) {
                            val newToken = authRepository.getCurrentUser()?.token ?: token
                            val orderResponse = cartApi.checkoutCart(fullAddress, newToken)
                            val totalPaid = if (orderResponse.totalPrice > 0) orderResponse.totalPrice else summary.subtotal
                            val itemCount = if (orderResponse.items.isNotEmpty()) orderResponse.items.sumOf { it.quantity } else summary.totalItems
                            val dateString = orderResponse.createdAt?.take(10) ?: "Today"

                            return@runCatching OrderResult(
                                orderId = "UK-${orderResponse.id}",
                                totalAmount = totalPaid,
                                date = dateString,
                                itemCount = itemCount
                            )
                        } else {
                            authRepository.logout()
                            throw IllegalArgumentException("Session expired. Please log in again to complete checkout.")
                        }
                    } else {
                        throw IllegalArgumentException("Checkout failed (${e.response.status.value}). Please verify your cart.")
                    }
                }
            }

            // Local guest fallback
            val orderId = "UK-" + (100000..999999).random()

            OrderResult(
                orderId = orderId,
                totalAmount = summary.subtotal,
                date = "Today",
                itemCount = summary.totalItems
            )
        }
    }
}
