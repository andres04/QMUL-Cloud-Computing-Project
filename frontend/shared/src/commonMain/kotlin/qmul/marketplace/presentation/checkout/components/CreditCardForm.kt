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
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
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
import qmul.marketplace.domain.model.CreditCard

/**
 * Form component for entering online credit card payment details.
 */
@Composable
fun CreditCardForm(
    card: CreditCard,
    onCardNumberChanged: (String) -> Unit,
    onCardHolderChanged: (String) -> Unit,
    onExpiryChanged: (String) -> Unit,
    onCvvChanged: (String) -> Unit,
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
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Credit Card",
                    tint = Color(0xFF0F172A),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Payment details (Credit Card)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF0F172A)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cardholder Name
            OutlinedTextField(
                value = card.cardHolder,
                onValueChange = onCardHolderChanged,
                label = { Text("Cardholder Name", fontSize = 12.sp) },
                placeholder = { Text("e.g. Jane Doe", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Cardholder",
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

            // Card Number
            OutlinedTextField(
                value = card.cardNumber,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == ' ' }.take(19)
                    onCardNumberChanged(filtered)
                },
                label = { Text("Card Number", fontSize = 12.sp) },
                placeholder = { Text("1234 5678 9101 1121", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Card Number",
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

            // Expiry & CVV Row
            Row(modifier = Modifier.fillMaxWidth()) {
                // Expiry Date (MM/YY)
                OutlinedTextField(
                    value = card.expiryDate,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it == '/' }.take(5)
                        onExpiryChanged(filtered)
                    },
                    label = { Text("Expiry (MM/YY)", fontSize = 12.sp) },
                    placeholder = { Text("12/28", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0F172A),
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )

                Spacer(modifier = Modifier.width(12.dp))

                // CVV
                OutlinedTextField(
                    value = card.cvv,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }.take(4)
                        onCvvChanged(filtered)
                    },
                    label = { Text("CVV", fontSize = 12.sp) },
                    placeholder = { Text("123", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "CVV Security",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0F172A),
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )
            }
        }
    }
}

@Preview
@Composable
private fun CreditCardFormPreview() {
    MaterialTheme {
        CreditCardForm(
            card = CreditCard(),
            onCardNumberChanged = {},
            onCardHolderChanged = {},
            onExpiryChanged = {},
            onCvvChanged = {}
        )
    }
}
