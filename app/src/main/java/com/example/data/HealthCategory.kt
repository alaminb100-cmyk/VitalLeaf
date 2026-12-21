package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class HealthCategory(
    val id: String,
    val label: String,
    val tagline: String,
    val icon: ImageVector,
    @DrawableRes val imageRes: Int?,
    val lightAccent: Color,
    val lightContainer: Color,
    val darkAccent: Color,
    val darkContainer: Color,
) {
    NUTRITION(
        id = "NUTRITION",
        label = "Nutrition",
        tagline = "Whole-food energy",
        icon = Icons.Rounded.Eco,
        imageRes = R.drawable.img_cat_nutrition,
        lightAccent = Color(0xFF2B6347),
        lightContainer = Color(0xFFDCEEE2),
        darkAccent = Color(0xFF93D1AC),
        darkContainer = Color(0xFF1D3A2B),
    ),
    MOVEMENT(
        id = "MOVEMENT",
        label = "Movement",
        tagline = "Gentle strength",
        icon = Icons.Rounded.DirectionsRun,
        imageRes = R.drawable.img_cat_movement,
        lightAccent = Color(0xFFB3542E),
        lightContainer = Color(0xFFF9E2D7),
        darkAccent = Color(0xFFF3A17F),
        darkContainer = Color(0xFF472518),
    ),
    SLEEP(
        id = "SLEEP",
        label = "Sleep",
        tagline = "Deep restoration",
        icon = Icons.Rounded.Bedtime,
        imageRes = R.drawable.img_cat_sleep,
        lightAccent = Color(0xFF455382),
        lightContainer = Color(0xFFE0E5F5),
        darkAccent = Color(0xFFB0BFE8),
        darkContainer = Color(0xFF232B45),
    ),
    MINDFULNESS(
        id = "MINDFULNESS",
        label = "Mindfulness",
        tagline = "Calm focus",
        icon = Icons.Rounded.SelfImprovement,
        imageRes = null,
        lightAccent = Color(0xFF6B4F7A),
        lightContainer = Color(0xFFEDE2F2),
        darkAccent = Color(0xFFD4B8E3),
        darkContainer = Color(0xFF34243D),
    ),
    HYDRATION(
        id = "HYDRATION",
        label = "Hydration",
        tagline = "Daily balance",
        icon = Icons.Rounded.WaterDrop,
        imageRes = null,
        lightAccent = Color(0xFF1E6A78),
        lightContainer = Color(0xFFD6EEF2),
        darkAccent = Color(0xFF83CDD9),
        darkContainer = Color(0xFF16363D),
    ),
    IMMUNITY(
        id = "IMMUNITY",
        label = "Heart & Care",
        tagline = "Everyday resilience",
        icon = Icons.Rounded.Favorite,
        imageRes = null,
        lightAccent = Color(0xFF9E4452),
        lightContainer = Color(0xFFF7DFE3),
        darkAccent = Color(0xFFEEA1AD),
        darkContainer = Color(0xFF431E25),
    );

    companion object {
        fun fromId(id: String): HealthCategory =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NUTRITION
    }
}
