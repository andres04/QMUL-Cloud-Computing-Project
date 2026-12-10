package qmul.marketplace.presentation.productdetail

import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.domain.model.User

data class ProductDetailState(
    val productDetail: ProductDetail? = null,
    val selectedColor: String = "",
    val selectedQuantity: Int = 1,
    val selectedImageIndex: Int = 0,
    val isLoading: Boolean = false,
    val isAddingToCart: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null,
    val currentUser: User? = null,
    val cartItemCount: Int = 0
)
