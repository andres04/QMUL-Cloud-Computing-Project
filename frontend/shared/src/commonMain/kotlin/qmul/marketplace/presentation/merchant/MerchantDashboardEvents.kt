package qmul.marketplace.presentation.merchant

import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.model.ProductDetail

sealed interface MerchantDashboardEvents {
    data object OnLoadProducts : MerchantDashboardEvents
    data object OnAddProductClicked : MerchantDashboardEvents
    data class OnEditProductClicked(val product: Product) : MerchantDashboardEvents
    data class OnShowPurchasedItemsClicked(val product: Product) : MerchantDashboardEvents
    data object OnDismissPurchasedItemsDialog : MerchantDashboardEvents
    data class OnDeleteProductClicked(val productId: String) : MerchantDashboardEvents
    data class OnSaveProductSubmitted(val productDetail: ProductDetail) : MerchantDashboardEvents
    data object OnDismissEditorDialog : MerchantDashboardEvents
    data object OnDismissError : MerchantDashboardEvents
    data object OnUserMessageConsumed : MerchantDashboardEvents
    data object OnLogout : MerchantDashboardEvents
}
