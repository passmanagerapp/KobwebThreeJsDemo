package com.example.bookshelf

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.core.App
import com.varabyte.kobweb.silk.SilkApp
import com.varabyte.kobweb.silk.components.layout.Surface
import com.varabyte.kobweb.silk.style.common.SmoothColorStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.vh

/**
 * The root @App composable — Kobweb calls this once and wraps every page with it.
 *
 * Kobweb's routing system injects the current page as [content].  Wrapping it
 * in [SilkApp] gives us Kobweb Silk's design system (theme, breakpoints, dark-mode
 * support) across the entire site without any extra wiring in each page.
 */
@App
@Composable
fun AppEntry(content: @Composable () -> Unit) {
    SilkApp {
        Surface(
            SmoothColorStyle.toModifier().minHeight(100.vh)
        ) {
            content()
        }
    }
}
