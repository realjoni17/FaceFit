package com.example.facefit.presentation.components


import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.facefit.domain.models.FaceFilter


@Composable
fun FilterCarousel(
    filters: List<FaceFilter>,
    selectedFilter: FaceFilter,
    onFilterSelected: (FaceFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xCC000000))
                )
            )
            .padding(vertical = 12.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filters, key = { it.id }) { filter ->
                FilterItem(
                    filter = filter,
                    isSelected = filter.id == selectedFilter.id,
                    onClick = { onFilterSelected(filter) }
                )
            }
        }
    }
}

@Composable
private fun FilterItem(
    filter: FaceFilter,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val size by animateDpAsState(
        targetValue = if (isSelected) 68.dp else 58.dp,
        animationSpec = tween(200),
        label = "filter_size"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    if (isSelected)
                        Brush.radialGradient(listOf(Color(0xFF7B2FBE), Color(0xFF4A148C)))
                    else
                        Brush.radialGradient(listOf(Color(0xFF2D2D2D), Color(0xFF1A1A1A)))
                )
                .then(
                    if (isSelected)
                        Modifier.border(2.dp, Color(0xFFBB86FC), CircleShape)
                    else
                        Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = filter.emoji,
                fontSize = if (isSelected) 26.sp else 22.sp
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = filter.name,
            fontSize = 10.sp,
            color = if (isSelected) Color(0xFFBB86FC) else Color.Gray,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
