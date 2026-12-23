package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FairGoBorder
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoMintContainer
import com.example.ui.theme.FairGoMintDark
import com.example.ui.theme.FairGoSlateDeep
import com.example.ui.theme.FairGoSoftGrey
import com.example.ui.util.VerificationMediaStorage

/**
 * Lightweight animated skeleton loader cards used while data loads
 * so low-end devices never display a blank or frozen screen.
 */
@Composable
fun FairGoSkeletonList(
    count: Int = 3,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "fairgo_skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    val barColor = Color(0xFFCBD5E1).copy(alpha = alpha)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("fairgo_skeleton_loader"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(count) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = FairGoSoftGrey,
                border = BorderStroke(1.dp, FairGoBorder.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(barColor)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(barColor)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.45f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(barColor.copy(alpha = alpha * 0.75f))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(barColor.copy(alpha = alpha * 0.8f))
                    )
                }
            }
        }
    }
}

/**
 * Reusable pagination control for 20-item pages ("Load More").
 */
@Composable
fun FairGoLoadMoreButton(
    shownCount: Int,
    totalCount: Int,
    labelPrefix: String = "Load More",
    pageSize: Int = 20,
    tag: String = "load_more_button",
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (shownCount >= totalCount) return
    val remaining = (totalCount - shownCount).coerceAtLeast(0)
    val nextBatch = remaining.coerceAtMost(pageSize)
    OutlinedButton(
        onClick = onLoadMore,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, FairGoMint),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = FairGoSlateDeep),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = FairGoMintDark,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$labelPrefix (+$nextBatch) • $shownCount of $totalCount",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Compact badge indicating client-side compression size (e.g. "92 KB WebP").
 */
@Composable
fun FairGoCompressionBadge(
    filePath: String,
    modifier: Modifier = Modifier
) {
    if (filePath.isBlank()) return
    val label = VerificationMediaStorage.formatCompactSizeLabel(filePath)
    if (label.isBlank()) return
    Surface(
        color = FairGoMintContainer,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = FairGoMintDark,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = FairGoMintDark
            )
        }
    }
}
