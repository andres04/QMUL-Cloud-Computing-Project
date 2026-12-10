package qmul.marketplace.presentation.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import qmul.marketplace.navigation.Destination
import qmul.marketplace.presentation.basket.components.OrderSummaryPanel
import qmul.marketplace.presentation.catalog.components.CatalogTopBar
import qmul.marketplace.presentation.checkout.components.CreditCardForm
import qmul.marketplace.presentation.checkout.components.ShippingAddressForm

/**
 * Desktop content layout for Checkout screen in 2 columns (Left forms, Right order summary + pay button).
 */
@Composable
fun CheckoutDesktopContent(
    state: CheckoutState,
    onEvent: (CheckoutEvents) -> Unit,
    onBackClick: () -> Unit,
    onNavigate: (Destination) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Universal Top Navigation Bar
        CatalogTopBar(
            cartItemCount = state.summary.totalItems,
            isMobile = false,
            showSearch = false,
            showBackArrow = true,
            onBackClick = onBackClick,
            currentUser = state.currentUser,
            onLoginClick = { onNavigate(Destination.Login) },
            onLogoutClick = { onEvent(CheckoutEvents.OnLogout) },
            onMyOrdersClick = { onNavigate(Destination.Orders) },
            onBasketClick = { onNavigate(Destination.Basket) }
        )

        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 48.dp, vertical = 24.dp)
        ) {
            // Left Column (Forms)
            Column(
                modifier = Modifier.weight(1.4f)
            ) {
                Text(
                    text = "Checkout (Online)",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.height(20.dp))

                ShippingAddressForm(
                    address = state.address,
                    onAddressLine1Changed = { onEvent(CheckoutEvents.OnAddressLine1Changed(it)) },
                    onAddressLine2Changed = { onEvent(CheckoutEvents.OnAddressLine2Changed(it)) },
                    onCityChanged = { onEvent(CheckoutEvents.OnCityChanged(it)) },
                    onPostcodeChanged = { onEvent(CheckoutEvents.OnPostcodeChanged(it)) }
                )

                Spacer(modifier = Modifier.height(20.dp))

                CreditCardForm(
                    card = state.card,
                    onCardNumberChanged = { onEvent(CheckoutEvents.OnCardNumberChanged(it)) },
                    onCardHolderChanged = { onEvent(CheckoutEvents.OnCardHolderChanged(it)) },
                    onExpiryChanged = { onEvent(CheckoutEvents.OnExpiryChanged(it)) },
                    onCvvChanged = { onEvent(CheckoutEvents.OnCvvChanged(it)) }
                )
            }

            Spacer(modifier = Modifier.width(36.dp))

            // Right Column (Order Summary & Action Button)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Spacer(modifier = Modifier.height(44.dp))

                OrderSummaryPanel(
                    summary = state.summary,
                    cartItems = state.cartItems,
                    onEditBasketClicked = { onNavigate(Destination.Basket) },
                    onCheckoutClicked = { onEvent(CheckoutEvents.OnPayClicked) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { onNavigate(Destination.Catalog) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Back to catalog",
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun CheckoutDesktopContentPreview() {
    MaterialTheme {
        CheckoutDesktopContent(
            state = CheckoutState(),
            onEvent = {},
            onBackClick = {}
        )
    }
}
