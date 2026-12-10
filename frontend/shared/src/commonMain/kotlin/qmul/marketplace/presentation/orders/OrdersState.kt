package qmul.marketplace.presentation.orders

import qmul.marketplace.domain.model.OrderDetail
import qmul.marketplace.domain.model.User

data class OrdersState(
    val orders: List<OrderDetail> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentUser: User? = null
)
