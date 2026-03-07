package com.vouch.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val VouchShapes = Shapes(
    small = RoundedCornerShape(8.dp),    // Chips, small buttons
    medium = RoundedCornerShape(16.dp),   // Cards, text fields
    large = RoundedCornerShape(24.dp),    // Large cards, dialogs
    extraLarge = RoundedCornerShape(32.dp) // Bottom sheets, big hero elements
)
