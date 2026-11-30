package qmul.marketplace.domain.model

data class User(
    val id: String,
    val username: String,
    val token: String,
    val role: Role = Role.CUSTOMER,
    val merchantName: String? = null
)
