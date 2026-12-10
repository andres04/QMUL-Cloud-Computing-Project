package qmul.marketplace.presentation.checkout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import qmul.marketplace.navigation.Destination

/**
 * Main Stateless screen evaluating window breakpoint for mobile/desktop Checkout layout and displaying Snackbar errors.
 */
@Composable
fun CheckoutScreen(
    state: CheckoutState,
    onEvent: (CheckoutEvents) -> Unit,
    modifier: Modifier = Modifier,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Display error message in Snackbar if validation or payment REST call fails
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            onEvent(CheckoutEvents.OnDismissError)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF991B1B),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    ) { _ ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            if (maxWidth < 600.dp) {
                CheckoutMobileContent(
                    state = state,
                    onEvent = onEvent,
                    onBackClick = onBack,
                    onNavigate = onNavigate
                )
            } else {
                CheckoutDesktopContent(
                    state = state,
                    onEvent = onEvent,
                    onBackClick = onBack,
                    onNavigate = onNavigate
                )
            }
        }
    }
}

@Preview
@Composable
private fun CheckoutScreenPreview() {
    MaterialTheme {
        CheckoutScreen(
            state = CheckoutState(),
            onEvent = {}
        )
    }
}
