package qmul.marketplace.presentation.checkout.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import qmul.marketplace.domain.model.ShippingAddress

/**
 * Form component for entering UK shipping address details.
 */
@Composable
fun ShippingAddressForm(
    address: ShippingAddress,
    onAddressLine1Changed: (String) -> Unit,
    onAddressLine2Changed: (String) -> Unit,
    onCityChanged: (String) -> Unit,
    onPostcodeChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Shipping Address",
                    tint = Color(0xFF0F172A),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Shipping Address (UK)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF0F172A)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Address Line 1
            OutlinedTextField(
                value = address.addressLine1,
                onValueChange = onAddressLine1Changed,
                label = { Text("Address Line 1", fontSize = 12.sp) },
                placeholder = { Text("e.g. 10 Downing Street", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Address",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0F172A),
                    unfocusedBorderColor = Color(0xFFCBD5E1)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Address Line 2 (Optional)
            OutlinedTextField(
                value = address.addressLine2,
                onValueChange = onAddressLine2Changed,
                label = { Text("Address Line 2 (Optional)", fontSize = 12.sp) },
                placeholder = { Text("Flat, Suite, Building...", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0F172A),
                    unfocusedBorderColor = Color(0xFFCBD5E1)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // City & Postcode Row
            Row(modifier = Modifier.fillMaxWidth()) {
                // City
                OutlinedTextField(
                    value = address.city,
                    onValueChange = onCityChanged,
                    label = { Text("Town / City", fontSize = 12.sp) },
                    placeholder = { Text("London", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0F172A),
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )

                Spacer(modifier = Modifier.width(12.dp))

                // UK Postcode
                OutlinedTextField(
                    value = address.postcode,
                    onValueChange = { onPostcodeChanged(it.uppercase()) },
                    label = { Text("Postcode (UK)", fontSize = 12.sp) },
                    placeholder = { Text("E1 4NS", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0F172A),
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Country (Fixed UK)
            OutlinedTextField(
                value = address.country,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text("Country", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledBorderColor = Color(0xFFCBD5E1),
                    disabledTextColor = Color(0xFF475569)
                )
            )
        }
    }
}

@Preview
@Composable
private fun ShippingAddressFormPreview() {
    MaterialTheme {
        ShippingAddressForm(
            address = ShippingAddress(),
            onAddressLine1Changed = {},
            onAddressLine2Changed = {},
            onCityChanged = {},
            onPostcodeChanged = {}
        )
    }
}
