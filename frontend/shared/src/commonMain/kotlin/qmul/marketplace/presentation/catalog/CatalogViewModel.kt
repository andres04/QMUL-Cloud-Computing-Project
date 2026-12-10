package qmul.marketplace.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import qmul.marketplace.domain.model.Product
import qmul.marketplace.domain.model.ProductFilter
import qmul.marketplace.domain.usecase.AddToCartUseCase
import qmul.marketplace.domain.usecase.GetCartUseCase
import qmul.marketplace.domain.usecase.GetCurrentUserUseCase
import qmul.marketplace.domain.usecase.GetProductsUseCase
import qmul.marketplace.domain.usecase.LogoutUseCase
import qmul.marketplace.domain.usecase.SyncCartUseCase

class CatalogViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val getCartUseCase: GetCartUseCase,
    private val addToCartUseCase: AddToCartUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val syncCartUseCase: SyncCartUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogState())
    val uiState: StateFlow<CatalogState> = _uiState.asStateFlow()

    init {
        observeCurrentUser()
        loadProducts()
        observeCart()
    }

    private fun observeCurrentUser() {
        viewModelScope.launch {
            getCurrentUserUseCase.authRepository.currentUserFlow.collectLatest { user ->
                _uiState.update { it.copy(currentUser = user) }
            }
        }
        syncSession()
    }

    private fun syncSession() {
        _uiState.update { it.copy(currentUser = getCurrentUserUseCase()) }
        viewModelScope.launch {
            syncCartUseCase()
        }
    }

    fun onEvent(event: CatalogEvents) {
        when (event) {
            is CatalogEvents.OnSearch -> {
                _uiState.update {
                    it.copy(
                        searchQuery = event.query,
                        currentPage = 1
                    )
                }
                loadProducts()
            }
            is CatalogEvents.OnCategorySelected -> {
                _uiState.update {
                    val newCategory = if (it.selectedCategory == event.category) null else event.category
                    val newFilter = if (newCategory != null) ProductFilter(category = newCategory) else ProductFilter()
                    it.copy(
                        selectedCategory = newCategory,
                        appliedFilter = newFilter,
                        currentPage = 1
                    )
                }
                loadProducts()
            }
            is CatalogEvents.OnSortByChanged -> {
                _uiState.update {
                    it.copy(
                        sortBy = event.sortBy,
                        currentPage = 1
                    )
                }
                loadProducts()
            }
            is CatalogEvents.OnFilterApplied -> {
                _uiState.update {
                    it.copy(
                        appliedFilter = event.filter,
                        customFilter = event.filter,
                        currentPage = 1
                    )
                }
                loadProducts()
            }
            is CatalogEvents.OnPageChanged -> {
                if (event.page in 1.._uiState.value.totalPages) {
                    _uiState.update { it.copy(currentPage = event.page) }
                    loadProducts()
                }
            }
            CatalogEvents.OnLoadNextPage -> {
                loadNextPageMobile()
            }
            is CatalogEvents.OnAddToCart -> {
                addToCart(event.product)
            }
            CatalogEvents.OnUserMessageConsumed -> {
                _uiState.update { it.copy(userMessage = null) }
            }
            CatalogEvents.OnDismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
            CatalogEvents.OnRefresh -> {
                loadProducts()
            }
            CatalogEvents.OnSyncSession -> {
                syncSession()
            }
            is CatalogEvents.OnTabChanged -> {
                if (event.isSearchTab) {
                    _uiState.update { it.copy(searchQuery = "", savedSearchQuery = "", currentPage = 1) }
                    loadProducts()
                }
            }
            CatalogEvents.OnLogout -> {
                viewModelScope.launch {
                    logoutUseCase()
                    _uiState.update {
                        it.copy(
                            currentUser = null,
                            userMessage = "Logged out successfully"
                        )
                    }
                }
            }
        }
    }

    private fun loadProducts() {
        val currentState = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val activeSearch = if (currentState.searchQuery.isNotBlank()) {
                currentState.searchQuery
            } else if (currentState.savedSearchQuery.isNotBlank()) {
                currentState.savedSearchQuery
            } else {
                null
            }

            val result = getProductsUseCase(
                query = activeSearch,
                filter = currentState.appliedFilter,
                sortBy = currentState.sortBy,
                page = currentState.currentPage
            )

            result.fold(
                onSuccess = { productPage ->
                    _uiState.update { state ->
                        val defaultColors = listOf("Black", "Gold", "Etoupe", "Rouge", "Vert", "Bleu", "Chai", "Craie")
                        val extractedColors = productPage.products.mapNotNull { prod ->
                            prod.title.split(" ").find { word ->
                                word in listOf("Togo", "Swift", "Clemence", "Epsom", "Birkin", "Kelly")
                            }
                        }
                        val combinedColors = (state.cachedColors + defaultColors + extractedColors).distinct().sorted()

                        state.copy(
                            products = productPage.products,
                            currentPage = productPage.currentPage,
                            totalPages = productPage.totalPages,
                            totalItems = productPage.totalItems,
                            maxAvailablePrice = productPage.maxAvailablePrice,
                            cachedColors = combinedColors,
                            isLoading = false
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message
                        )
                    }
                }
            )
        }
    }

    private fun loadNextPageMobile() {
        val currentState = _uiState.value
        if (currentState.isLoadingMore || currentState.currentPage >= currentState.totalPages) return

        val nextPage = currentState.currentPage + 1
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            val activeSearch = if (currentState.searchQuery.isNotBlank()) {
                currentState.searchQuery
            } else if (currentState.savedSearchQuery.isNotBlank()) {
                currentState.savedSearchQuery
            } else {
                null
            }

            val result = getProductsUseCase(
                query = activeSearch,
                filter = currentState.appliedFilter,
                sortBy = currentState.sortBy,
                page = nextPage
            )

            result.fold(
                onSuccess = { productPage ->
                    _uiState.update { state ->
                        val combinedProducts = (state.products + productPage.products).distinctBy { it.id }
                        state.copy(
                            products = combinedProducts,
                            currentPage = productPage.currentPage,
                            totalPages = productPage.totalPages,
                            totalItems = productPage.totalItems,
                            isLoadingMore = false
                        )
                    }
                },
                onFailure = {
                    _uiState.update { it.copy(isLoadingMore = false) }
                }
            )
        }
    }

    private fun observeCart() {
        viewModelScope.launch {
            getCartUseCase().collectLatest { items ->
                val flatProducts = items.flatMap { item -> List(item.quantity) { item.product } }
                _uiState.update { it.copy(cartItems = flatProducts) }
            }
        }
    }

    private fun addToCart(product: Product) {
        viewModelScope.launch {
            _uiState.update { it.copy(addingProductId = product.id) }
            try {
                addToCartUseCase(product)
                _uiState.update {
                    it.copy(
                        addingProductId = null,
                        userMessage = "Added '${product.title}' to basket"
                    )
                }
            } catch (e: Throwable) {
                val is401 = e is ClientRequestException && e.response.status.value == 401
                if (is401) {
                    getCurrentUserUseCase.authRepository.setReturnDestination(null)
                }
                _uiState.update {
                    it.copy(
                        addingProductId = null,
                        redirectToLogin = is401,
                        errorMessage = if (is401) "Session expired. Please log in again." else (e.message ?: "Failed to add item to basket")
                    )
                }
            }
        }
    }
}
