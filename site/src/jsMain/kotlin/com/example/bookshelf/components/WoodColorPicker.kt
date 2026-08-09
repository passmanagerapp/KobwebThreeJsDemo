package com.example.bookshelf.components

import androidx.compose.runtime.Composable
import com.example.bookshelf.models.WoodPaint
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.onClick
import com.varabyte.kobweb.compose.ui.modifiers.onMouseLeave
import com.varabyte.kobweb.compose.ui.modifiers.onMouseOver
import com.varabyte.kobweb.compose.ui.modifiers.title
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.ui.styleModifier
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.px
import org.w3c.dom.HTMLElement

/**
 * A square color swatch that shows two wood tones side by side using a CSS
 * linear-gradient (left half = exterior, right half = interior).
 *
 * ---
 * **Why Compose for UI + Three.js for 3D?**
 *
 * Kobweb lets you write the entire HTML/CSS layer in Kotlin with Compose's
 * declarative, reactive model — the same mental model as Android/Desktop Compose.
 * Three.js takes over for the GPU-accelerated canvas.  The two worlds stay in sync
 * through Compose `State`: when [selectedIndex] changes, Compose re-renders this
 * swatch (showing the selection border), while the caller also mutates the Three.js
 * material directly.
 *
 * @param paint         The color pair to render.
 * @param index         This swatch's position in the list.
 * @param selectedIndex The currently selected swatch index — drives the border highlight.
 * @param onClick       Callback with the clicked index.
 * @param size          Swatch size in px (default 40 for desktop, pass 32 for mobile).
 */
@Composable
fun WoodColorSwatch(
    paint: WoodPaint,
    index: Int,
    selectedIndex: Int,
    onClick: (index: Int) -> Unit,
    size: Int = 40
) {
    val isSelected = index == selectedIndex
    Box(
        modifier = Modifier
            .cursor(Cursor.Pointer)
            .borderRadius(5.px)
            .margin(left = 8.px)
            // CSS gradient: left half = exterior color, right half = interior color
            .styleModifier {
                property(
                    "background",
                    "linear-gradient(to right, ${paint.exteriorColor} 50%, ${paint.interiorColor} 50%)"
                )
                property("width", "${size}px")
                property("height", "${size}px")
            }
            .border(
                width = if (isSelected) 2.px else 1.px,
                style = LineStyle.Solid,
                color = if (isSelected) Colors.Black else Colors.Transparent
            )
            .title(paint.name)
            .onClick { onClick(index) }
            .onMouseOver {
                (it.target as? HTMLElement)?.style?.apply {
                    transform = "scale(1.08)"
                    boxShadow = "0 4px 12px rgba(0,0,0,0.18)"
                    transition = "transform 0.15s ease, box-shadow 0.15s ease"
                }
            }
            .onMouseLeave {
                (it.target as? HTMLElement)?.style?.apply {
                    transform = "scale(1.0)"
                    boxShadow = "0 2px 6px rgba(0,0,0,0.10)"
                }
            }
    )
}
