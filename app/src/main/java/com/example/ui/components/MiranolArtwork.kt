package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandTeal

/**
 * Clean geometric gradient hero backdrop representing MIRO's global English platform.
 */
@Composable
fun MiranolHeroArtwork(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0F2A5F), BrandBlue, BrandTeal),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = size.minDimension * 0.72f,
            center = Offset(size.width * 0.92f, size.height * 0.12f)
        )
        drawCircle(
            color = BrandGreen.copy(alpha = 0.22f),
            radius = size.minDimension * 0.45f,
            center = Offset(size.width * 0.12f, size.height * 0.98f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.06f),
            radius = size.minDimension * 0.28f,
            center = Offset(size.width * 0.72f, size.height * 0.85f)
        )
    }
}

/**
 * Compact circular MIRO emblem used in tutor chat and headers.
 */
@Composable
fun MiranolMascotAvatar(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 18.sp
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(BrandBlue, BrandTeal)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "M",
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
