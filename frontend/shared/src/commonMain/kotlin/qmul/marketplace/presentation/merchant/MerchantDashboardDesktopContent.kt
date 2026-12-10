package qmul.marketplace.presentation.merchant

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import qmul.marketplace.navigation.Destination
import qmul.marketplace.presentation.catalog.components.CatalogTopBar
import qmul.marketplace.presentation.components.ShimmerAsyncImage
import qmul.marketplace.presentation.merchant.components.ProductEditorDialog
import qmul.marketplace.presentation.merchant.components.ProductPurchasedItemsDialog

@Composable
fun MerchantDashboardDesktopContent(
    state: MerchantDashboardState,
    onEvent: (MerchantDashboardEvents) -> Unit,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Universal Top Navigation Bar
        CatalogTopBar(
            cartItemCount = 0,
            isMobile = false,
            showSearch = false,
            showBackArrow = true,
            isDashboardScreen = true,
            onBackClick = onBack,
            currentUser = state.currentUser,
            onLoginClick = { onNavigate(Destination.Login) },
            onLogoutClick = { onEvent(MerchantDashboardEvents.OnLogout) },
            onMyOrdersClick = { onNavigate(Destination.Orders) },
            onDashboardClick = { onNavigate(Destination.MerchantDashboard) },
            onCatalogClick = { onNavigate(Destination.Catalog) },
            onBasketClick = { onNavigate(Destination.Basket) }
        )

        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 24.dp)
        ) {
            // Header Row: Merchant Store Title + Add Product Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Merchant Dashboard",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Managing products for store: ${state.currentUser?.merchantName ?: "Northwind Audio"}",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Add New Product Button
                Button(
                    onClick = { onEvent(MerchantDashboardEvents.OnAddProductClicked) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Product",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add New Product", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Products List (Row Items)
            Box(
                modifier = Modifier.weight(1f)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF0F172A)
                    )
                } else if (state.products.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No products found for your store",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Click 'Add New Product' to start selling in the marketplace.",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(state.products) { product ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // 1. Thumbnail Image on Left
                                    Box(
                                        modifier = Modifier
                                            .size(76.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFF1F5F9))
                                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                                    ) {
                                        if (product.imageUrl.isNotBlank()) {
                                            ShimmerAsyncImage(
                                                model = product.imageUrl,
                                                contentDescription = product.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    // 2. Product Details Info in Middle
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = product.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color(0xFF0F172A)
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "£${product.price} · ${product.category}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF64748B)
                                            )

                                            Spacer(modifier = Modifier.width(16.dp))

                                            Text(
                                                text = if (product.stock > 0) "Stock: ${product.stock}" else "Out of stock",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (product.stock > 0) Color(0xFF16A34A) else Color(0xFFDC2626)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(20.dp))

                                    // 3. Three Action Buttons on the Right (Edit, Purchased Items, Delete)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Button 1: Edit
                                        OutlinedButton(
                                            onClick = { onEvent(MerchantDashboardEvents.OnEditProductClicked(product)) },
                                            modifier = Modifier.height(38.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = Color(0xFF0F172A),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Edit", fontSize = 12.sp, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                                        }

                                        // Button 2: Purchased Items
                                        OutlinedButton(
                                            onClick = { onEvent(MerchantDashboardEvents.OnShowPurchasedItemsClicked(product)) },
                                            modifier = Modifier.height(38.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFF8FAFC)),
                                            contentPadding = PaddingValues(horizontal = 12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ShoppingCart,
                                                contentDescription = "Purchased Items",
                                                tint = Color(0xFF0F172A),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Purchased Items", fontSize = 12.sp, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                                        }

                                        // Button 3: Delete
                                        OutlinedButton(
                                            onClick = { onEvent(MerchantDashboardEvents.OnDeleteProductClicked(product.id)) },
                                            modifier = Modifier.height(38.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                            contentPadding = PaddingValues(horizontal = 12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color.Red,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Delete", fontSize = 12.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isEditorDialogOpen) {
        ProductEditorDialog(
            productDetail = state.editingProduct,
            onDismiss = { onEvent(MerchantDashboardEvents.OnDismissEditorDialog) },
            onSave = { updated -> onEvent(MerchantDashboardEvents.OnSaveProductSubmitted(updated)) }
        )
    }

    if (state.isPurchasedItemsDialogOpen) {
        ProductPurchasedItemsDialog(
            product = state.selectedProductForSales,
            salesHistory = state.selectedProductSalesHistory,
            isLoading = state.isSalesHistoryLoading,
            onDismiss = { onEvent(MerchantDashboardEvents.OnDismissPurchasedItemsDialog) }
        )
    }
}

@Preview
@Composable
private fun MerchantDashboardDesktopContentPreview() {
    MaterialTheme {
        MerchantDashboardDesktopContent(
            state = MerchantDashboardState(),
            onEvent = {}
        )
    }
}
