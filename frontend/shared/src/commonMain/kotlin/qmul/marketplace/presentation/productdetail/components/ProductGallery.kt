package qmul.marketplace.presentation.productdetail.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import qmul.marketplace.presentation.components.ShimmerAsyncImage

/**
 * Image gallery component displaying the main product image.
 * Thumbnail selector is rendered dynamically only if more than 1 image is provided.
 */
@Composable
fun ProductGallery(
    images: List<String>,
    selectedIndex: Int,
    onImageSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val mainImageUrl = images.getOrNull(selectedIndex) ?: images.firstOrNull() ?: ""

    Column(modifier = modifier) {
        // Main Display Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.2f)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFF8FAFC))
                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
        ) {
            if (mainImageUrl.isNotBlank()) {
                ShimmerAsyncImage(
                    model = mainImageUrl,
                    contentDescription = "Main product image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                WireframeCross()
            }
        }

        // Render thumbnail row only when there are multiple images
        if (images.size > 1) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                images.forEachIndexed { i, imageUrl ->
                    val isSelected = i == selectedIndex

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(0xFF0F172A) else Color(0xFFCBD5E1),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .clickable { onImageSelected(i) }
                    ) {
                        if (imageUrl.isNotBlank()) {
                            ShimmerAsyncImage(
                                model = imageUrl,
                                contentDescription = "Thumbnail $i",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            WireframeCross()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WireframeCross() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
            strokeWidth = 1.5f
        )
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(size.width, 0f),
            end = Offset(0f, size.height),
            strokeWidth = 1.5f
        )
    }
}

@Preview
@Composable
private fun ProductGalleryPreview() {
    MaterialTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ProductGallery(
                images = listOf(
                    "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=600&auto=format&fit=crop"
                ),
                selectedIndex = 0,
                onImageSelected = {}
            )
        }
    }
}
