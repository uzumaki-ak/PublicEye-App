// ui/theme/Color.kt
// Vouch color palette — calm, modern, non-flashy.
// Inspired by the reference UIs: soft whites, deep charcoal, muted accent.
// Primary accent: a calm indigo-violet. Secondary: warm slate.

package com.vouch.app.ui.theme

import androidx.compose.ui.graphics.Color

// ─── Brand Colors ─────────────────────────────────────────────────────────────
val VouchPrimary = Color(0xFF5B5FEF)        // Calm indigo — primary actions
val VouchPrimaryLight = Color(0xFF8B8FF7)   // Lighter indigo — hover states
val VouchPrimaryDark = Color(0xFF3A3ECC)    // Deeper indigo — pressed states

val VouchSecondary = Color(0xFF22C5A0)      // Teal-green — success, approved states
val VouchError = Color(0xFFEF5B5B)          // Soft red — denied, errors
val VouchWarning = Color(0xFFEFA945)        // Amber — approaching limit warning

// ─── Neutral Backgrounds ──────────────────────────────────────────────────────
val VouchBackground = Color(0xFFF7F7FB)     // Off-white background
val VouchSurface = Color(0xFFFFFFFF)        // Pure white cards
val VouchSurfaceVariant = Color(0xFFF0F0F7) // Light grey cards (bento boxes)

// ─── Text Colors ──────────────────────────────────────────────────────────────
val VouchOnBackground = Color(0xFF1A1A2E)   // Deep navy-black text
val VouchOnSurface = Color(0xFF2D2D44)      // Slightly lighter for body text
val VouchOnSurfaceMuted = Color(0xFF8B8BA0) // Muted grey for secondary labels

// ─── Dark Theme ───────────────────────────────────────────────────────────────
val VouchDarkBackground = Color(0xFF0F0F1A)  // Very dark navy background
val VouchDarkSurface = Color(0xFF1A1A2E)    // Dark card surface
val VouchDarkSurfaceVariant = Color(0xFF252540) // Slightly lighter dark card
val VouchDarkOnBackground = Color(0xFFF0F0FF)   // Near-white text on dark

// ─── Gamification / Status Colors ────────────────────────────────────────────
val VouchGold = Color(0xFFFFD700)           // Streak gold
val VouchSilver = Color(0xFFC0C0C0)         // Rank silver
val VouchBronze = Color(0xFFCD7F32)         // Rank bronze
val VouchLockRed = Color(0xFFFF4757)        // Block screen accent
