package qmul.marketplace.presentation.merchant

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

@Composable
fun MerchantDashboardScreen(
    state: MerchantDashboardState,
    onEvent: (MerchantDashboardEvents) -> Unit,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.userMessage) {
        state.userMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            onEvent(MerchantDashboardEvents.OnUserMessageConsumed)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF0F172A),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    ) { _ ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            if (maxWidth < 600.dp) {
                MerchantDashboardMobileContent(
                    state = state,
                    onEvent = onEvent,
                    onNavigate = onNavigate,
                    onBack = onBack
                )
            } else {
                MerchantDashboardDesktopContent(
                    state = state,
                    onEvent = onEvent,
                    onNavigate = onNavigate,
                    onBack = onBack
                )
            }
        }
    }
}

@Preview
@Composable
private fun MerchantDashboardScreenPreview() {
    MaterialTheme {
        MerchantDashboardScreen(
            state = MerchantDashboardState(),
            onEvent = {}
        )
    }
}
