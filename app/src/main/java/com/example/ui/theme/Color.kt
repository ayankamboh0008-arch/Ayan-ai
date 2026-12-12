package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Brand Palette — Dark Navy, Clean White & Electric Purple Gradients
val NavyDeep = Color(0xFF0B1221)
val NavySurface = Color(0xFF111A2E)
val NavyCard = Color(0xFF17223B)
val NavyElevated = Color(0xFF1E2D4D)
val NavyBorder = Color(0xFF2B3D63)

val WhitePure = Color(0xFFFFFFFF)
val SlateSnow = Color(0xFFF8FAFC)
val SlateMist = Color(0xFFF1F5F9)
val SlateLine = Color(0xFFE2E8F0)
val SlateMuted = Color(0xFF64748B)
val SlateBody = Color(0xFF334155)
val SlateLightText = Color(0xFFCBD5E1)

val VioletPrimary = Color(0xFF7C3AED)
val VioletDark = Color(0xFF5B21B6)
val VioletLight = Color(0xFFEDE9FE)
val VioletGlow = Color(0xFFA78BFA)
val IndigoAccent = Color(0xFF4F46E5)
val CyanAccent = Color(0xFF06B6D4)

val EmeraldSuccess = Color(0xFF10B981)
val EmeraldSoft = Color(0xFFD1FAE5)
val AmberWarning = Color(0xFFF59E0B)
val AmberSoft = Color(0xFFFEF3C7)
val RoseError = Color(0xFFEF4444)
val RoseSoft = Color(0xFFFEE2E2)

val PurpleAccentGradient = Brush.linearGradient(
  colors = listOf(VioletPrimary, IndigoAccent)
)

val PurpleVibrantGradient = Brush.horizontalGradient(
  colors = listOf(VioletPrimary, Color(0xFF6366F1), CyanAccent)
)

val NavyHeaderGradient = Brush.verticalGradient(
  colors = listOf(NavyDeep, NavySurface)
)
