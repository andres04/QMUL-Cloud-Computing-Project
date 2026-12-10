package qmul.marketplace.presentation.checkout

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
 * Mobile content layout for Checkout screen matching mobile form design with top back header and action buttons.
 */
@Composable
fun CheckoutMobileContent(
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
            isMobile = true,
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

        // Form Scroll Container
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Shipping Address Form
            ShippingAddressForm(
                address = state.address,
                onAddressLine1Changed = { onEvent(CheckoutEvents.OnAddressLine1Changed(it)) },
                onAddressLine2Changed = { onEvent(CheckoutEvents.OnAddressLine2Changed(it)) },
                onCityChanged = { onEvent(CheckoutEvents.OnCityChanged(it)) },
                onPostcodeChanged = { onEvent(CheckoutEvents.OnPostcodeChanged(it)) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Credit Card Form
            CreditCardForm(
                card = state.card,
                onCardNumberChanged = { onEvent(CheckoutEvents.OnCardNumberChanged(it)) },
                onCardHolderChanged = { onEvent(CheckoutEvents.OnCardHolderChanged(it)) },
                onExpiryChanged = { onEvent(CheckoutEvents.OnExpiryChanged(it)) },
                onCvvChanged = { onEvent(CheckoutEvents.OnCvvChanged(it)) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Order Summary Panel
            OrderSummaryPanel(
                summary = state.summary,
                cartItems = state.cartItems,
                onEditBasketClicked = { onNavigate(Destination.Basket) },
                onCheckoutClicked = { onEvent(CheckoutEvents.OnPayClicked) }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons (Back & Pay)
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onNavigate(Destination.Catalog) },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Back to catalog", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = { onEvent(CheckoutEvents.OnPayClicked) },
                    enabled = !state.isLoading,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Pay",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pay £${state.summary.total}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview
@Composable
private fun CheckoutMobileContentPreview() {
    MaterialTheme {
        CheckoutMobileContent(
            state = CheckoutState(),
            onEvent = {},
            onBackClick = {}
        )
    }
}
