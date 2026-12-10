package qmul.marketplace.domain.model

/**
 * Domain model representing credit card details for online checkout payment.
 */
data class CreditCard(
    val cardNumber: String = "",
    val cardHolder: String = "",
    val expiryDate: String = "",
    val cvv: String = ""
)
