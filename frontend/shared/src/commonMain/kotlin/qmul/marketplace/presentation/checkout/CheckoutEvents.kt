package qmul.marketplace.presentation.checkout

sealed interface CheckoutEvents {
    data class OnCardNumberChanged(val number: String) : CheckoutEvents
    data class OnCardHolderChanged(val holder: String) : CheckoutEvents
    data class OnExpiryChanged(val expiry: String) : CheckoutEvents
    data class OnCvvChanged(val cvv: String) : CheckoutEvents

    data class OnAddressLine1Changed(val addressLine1: String) : CheckoutEvents
    data class OnAddressLine2Changed(val addressLine2: String) : CheckoutEvents
    data class OnCityChanged(val city: String) : CheckoutEvents
    data class OnPostcodeChanged(val postcode: String) : CheckoutEvents

    data object OnPayClicked : CheckoutEvents
    data object OnDismissError : CheckoutEvents
    data object OnUserMessageConsumed : CheckoutEvents
    data object OnLogout : CheckoutEvents
    data object OnSyncSession : CheckoutEvents
}
