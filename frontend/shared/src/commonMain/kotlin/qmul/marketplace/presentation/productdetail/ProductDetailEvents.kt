package qmul.marketplace.presentation.productdetail

sealed interface ProductDetailEvents {
    data class LoadProduct(val productId: String) : ProductDetailEvents
    data class OnQuantityChanged(val delta: Int) : ProductDetailEvents
    data class OnColorSelected(val colorName: String) : ProductDetailEvents
    data class OnImageSelected(val index: Int) : ProductDetailEvents
    data object OnAddToCart : ProductDetailEvents
    data object OnBuyNow : ProductDetailEvents
    data object OnDismissError : ProductDetailEvents
    data object OnUserMessageConsumed : ProductDetailEvents
    data object OnLogout : ProductDetailEvents
    data object OnSyncSession : ProductDetailEvents
}
