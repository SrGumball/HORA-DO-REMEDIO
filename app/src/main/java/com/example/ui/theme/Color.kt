package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Theme Palette (Calming Medical Teal & Warm Amber Accents)
val MedicalTealLight = Color(0xFF00796B)
val MedicalTealSecondaryLight = Color(0xFF004D40)
val SoftTealLight = Color(0xFFF1F5F9)
val AccentCoralLight = Color(0xFFD81B60)
val BackgroundSoftLight = Color(0xFFFFFFFF)
val SurfacePureLight = Color(0xFFF8FAFC)
val TextDark = Color(0xFF1F2937)
val TextMutedDark = Color(0xFF4B5563)

// Dark Theme Palette (Soothed Emerald & Deep Sage)
val MedicalTealDark = Color(0xFF4DB6AC)
val MedicalTealSecondaryDark = Color(0xFF80CBC4)
val SoftTealDark = Color(0xFF00332C)
val AccentCoralDark = Color(0xFFFF4081)
val BackgroundDeepDark = Color(0xFF0C1412)
val SurfaceCardDark = Color(0xFF14221F)
val TextLight = Color(0xFFF9FAFB)
val TextMutedLight = Color(0xFFD1D5DB)

// Category Colors for Medicine Identifiers
val CatRed = Color(0xFFEF4444)
val CatOrange = Color(0xFFF97316)
val CatYellow = Color(0xFFF59E0B)
val CatGreen = Color(0xFF10B981)
val CatBlue = Color(0xFF3B82F6)
val CatIndigo = Color(0xFF6366F1)
val CatPurple = Color(0xFF8B5CF6)
val CatPink = Color(0xFFEC4899)

fun safeParseColor(colorStr: String, defaultColor: Color = Color(0xFF00796B)): Color {
    if (colorStr.isBlank()) return defaultColor
    return try {
        val cleaned = colorStr.trim()
        if (cleaned.startsWith("0x") || cleaned.startsWith("0X")) {
            val hex = cleaned.substring(2)
            val value = hex.toLong(16)
            if (hex.length == 6) {
                Color(value or 0xFF000000)
            } else {
                Color(value)
            }
        } else if (cleaned.startsWith("#")) {
            val hex = cleaned.substring(1)
            val value = hex.toLong(16)
            if (hex.length == 6) {
                Color(value or 0xFF000000)
            } else {
                Color(value)
            }
        } else {
            val value = cleaned.toLong(16)
            if (cleaned.length == 6) {
                Color(value or 0xFF000000)
            } else {
                Color(value)
            }
        }
    } catch (e: Exception) {
        try {
            Color(android.graphics.Color.parseColor(colorStr))
        } catch (e2: Exception) {
            defaultColor
        }
    }
}

