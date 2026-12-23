package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SampleData
import com.example.data.local.HotelRestaurantEntity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestaurantReviewDialog(
    hotel: HotelRestaurantEntity,
    onSubmit: (stars: Int, tags: List<String>, comment: String) -> Unit,
    onDismiss: () -> Unit
) {
    var starRating by remember { mutableIntStateOf(5) }
    var selectedTags by remember { mutableStateOf(setOf("Good Food")) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Rate ${hotel.name}", fontWeight = FontWeight.Bold)
                Text(
                    text = "Share honest Good or Bad feedback",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { starRating = star }) {
                            Icon(
                                imageVector = if (star <= starRating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "$star star",
                                tint = if (star <= starRating) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
                Text(
                    text = if (starRating >= 4) "Sentiment: GOOD Review" else "Sentiment: BAD / Needs Improvement",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (starRating >= 4) Color(0xFF047857) else Color(0xFFDC2626)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SampleData.restaurantReviewTags.forEach { tag ->
                        val active = tag in selectedTags
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedTags = if (active) selectedTags - tag else selectedTags + tag
                            },
                            label = { Text(tag) }
                        )
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it.take(240) },
                    label = { Text("Short review (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restaurant_review_comment_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(starRating, selectedTags.toList(), comment)
                    onDismiss()
                },
                modifier = Modifier.testTag("submit_restaurant_review_button")
            ) {
                Text("Post Rating")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
