package qmul.marketplace.presentation.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import qmul.marketplace.domain.usecase.GetCurrentUserUseCase
import qmul.marketplace.domain.usecase.GetOrdersUseCase
import qmul.marketplace.domain.usecase.LogoutUseCase

class OrdersViewModel(
    private val getOrdersUseCase: GetOrdersUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersState())
    val uiState: StateFlow<OrdersState> = _uiState.asStateFlow()

    init {
        syncSessionAndLoadOrders()
    }

    fun syncSessionAndLoadOrders() {
        val user = getCurrentUserUseCase()
        _uiState.update { it.copy(currentUser = user) }
        loadOrders()
    }

    fun loadOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = getOrdersUseCase()
            result.fold(
                onSuccess = { ordersList ->
                    _uiState.update {
                        it.copy(orders = ordersList, isLoading = false)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message)
                    }
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.update { it.copy(currentUser = null) }
        }
    }
}
