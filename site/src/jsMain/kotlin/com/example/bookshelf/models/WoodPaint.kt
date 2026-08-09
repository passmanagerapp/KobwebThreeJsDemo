package com.example.bookshelf.models

import org.jetbrains.compose.web.css.CSSColorValue

/**
 * Represents a two-tone wood color option.
 *
 * The bookshelf model has two named mesh groups:
 *   - "wood_white" — the exterior panels
 *   - "wood_brown" — the interior/back panels
 *
 * Each [WoodPaint] maps to a pair of hex colors for those two parts, plus
 * the Etsy variation ID used to open the correct product listing.
 */
data class WoodPaint(
    val name: String,
    val exteriorColor: CSSColorValue,
    val interiorColor: CSSColorValue,
    val etsyVariationId: Long
)
