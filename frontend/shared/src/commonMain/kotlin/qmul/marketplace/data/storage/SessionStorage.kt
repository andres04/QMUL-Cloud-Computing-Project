package qmul.marketplace.data.storage

data class SessionData(
    val username: String,
    val token: String,
    val role: String,
    val refreshToken: String? = null
)

interface SessionStorage {
    fun saveSession(username: String, token: String, role: String, refreshToken: String? = null)
    fun getSession(): SessionData?
    fun clearSession()

    fun saveCartJson(json: String)
    fun getCartJson(): String?
    fun clearCartJson()
}

expect fun createSessionStorage(): SessionStorage
