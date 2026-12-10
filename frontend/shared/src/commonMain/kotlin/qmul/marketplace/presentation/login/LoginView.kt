package qmul.marketplace.presentation.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.navigation.Destination

/**
 * Stateful bridge obtaining LoginViewModel via Koin and connecting state/events to LoginScreen.
 */
@Composable
fun LoginView(
    modifier: Modifier = Modifier,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    currentDestination: Destination = Destination.Login,
    viewModel: LoginViewModel = koinInject(),
    authRepository: AuthRepository = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) {
            val returnDest = authRepository.getReturnDestination()
            authRepository.setReturnDestination(null)
            onNavigate(returnDest ?: Destination.Catalog)
        }
    }

    LoginScreen(
        state = uiState,
        onEvent = { event ->
            when (event) {
                is LoginEvents.OnBackClicked -> onBack()
                is LoginEvents.OnSignUpClicked -> onNavigate(Destination.SignUp)
                else -> viewModel.onEvent(event)
            }
        },
        onNavigate = onNavigate,
        currentDestination = currentDestination,
        modifier = modifier
    )
}
