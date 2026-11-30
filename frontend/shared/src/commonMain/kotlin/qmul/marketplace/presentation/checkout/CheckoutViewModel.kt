package qmul.marketplace.presentation.checkout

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
import qmul.marketplace.domain.usecase.ProcessPaymentUseCase

class CheckoutViewModel(
    private val getCartUseCase: GetCartUseCase,
    private val processPaymentUseCase: ProcessPaymentUseCase,
    private val clearCartUseCase: ClearCartUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutState())
    val uiState: StateFlow<CheckoutState> = _uiState.asStateFlow()

    init {
        syncSession()
        observeCartSummary()
    }

    fun syncSession() {
        _uiState.update { it.copy(currentUser = getCurrentUserUseCase()) }
    }

    fun onEvent(event: CheckoutEvents) {
        when (event) {
            is CheckoutEvents.OnCardNumberChanged -> {
                _uiState.update { it.copy(card = it.card.copy(cardNumber = event.number)) }
            }
            is CheckoutEvents.OnCardHolderChanged -> {
                _uiState.update { it.copy(card = it.card.copy(cardHolder = event.holder)) }
            }
            is CheckoutEvents.OnExpiryChanged -> {
                _uiState.update { it.copy(card = it.card.copy(expiryDate = event.expiry)) }
            }
            is CheckoutEvents.OnCvvChanged -> {
                _uiState.update { it.copy(card = it.card.copy(cvv = event.cvv)) }
            }
            is CheckoutEvents.OnAddressLine1Changed -> {
                _uiState.update { it.copy(address = it.address.copy(addressLine1 = event.addressLine1)) }
            }
            is CheckoutEvents.OnAddressLine2Changed -> {
                _uiState.update { it.copy(address = it.address.copy(addressLine2 = event.addressLine2)) }
            }
            is CheckoutEvents.OnCityChanged -> {
                _uiState.update { it.copy(address = it.address.copy(city = event.city)) }
            }
            is CheckoutEvents.OnPostcodeChanged -> {
                _uiState.update { it.copy(address = it.address.copy(postcode = event.postcode)) }
            }
            CheckoutEvents.OnPayClicked -> {
                processPayment()
            }
            CheckoutEvents.OnDismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
            CheckoutEvents.OnUserMessageConsumed -> {
                _uiState.update { it.copy(userMessage = null) }
            }
            CheckoutEvents.OnSyncSession -> {
                syncSession()
            }
            CheckoutEvents.OnLogout -> {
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

    private fun observeCartSummary() {
        viewModelScope.launch {
            getCartUseCase().collectLatest { items ->
                val calculatedSummary = CartSummary.calculate(items)
                _uiState.update {
                    it.copy(
                        cartItems = items,
                        summary = calculatedSummary
                    )
                }
            }
        }
    }

    private fun processPayment() {
        val state = _uiState.value
        if (state.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = processPaymentUseCase(
                card = state.card,
                address = state.address,
                summary = state.summary
            )

            result.fold(
                onSuccess = { orderResult ->
                    clearCartUseCase()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isPaymentSuccess = true,
                            lastOrderResult = orderResult,
                            userMessage = "Payment successful!"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Payment processing failed. Please verify your details."
                        )
                    }
                }
            )
        }
    }
}
