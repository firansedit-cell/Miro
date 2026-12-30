package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FrontHand
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonIllustration(
    key: String,
    contentDescriptionText: String,
    size: Dp = 72.dp,
    colorHex: Long? = null,
    numberValue: Int? = null,
    modifier: Modifier = Modifier
) {
    val boxMod = modifier
        .size(size)
        .semantics { contentDescription = contentDescriptionText }

    // 1. Color splash mode
    if (key == "color" && colorHex != null) {
        val swatch = Color(colorHex)
        Box(
            modifier = boxMod
                .clip(RoundedCornerShape(size * 0.28f))
                .background(swatch)
                .border(
                    width = 2.dp,
                    color = if (colorHex == 0xFFF5F5F5L) Color(0xFFCBD5E1) else swatch.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(size * 0.28f)
                )
        ) {
            Box(
                modifier = Modifier
                    .padding(size * 0.14f)
                    .size(size * 0.26f)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.35f))
            )
        }
        return
    }

    // 2. Number / countable star dots mode
    if (key == "number" && numberValue != null) {
        if (numberValue <= 10) {
            Box(
                modifier = boxMod
                    .clip(RoundedCornerShape(size * 0.26f))
                    .background(Color(0xFFFEF3C7)),
                contentAlignment = Alignment.Center
            ) {
                FlowRow(
                    modifier = Modifier.padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                    maxItemsInEachRow = if (numberValue <= 4) 2 else if (numberValue <= 6) 3 else 4
                ) {
                    repeat(numberValue) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size((size.value * (if (numberValue <= 4) 0.30f else 0.20f)).dp)
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = boxMod
                    .clip(RoundedCornerShape(size * 0.26f))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1565A6), Color(0xFF0E7C86))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = numberValue.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.38f).sp
                )
            }
        }
        return
    }

    // 3. Rainbow special canvas
    if (key == "rainbow") {
        Box(
            modifier = boxMod
                .clip(RoundedCornerShape(size * 0.26f))
                .background(Color(0xFFE0F2FE)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.14f)) {
                val rainbowColors = listOf(
                    Color(0xFFE53935),
                    Color(0xFFFB8C00),
                    Color(0xFFFBC02D),
                    Color(0xFF43A047),
                    Color(0xFF1E88E5),
                    Color(0xFF7E57C2)
                )
                val stroke = (this.size.minDimension / 11f)
                rainbowColors.forEachIndexed { idx, col ->
                    val inset = idx * stroke
                    drawArc(
                        color = col,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(inset, inset + this.size.height * 0.22f),
                        size = Size(
                            (this.size.width - inset * 2).coerceAtLeast(1f),
                            (this.size.height - inset * 2).coerceAtLeast(1f)
                        ),
                        style = Stroke(width = stroke)
                    )
                }
            }
        }
        return
    }

    // 4. Clean playful icon badge for every vocabulary key
    val spec = iconSpecFor(key, colorHex)
    Box(
        modifier = boxMod
            .clip(RoundedCornerShape(size * 0.26f))
            .background(spec.bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = spec.icon,
            contentDescription = null,
            tint = spec.tint,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

private data class IconSpec(val icon: ImageVector, val tint: Color, val bgColor: Color)

private fun iconSpecFor(key: String, colorHex: Long?): IconSpec {
    val overrideTint = colorHex?.let { Color(it) }
    return when (key.lowercase()) {
        "apple" -> IconSpec(Icons.Rounded.Eco, Color(0xFFD1453F), Color(0xFFFCE8E6))
        "banana" -> IconSpec(Icons.Rounded.Eco, Color(0xFFCA8A04), Color(0xFFFEF9C3))
        "orange", "mango" -> IconSpec(Icons.Rounded.Eco, Color(0xFFEA580C), Color(0xFFFFEDD5))
        "carrot" -> IconSpec(Icons.Rounded.Eco, Color(0xFFEA580C), Color(0xFFFFF0DB))
        "leaf" -> IconSpec(Icons.Rounded.Eco, Color(0xFF15803D), Color(0xFFDCFCE7))
        "cat", "dog", "lion", "cow", "horse", "elephant", "giraffe", "zebra", "rabbit", "sheep", "bird" ->
            IconSpec(Icons.Rounded.Pets, overrideTint ?: Color(0xFFB45309), Color(0xFFFFF0D6))
        "fish" -> IconSpec(Icons.Rounded.SetMeal, Color(0xFF0284C7), Color(0xFFE0F2FE))
        "bug" -> IconSpec(Icons.Rounded.BugReport, Color(0xFF15803D), Color(0xFFDCFCE7))
        "water", "rain" -> IconSpec(Icons.Rounded.WaterDrop, Color(0xFF0369A1), Color(0xFFE0F2FE))
        "cup", "juice" -> IconSpec(Icons.Rounded.LocalCafe, Color(0xFFC2410C), Color(0xFFFFEDD5))
        "bread", "food" -> IconSpec(Icons.Rounded.Restaurant, Color(0xFFB45309), Color(0xFFFEF3C7))
        "egg" -> IconSpec(Icons.Rounded.Egg, Color(0xFFD97706), Color(0xFFFEF3C7))
        "house", "nest" -> IconSpec(Icons.Rounded.Home, Color(0xFF92400E), Color(0xFFFEF3C7))
        "chair" -> IconSpec(Icons.Rounded.Chair, Color(0xFF4338CA), Color(0xFFE0E7FF))
        "ball" -> IconSpec(Icons.Rounded.SportsSoccer, Color(0xFF1565A6), Color(0xFFE4F1FC))
        "umbrella" -> IconSpec(Icons.Rounded.Umbrella, Color(0xFF0891B2), Color(0xFFCFFAFE))
        "bus" -> IconSpec(Icons.Rounded.DirectionsBus, Color(0xFF1565A6), Color(0xFFE4F1FC))
        "bike" -> IconSpec(Icons.Rounded.DirectionsBike, Color(0xFF12805C), Color(0xFFE0F5EC))
        "plane", "kite" -> IconSpec(Icons.Rounded.Flight, Color(0xFF6B46C1), Color(0xFFEDE7FA))
        "boat" -> IconSpec(Icons.Rounded.DirectionsBoat, Color(0xFF0284C7), Color(0xFFE0F2FE))
        "sun" -> IconSpec(Icons.Rounded.WbSunny, Color(0xFFD97706), Color(0xFFFEF3C7))
        "moon" -> IconSpec(Icons.Rounded.NightsStay, Color(0xFF4338CA), Color(0xFFE0E7FF))
        "cloud" -> IconSpec(Icons.Rounded.Cloud, Color(0xFF0284C7), Color(0xFFE0F2FE))
        "tree" -> IconSpec(Icons.Rounded.Park, Color(0xFF15803D), Color(0xFFDCFCE7))
        "flower" -> IconSpec(Icons.Rounded.LocalFlorist, Color(0xFFDB2777), Color(0xFFFCE7F3))
        "mountain" -> IconSpec(Icons.Rounded.Landscape, Color(0xFF0F766E), Color(0xFFCCFBF1))
        "book" -> IconSpec(Icons.Rounded.Book, Color(0xFF6B46C1), Color(0xFFEDE7FA))
        "pen" -> IconSpec(Icons.Rounded.Edit, Color(0xFF1D4ED8), Color(0xFFDBEAFE))
        "school" -> IconSpec(Icons.Rounded.School, Color(0xFF9333EA), Color(0xFFF3E8FF))
        "smile" -> IconSpec(Icons.Rounded.Mood, Color(0xFFD97706), Color(0xFFFEF3C7))
        "heart" -> IconSpec(Icons.Rounded.Favorite, Color(0xFFD1453F), Color(0xFFFCE8E6))
        "music" -> IconSpec(Icons.Rounded.MusicNote, Color(0xFF7C3AED), Color(0xFFEDE9FE))
        "globe" -> IconSpec(Icons.Rounded.Public, Color(0xFF0E7C86), Color(0xFFDFF4F6))
        "family", "baby" -> IconSpec(Icons.Rounded.FamilyRestroom, Color(0xFFBE185D), Color(0xFFFCE7F3))
        "wave" -> IconSpec(Icons.Rounded.WavingHand, Color(0xFF0F766E), Color(0xFFCCFBF1))
        "eye" -> IconSpec(Icons.Rounded.Visibility, Color(0xFF0E7C86), Color(0xFFDFF4F6))
        "ear" -> IconSpec(Icons.Rounded.Hearing, Color(0xFF0E7C86), Color(0xFFDFF4F6))
        "face" -> IconSpec(Icons.Rounded.Face, Color(0xFFD97706), Color(0xFFFEF3C7))
        "hand" -> IconSpec(Icons.Rounded.FrontHand, Color(0xFF0E7C86), Color(0xFFDFF4F6))
        "walk" -> IconSpec(Icons.Rounded.DirectionsWalk, Color(0xFF12805C), Color(0xFFE0F5EC))
        "crown" -> IconSpec(Icons.Rounded.AutoAwesome, Color(0xFF9333EA), Color(0xFFF3E8FF))
        "bulb" -> IconSpec(Icons.Rounded.Lightbulb, Color(0xFFCA8A04), Color(0xFFFEF9C3))
        else -> IconSpec(Icons.Rounded.Star, overrideTint ?: Color(0xFFD97706), Color(0xFFFEF3C7))
    }
}
