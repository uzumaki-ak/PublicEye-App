// ui/components/AvatarRow.kt
// Displays a row of overlapping user avatars (like the reference UI shows friend icons).
// Used in leaderboard, friend lists, and request cards.

package com.vouch.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vouch.app.core.utils.initials

// Overlapping avatar stack — shows up to maxVisible avatars then "+N more"
@Composable
fun AvatarRow(
    users: List<Pair<String?, String>>, // Pair(avatarUrl, displayName)
    modifier: Modifier = Modifier,
    maxVisible: Int = 4,
    size: Dp = 36.dp
) {
    val visible = users.take(maxVisible)
    val overflow = users.size - visible.size

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        visible.forEachIndexed { index, (avatarUrl, name) ->
            Box(
                modifier = Modifier
                    .offset(x = (-12 * index).dp)  // Overlap each avatar
                    .size(size)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
            ) {
                UserAvatar(avatarUrl = avatarUrl, name = name, size = size)
            }
        }

        if (overflow > 0) {
            Box(
                modifier = Modifier
                    .offset(x = (-12 * visible.size).dp)
                    .size(size)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$overflow",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Single circular avatar — shows image if URL provided, initials otherwise
@Composable
fun UserAvatar(
    avatarUrl: String?,
    name: String,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val avatarColors = listOf(
        Color(0xFF5B5FEF), Color(0xFF22C5A0), Color(0xFFEFA945),
        Color(0xFFEF5B5B), Color(0xFF8B5FEF), Color(0xFF5FAEEF)
    )
    // Deterministic color based on name hash so same user always gets same color
    val bgColor = avatarColors[Math.abs(name.hashCode()) % avatarColors.size]

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = name.initials(),
                color = Color.White,
                fontSize = (size.value * 0.35f).sp
            )
        }
    }
}
