// core/utils/Extensions.kt
// Kotlin extension functions and utility helpers used throughout the app.

package com.vouch.app.core.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

// Check if the device currently has internet connectivity
fun Context.isOnline(): Boolean {
    val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

// Show a short toast message
fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

// Format seconds into a human-readable string: "1h 30m" or "45m"
fun Int.toReadableDuration(): String {
    val hours = TimeUnit.SECONDS.toHours(this.toLong())
    val minutes = TimeUnit.SECONDS.toMinutes(this.toLong()) % 60
    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        else -> "${minutes}m"
    }
}

// Format an ISO 8601 date string to a relative time: "2 hours ago", "just now"
fun String.toRelativeTime(): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val date = sdf.parse(this.substringBefore(".")) ?: return this
        val diff = System.currentTimeMillis() - date.time

        when {
            diff < 60_000 -> "just now"
            diff < 3_600_000 -> "${diff / 60_000}m ago"
            diff < 86_400_000 -> "${diff / 3_600_000}h ago"
            else -> "${diff / 86_400_000}d ago"
        }
    } catch (e: Exception) {
        this
    }
}

// Format seconds remaining until expiry
fun Long.toCountdown(): String {
    val diff = this - System.currentTimeMillis()
    if (diff <= 0) return "expired"
    val minutes = diff / 60_000
    val seconds = (diff % 60_000) / 1000
    return if (minutes > 0) "${minutes}m ${seconds}s" else "${seconds}s"
}

// Truncate a string to maxLength with "..." suffix
fun String.truncate(maxLength: Int = 100): String =
    if (length <= maxLength) this else take(maxLength - 3) + "..."

// Get initials from a display name (e.g., "John Doe" → "JD", "Alice" → "A")
fun String.initials(): String =
    split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifEmpty { "?" }
