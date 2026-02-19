// ui/theme/Shape.kt
// Shape system — heavy rounding for the modern bento-card look seen in the reference UIs.

package com.vouch.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val VouchShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),   // Chips, badges
    small = RoundedCornerShape(12.dp),        // Input fields, small cards
    medium = RoundedCornerShape(16.dp),       // Standard cards, dialogs
    large = RoundedCornerShape(24.dp),        // Bottom sheets, large cards
    extraLarge = RoundedCornerShape(32.dp)    // Full-round buttons, FABs
)
