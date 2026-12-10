package qmul.marketplace.presentation.merchant

import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.domain.model.ProductSaleItem
import qmul.marketplace.domain.model.User

data class MerchantDashboardState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val isEditorDialogOpen: Boolean = false,
    val editingProduct: ProductDetail? = null,
    val isPurchasedItemsDialogOpen: Boolean = false,
    val selectedProductForSales: Product? = null,
    val selectedProductSalesHistory: List<ProductSaleItem> = emptyList(),
    val isSalesHistoryLoading: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null,
    val currentUser: User? = null
)
