package qmul.marketplace.presentation.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import qmul.marketplace.domain.usecase.GetCurrentUserUseCase
import qmul.marketplace.domain.usecase.GetOrderDetailUseCase
import qmul.marketplace.domain.usecase.LogoutUseCase

class OrderDetailViewModel(
    private val getOrderDetailUseCase: GetOrderDetailUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDetailState())
    val uiState: StateFlow<OrderDetailState> = _uiState.asStateFlow()

    private var currentOrderId: String? = null

    init {
        syncSession()
    }

    fun syncSession() {
        _uiState.update { it.copy(currentUser = getCurrentUserUseCase()) }
    }

    fun loadOrder(orderId: String) {
        syncSession()
        if (currentOrderId == orderId && _uiState.value.orderDetail != null) return
        currentOrderId = orderId

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = getOrderDetailUseCase(orderId)
            result.fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(
                            orderDetail = detail,
                            isLoading = false
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Order not found"
                        )
                    }
                }
            )
        }
    }

    fun onEvent(event: OrderDetailEvents) {
        when (event) {
            is OrderDetailEvents.LoadOrder -> loadOrder(event.orderId)
            OrderDetailEvents.OnDismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.update { it.copy(currentUser = null) }
        }
    }
}
