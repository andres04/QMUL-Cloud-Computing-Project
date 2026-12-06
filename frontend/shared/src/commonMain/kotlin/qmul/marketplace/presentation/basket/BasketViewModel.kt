package qmul.marketplace.presentation.basket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import qmul.marketplace.domain.model.CartSummary
import qmul.marketplace.domain.usecase.ClearCartUseCase
import qmul.marketplace.domain.usecase.GetCartUseCase
import qmul.marketplace.domain.usecase.GetCurrentUserUseCase
import qmul.marketplace.domain.usecase.LogoutUseCase
import qmul.marketplace.domain.usecase.RemoveFromCartUseCase
import qmul.marketplace.domain.usecase.SyncCartUseCase
import qmul.marketplace.domain.usecase.UpdateCartQuantityUseCase

class BasketViewModel(
    private val getCartUseCase: GetCartUseCase,
    private val updateCartQuantityUseCase: UpdateCartQuantityUseCase,
    private val removeFromCartUseCase: RemoveFromCartUseCase,
    private val clearCartUseCase: ClearCartUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val syncCartUseCase: SyncCartUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BasketState())
    val uiState: StateFlow<BasketState> = _uiState.asStateFlow()

    init {
        syncSession()
        observeCart()
    }

    fun syncSession() {
        _uiState.update { it.copy(currentUser = getCurrentUserUseCase()) }
        viewModelScope.launch {
            syncCartUseCase()
        }
    }

    fun onEvent(event: BasketEvents) {
        when (event) {
            is BasketEvents.OnQuantityChanged -> {
                viewModelScope.launch {
                    updateCartQuantityUseCase(event.productId, event.newQuantity)
                }
            }
            is BasketEvents.OnRemoveItem -> {
                viewModelScope.launch {
                    removeFromCartUseCase(event.productId)
                }
            }
            BasketEvents.OnClearCart -> {
                viewModelScope.launch {
                    clearCartUseCase()
                }
            }
            BasketEvents.OnToggleSummaryExpand -> {
                _uiState.update { it.copy(isSummaryExpanded = !it.isSummaryExpanded) }
            }
            BasketEvents.OnDismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
            BasketEvents.OnSyncSession -> {
                syncSession()
            }
            BasketEvents.OnLogout -> {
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
            BasketEvents.OnCheckoutClicked,
            BasketEvents.OnContinueShopping -> {
                // Handled via View navigation callbacks
            }
        }
    }

    private fun observeCart() {
        viewModelScope.launch {
            getCartUseCase().collectLatest { items ->
                val newSummary = CartSummary.calculate(items)
                _uiState.update {
                    it.copy(
                        cartItems = items,
                        summary = newSummary
                    )
                }
            }
        }
    }
}
