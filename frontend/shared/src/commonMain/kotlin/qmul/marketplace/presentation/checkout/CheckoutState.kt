package qmul.marketplace.presentation.checkout

import qmul.marketplace.domain.model.CartItem
import qmul.marketplace.domain.model.CartSummary
import qmul.marketplace.domain.model.CreditCard
import qmul.marketplace.domain.model.OrderResult
import qmul.marketplace.domain.model.ShippingAddress
import qmul.marketplace.domain.model.User

data class CheckoutState(
    val card: CreditCard = CreditCard(),
    val address: ShippingAddress = ShippingAddress(),
    val summary: CartSummary = CartSummary(),
    val cartItems: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null,
    val isPaymentSuccess: Boolean = false,
    val lastOrderResult: OrderResult? = null,
    val currentUser: User? = null
)
