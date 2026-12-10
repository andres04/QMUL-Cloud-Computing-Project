package qmul.marketplace.presentation.basket

import qmul.marketplace.domain.model.CartItem
import qmul.marketplace.domain.model.CartSummary
import qmul.marketplace.domain.model.User

data class BasketState(
    val cartItems: List<CartItem> = emptyList(),
    val summary: CartSummary = CartSummary(),
    val isSummaryExpanded: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null,
    val currentUser: User? = null
)
