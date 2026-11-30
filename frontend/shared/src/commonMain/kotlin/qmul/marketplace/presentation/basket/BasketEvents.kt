package qmul.marketplace.presentation.basket

sealed interface BasketEvents {
    data class OnQuantityChanged(val productId: String, val newQuantity: Int) : BasketEvents
    data class OnRemoveItem(val productId: String) : BasketEvents
    data object OnClearCart : BasketEvents
    data object OnCheckoutClicked : BasketEvents
    data object OnContinueShopping : BasketEvents
    data object OnToggleSummaryExpand : BasketEvents
    data object OnDismissError : BasketEvents
    data object OnLogout : BasketEvents
    data object OnSyncSession : BasketEvents
}
