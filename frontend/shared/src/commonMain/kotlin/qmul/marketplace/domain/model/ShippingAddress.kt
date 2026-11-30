package qmul.marketplace.domain.model

/**
 * Domain model representing standard UK shipping address details.
 */
data class ShippingAddress(
    val addressLine1: String = "",
    val addressLine2: String = "",
    val city: String = "",
    val postcode: String = "",
    val country: String = "United Kingdom"
)
