package qmul.marketplace.domain.repository

import kotlinx.coroutines.flow.StateFlow
import qmul.marketplace.domain.model.AuthCredentials
import qmul.marketplace.domain.model.SignUpData
import qmul.marketplace.domain.model.User
import qmul.marketplace.navigation.Destination

interface AuthRepository {
    val currentUserFlow: StateFlow<User?>
    suspend fun login(credentials: AuthCredentials): Result<User>
    suspend fun signUp(data: SignUpData): Result<User>
    fun isLoggedIn(): Boolean
    fun getCurrentUser(): User?
    suspend fun logout()
    fun setReturnDestination(destination: Destination?)
    fun getReturnDestination(): Destination?
    suspend fun refreshTokenSilently(): Boolean
}
