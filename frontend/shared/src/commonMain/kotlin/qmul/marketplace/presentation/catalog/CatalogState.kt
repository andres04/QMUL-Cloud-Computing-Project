package qmul.marketplace.presentation.catalog

import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.model.ProductFilter
import qmul.marketplace.domain.model.User

data class CatalogState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val addingProductId: String? = null,
    val redirectToLogin: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null,
    val searchQuery: String = "",
    val savedSearchQuery: String = "",
    val selectedCategory: String? = null,
    val customFilter: ProductFilter? = null,
    val appliedFilter: ProductFilter = ProductFilter(),
    val sortBy: String = "Most popular",
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalItems: Int = 0,
    val maxAvailablePrice: Double = 300.0,
    val cartItems: List<Product> = emptyList(),
    val currentUser: User? = null,
    val cachedColors: List<String> = emptyList()
)
