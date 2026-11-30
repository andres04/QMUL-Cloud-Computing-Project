package qmul.marketplace.data.storage

class NonWebSessionStorage : SessionStorage {
    private var cachedSession: SessionData? = null
    private var cachedCartJson: String? = null

    override fun saveSession(username: String, token: String, role: String) {
        cachedSession = SessionData(username, token, role)
    }

    override fun getSession(): SessionData? = cachedSession

    override fun clearSession() {
        cachedSession = null
    }

    override fun saveCartJson(json: String) {
        cachedCartJson = json
    }

    override fun getCartJson(): String? = cachedCartJson

    override fun clearCartJson() {
        cachedCartJson = null
    }
}

actual fun createSessionStorage(): SessionStorage = NonWebSessionStorage()
