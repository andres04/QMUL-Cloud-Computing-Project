package qmul.marketplace.data.repositories

import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import qmul.marketplace.data.network.AuthApi
import qmul.marketplace.data.network.LoginRequestDto
import qmul.marketplace.data.network.RegisterRequestDto
import qmul.marketplace.data.storage.SessionStorage
import qmul.marketplace.domain.model.AuthCredentials
import qmul.marketplace.domain.model.Role
import qmul.marketplace.domain.model.SignUpData
import qmul.marketplace.domain.model.User
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.navigation.Destination

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val sessionStorage: SessionStorage
) : AuthRepository {

    private var savedToken: String? = null
    private var savedRefreshToken: String? = null
    private var currentUser: User? = null
    private var returnDestination: Destination? = null

    private val _currentUserFlow = MutableStateFlow<User?>(null)
    override val currentUserFlow: StateFlow<User?> = _currentUserFlow.asStateFlow()

    init {
        try {
            val session = sessionStorage.getSession()
            if (session != null) {
                val role = try {
                    Role.valueOf(session.role)
                } catch (e: Throwable) {
                    Role.CUSTOMER
                }
                val isMerchant = role == Role.MERCHANT
                val restoredUser = User(
                    id = session.username,
                    username = session.username,
                    token = session.token,
                    role = role,
                    merchantName = if (isMerchant) "${session.username}'s Shop" else null
                )
                savedToken = session.token
                savedRefreshToken = session.refreshToken
                currentUser = restoredUser
                _currentUserFlow.value = restoredUser
            }
        } catch (e: Throwable) {
            savedToken = null
            savedRefreshToken = null
            currentUser = null
            _currentUserFlow.value = null
        }
    }

    override fun setReturnDestination(destination: Destination?) {
        returnDestination = destination
    }

    override fun getReturnDestination(): Destination? {
        return returnDestination
    }

    override suspend fun refreshTokenSilently(): Boolean {
        val refresh = savedRefreshToken ?: sessionStorage.getSession()?.refreshToken ?: return false
        return try {
            val response = authApi.refreshToken(refresh)
            val newAccess = response.access
            val newRefresh = response.refresh ?: refresh
            savedToken = newAccess
            savedRefreshToken = newRefresh
            val updatedUser = currentUser?.copy(token = newAccess)
            currentUser = updatedUser
            _currentUserFlow.value = updatedUser
            val username = updatedUser?.username ?: "user"
            val role = updatedUser?.role?.name ?: "CUSTOMER"
            sessionStorage.saveSession(username, newAccess, role, newRefresh)
            true
        } catch (e: Throwable) {
            logout()
            false
        }
    }

    override suspend fun login(credentials: AuthCredentials): Result<User> {
        return runCatching {
            if (credentials.username.isBlank() || credentials.password.isBlank()) {
                throw IllegalArgumentException("Username and password cannot be empty")
            }

            val inputUser = credentials.username.trim()
            val inputPass = credentials.password.trim()

            try {
                val loginResponse = authApi.login(
                    LoginRequestDto(
                        username = inputUser,
                        password = inputPass
                    )
                )

                val token = loginResponse.access
                val refreshToken = loginResponse.refresh
                val isMerchant = inputUser.contains("merchant", ignoreCase = true) || inputUser.equals("bob", ignoreCase = true)
                val role = if (isMerchant) Role.MERCHANT else Role.CUSTOMER

                val user = User(
                    id = inputUser,
                    username = inputUser,
                    token = token,
                    role = role,
                    merchantName = if (isMerchant) "$inputUser's Shop" else null
                )

                savedToken = token
                savedRefreshToken = refreshToken
                currentUser = user
                _currentUserFlow.value = user
                sessionStorage.saveSession(user.username, token, role.name, refreshToken)
                user
            } catch (e: ClientRequestException) {
                if (e.response.status.value == 401) {
                    throw IllegalArgumentException("Invalid username or password")
                } else {
                    throw IllegalArgumentException("Authentication failed (${e.response.status.value})")
                }
            }
        }
    }

    override suspend fun signUp(data: SignUpData): Result<User> {
        return runCatching {
            if (data.username.isBlank() || data.email.isBlank() || data.password.isBlank()) {
                throw IllegalArgumentException("Username, email, and password are required")
            }
            if (data.password != data.confirmPassword) {
                throw IllegalArgumentException("Passwords do not match")
            }

            val inputUser = data.username.trim()
            val inputEmail = data.email.trim()
            val inputPass = data.password

            try {
                val registerResponse = authApi.register(
                    RegisterRequestDto(
                        username = inputUser,
                        email = inputEmail,
                        password = inputPass,
                        role = "customer"
                    )
                )

                val loginResponse = authApi.login(
                    LoginRequestDto(
                        username = inputUser,
                        password = inputPass
                    )
                )

                val token = loginResponse.access
                val refreshToken = loginResponse.refresh
                val user = User(
                    id = registerResponse.id.toString(),
                    username = registerResponse.username,
                    token = token,
                    role = Role.CUSTOMER,
                    merchantName = null
                )

                savedToken = token
                savedRefreshToken = refreshToken
                currentUser = user
                _currentUserFlow.value = user
                sessionStorage.saveSession(user.username, token, Role.CUSTOMER.name, refreshToken)
                user
            } catch (e: ClientRequestException) {
                if (e.response.status.value == 400) {
                    throw IllegalArgumentException("Username or email already exists or password is invalid")
                } else {
                    throw IllegalArgumentException("Registration failed (${e.response.status.value})")
                }
            }
        }
    }

    override fun isLoggedIn(): Boolean = currentUser != null

    override fun getCurrentUser(): User? = currentUser

    override suspend fun logout() {
        savedToken = null
        savedRefreshToken = null
        currentUser = null
        _currentUserFlow.value = null
        sessionStorage.clearSession()
    }

    fun getSavedToken(): String? = savedToken
}
