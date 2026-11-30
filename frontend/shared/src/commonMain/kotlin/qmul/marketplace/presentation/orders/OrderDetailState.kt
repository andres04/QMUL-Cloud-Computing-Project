package qmul.marketplace.presentation.orders

import qmul.marketplace.domain.model.OrderDetail

data class OrderDetailState(
    val orderDetail: OrderDetail? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
