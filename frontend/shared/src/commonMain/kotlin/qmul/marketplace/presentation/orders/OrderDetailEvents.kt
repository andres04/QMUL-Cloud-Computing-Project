package qmul.marketplace.presentation.orders

sealed interface OrderDetailEvents {
    data class LoadOrder(val orderId: String) : OrderDetailEvents
    data object OnDismissError : OrderDetailEvents
}
