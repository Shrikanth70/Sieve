package com.sieve.declutter.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val SieveShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),     // sm: 4.dp
    small = RoundedCornerShape(8.dp),          // DEFAULT: 8.dp
    medium = RoundedCornerShape(12.dp),        // md: 12.dp
    large = RoundedCornerShape(16.dp),         // lg: 16.dp (Input fields)
    extraLarge = RoundedCornerShape(28.dp)     // Custom cards / xl: 28.dp
)

val CardShape = SieveShapes.extraLarge
val InputFieldShape = SieveShapes.large
val PillShape = RoundedCornerShape(50) // For chips and buttons
