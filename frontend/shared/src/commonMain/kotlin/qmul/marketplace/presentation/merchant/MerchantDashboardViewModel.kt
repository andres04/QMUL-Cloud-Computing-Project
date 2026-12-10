package qmul.marketplace.presentation.merchant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.domain.usecase.CreateProductUseCase
import qmul.marketplace.domain.usecase.DeleteProductUseCase
import qmul.marketplace.domain.usecase.GetCurrentUserUseCase
import qmul.marketplace.domain.usecase.GetMerchantProductDetailUseCase
import qmul.marketplace.domain.usecase.GetMerchantProductsUseCase
import qmul.marketplace.domain.usecase.GetProductSalesHistoryUseCase
import qmul.marketplace.domain.usecase.LogoutUseCase
import qmul.marketplace.domain.usecase.UpdateProductUseCase

class MerchantDashboardViewModel(
    private val getMerchantProductsUseCase: GetMerchantProductsUseCase,
    private val getMerchantProductDetailUseCase: GetMerchantProductDetailUseCase,
    private val createProductUseCase: CreateProductUseCase,
    private val updateProductUseCase: UpdateProductUseCase,
    private val deleteProductUseCase: DeleteProductUseCase,
    private val getProductSalesHistoryUseCase: GetProductSalesHistoryUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MerchantDashboardState())
    val uiState: StateFlow<MerchantDashboardState> = _uiState.asStateFlow()

    init {
        syncSessionAndLoadProducts()
    }

    fun syncSessionAndLoadProducts() {
        val user = getCurrentUserUseCase()
        _uiState.update { it.copy(currentUser = user) }
        val merchantName = user?.merchantName ?: "Bob's Store"
        loadMerchantProducts(merchantName)
    }

    fun loadMerchantProducts(merchantName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = getMerchantProductsUseCase(merchantName)
            result.fold(
                onSuccess = { productsList ->
                    _uiState.update {
                        it.copy(
                            products = productsList,
                            isLoading = false
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to load merchant products"
                        )
                    }
                }
            )
        }
    }

    fun onEvent(event: MerchantDashboardEvents) {
        when (event) {
            MerchantDashboardEvents.OnLoadProducts -> {
                val merchantName = _uiState.value.currentUser?.merchantName ?: "Bob's Store"
                loadMerchantProducts(merchantName)
            }
            MerchantDashboardEvents.OnAddProductClicked -> {
                val currentMerchant = _uiState.value.currentUser?.merchantName ?: "Bob's Store"
                _uiState.update {
                    it.copy(
                        isEditorDialogOpen = true,
                        editingProduct = ProductDetail(
                            id = "prd_" + (100..999).random(),
                            title = "",
                            brand = currentMerchant,
                            price = 0.0,
                            rating = 5.0,
                            reviewCount = 1,
                            description = "",
                            category = "Ceramics",
                            merchantName = currentMerchant
                        )
                    )
                }
            }
            is MerchantDashboardEvents.OnEditProductClicked -> {
                viewModelScope.launch {
                    val detailResult = getMerchantProductDetailUseCase(event.product.id)
                    val detail = detailResult.getOrNull() ?: ProductDetail(
                        id = event.product.id,
                        title = event.product.title,
                        brand = event.product.merchantName,
                        price = event.product.price,
                        rating = event.product.rating,
                        reviewCount = 10,
                        description = "",
                        images = if (event.product.imageUrl.isNotBlank()) listOf(event.product.imageUrl) else emptyList(),
                        category = event.product.category,
                        merchantName = event.product.merchantName,
                        stock = event.product.stock
                    )
                    _uiState.update {
                        it.copy(
                            isEditorDialogOpen = true,
                            editingProduct = detail
                        )
                    }
                }
            }
            is MerchantDashboardEvents.OnShowPurchasedItemsClicked -> {
                viewModelScope.launch {
                    _uiState.update {
                        it.copy(
                            isPurchasedItemsDialogOpen = true,
                            selectedProductForSales = event.product,
                            isSalesHistoryLoading = true,
                            selectedProductSalesHistory = emptyList()
                        )
                    }
                    val salesResult = getProductSalesHistoryUseCase(event.product.id, event.product.title)
                    val salesList = salesResult.getOrNull() ?: emptyList()
                    _uiState.update {
                        it.copy(
                            selectedProductSalesHistory = salesList,
                            isSalesHistoryLoading = false
                        )
                    }
                }
            }
            MerchantDashboardEvents.OnDismissPurchasedItemsDialog -> {
                _uiState.update {
                    it.copy(
                        isPurchasedItemsDialogOpen = false,
                        selectedProductForSales = null,
                        selectedProductSalesHistory = emptyList()
                    )
                }
            }
            is MerchantDashboardEvents.OnDeleteProductClicked -> {
                viewModelScope.launch {
                    val result = deleteProductUseCase(event.productId)
                    result.fold(
                        onSuccess = {
                            _uiState.update {
                                it.copy(
                                    products = it.products.filterNot { p -> p.id == event.productId },
                                    userMessage = "Product deleted successfully"
                                )
                            }
                        },
                        onFailure = { error ->
                            _uiState.update {
                                it.copy(errorMessage = error.message ?: "Failed to delete product")
                            }
                        }
                    )
                }
            }
            is MerchantDashboardEvents.OnSaveProductSubmitted -> {
                viewModelScope.launch {
                    val isEditingExisting = _uiState.value.products.any { it.id == event.productDetail.id }
                    val result = if (isEditingExisting) {
                        updateProductUseCase(event.productDetail)
                    } else {
                        createProductUseCase(event.productDetail)
                    }

                    result.fold(
                        onSuccess = { _ ->
                            val currentMerchant = _uiState.value.currentUser?.merchantName ?: "Bob's Store"
                            _uiState.update {
                                it.copy(
                                    isEditorDialogOpen = false,
                                    editingProduct = null,
                                    userMessage = "Product saved successfully"
                                )
                            }
                            loadMerchantProducts(currentMerchant)
                        },
                        onFailure = { error ->
                            _uiState.update {
                                it.copy(errorMessage = error.message ?: "Failed to save product")
                            }
                        }
                    )
                }
            }
            MerchantDashboardEvents.OnDismissEditorDialog -> {
                _uiState.update {
                    it.copy(
                        isEditorDialogOpen = false,
                        editingProduct = null
                    )
                }
            }
            MerchantDashboardEvents.OnDismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
            MerchantDashboardEvents.OnUserMessageConsumed -> {
                _uiState.update { it.copy(userMessage = null) }
            }
            MerchantDashboardEvents.OnLogout -> {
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
}
