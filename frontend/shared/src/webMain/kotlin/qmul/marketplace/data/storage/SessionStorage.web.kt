package qmul.marketplace.data.storage

import kotlinx.browser.localStorage

class WebSessionStorage : SessionStorage {
    override fun saveSession(username: String, token: String, role: String, refreshToken: String?) {
        try {
            val storage = localStorage
            storage.setItem("qmul_user_username", username)
            storage.setItem("qmul_user_token", token)
            storage.setItem("qmul_user_role", role)
            if (!refreshToken.isNullOrBlank()) {
                storage.setItem("qmul_user_refresh_token", refreshToken)
            }
        } catch (e: Throwable) {
            // Ignore storage write errors
        }
    }

    override fun getSession(): SessionData? {
        return try {
            val storage = localStorage
            val username = storage.getItem("qmul_user_username")
            val token = storage.getItem("qmul_user_token")
            val role = storage.getItem("qmul_user_role") ?: "CUSTOMER"
            val refreshToken = storage.getItem("qmul_user_refresh_token")
            if (!username.isNullOrBlank() && !token.isNullOrBlank()) {
                SessionData(username, token, role, refreshToken)
            } else {
                null
            }
        } catch (e: Throwable) {
            null
        }
    }

    override fun clearSession() {
        try {
            val storage = localStorage
            storage.removeItem("qmul_user_username")
            storage.removeItem("qmul_user_token")
            storage.removeItem("qmul_user_role")
            storage.removeItem("qmul_user_refresh_token")
        } catch (e: Throwable) {
            // Ignore storage remove errors
        }
    }

    override fun saveCartJson(json: String) {
        try {
            localStorage.setItem("qmul_cart_data", json)
        } catch (e: Throwable) {
            // Ignore
        }
    }

    override fun getCartJson(): String? {
        return try {
            localStorage.getItem("qmul_cart_data")
        } catch (e: Throwable) {
            null
        }
    }

    override fun clearCartJson() {
        try {
            localStorage.removeItem("qmul_cart_data")
        } catch (e: Throwable) {
            // Ignore
        }
    }
}

actual fun createSessionStorage(): SessionStorage = WebSessionStorage()
