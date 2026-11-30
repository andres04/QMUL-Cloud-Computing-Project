package qmul.marketplace.presentation.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import qmul.marketplace.domain.usecase.GetOrderDetailUseCase

class OrderDetailViewModel(
    private val getOrderDetailUseCase: GetOrderDetailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDetailState())
    val uiState: StateFlow<OrderDetailState> = _uiState.asStateFlow()

    private var currentOrderId: String? = null

    fun loadOrder(orderId: String) {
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
                            errorMessage = error.message ?: "Failed to load order detail"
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
}
