package com.example.bookshelf.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.bookshelf.components.WoodColorSwatch
import com.example.bookshelf.models.WoodPaint
import com.example.bookshelf.threejs.Color
import com.example.bookshelf.threejs.MeshPhysicalMaterial
import com.example.bookshelf.threejs.Scene
import com.example.bookshelf.threejs.Texture
import com.example.bookshelf.threejs.setupBookshelfModel
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxSize
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.onClick
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.styleModifier
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.css
import com.varabyte.kobweb.silk.theme.breakpoint.rememberBreakpoint
import kotlinx.browser.window
import org.jetbrains.compose.web.css.Color
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div

// ---------------------------------------------------------------------------
// Color palette — each entry maps to an Etsy variation so the order button
// opens the right product page automatically.
// ---------------------------------------------------------------------------
private val WOOD_PAINTS = listOf(
    WoodPaint("Oak / White",      Color("#aa7c4f"), Color("#d7d6c8"), etsyVariationId = 5011440445),
    WoodPaint("Honey Walnut",     Color("#c08951"), Color("#614e40"), etsyVariationId = 4970719470),
    WoodPaint("Maun Beech",       Color("#8d372d"), Color("#c8ab7b"), etsyVariationId = 4970719472),
    WoodPaint("White / White",    Color("#d7d6c8"), Color("#d7d6c8"), etsyVariationId = 4970719474),
    WoodPaint("Walnut / Walnut",  Color("#c17d50"), Color("#614e40"), etsyVariationId = 4970719476),
)

private const val ETSY_BASE_URL = "https://ahrarwood.etsy.com/listing/1821311646?variation1="

// ---------------------------------------------------------------------------
// Page
// ---------------------------------------------------------------------------

/**
 * The single page of this demo.
 *
 * ## How Kobweb routing works
 * The file lives at `pages/Index.kt` → Kobweb maps it to the `/` route.
 * Any file at `pages/About.kt` would become `/about`, and so on — no manual
 * route registration needed.
 *
 * ## Compose state + Three.js
 * Compose state ([remember] + [mutableStateOf]) drives the UI layer.
 * [LaunchedEffect] bridges into Three.js once and returns the live [Scene].
 * When the user clicks a color swatch, we cast the scene's named mesh to
 * [MeshPhysicalMaterial] and call `.color.set(hex)` — Three.js picks up the
 * change on the next animation frame.  No re-render of the Compose tree needed.
 */
@Page
@Composable
fun IndexPage() {
    val breakpoint = rememberBreakpoint()
    val isMobile = breakpoint < Breakpoint.MD

    // --- Compose state ---
    val scene = remember { mutableStateOf<Scene?>(null) }
    val selectedColorIndex = remember { mutableStateOf(0) }

    // Original textures — saved once so we can restore them (Oak/White option)
    val origExteriorTexture = remember { mutableStateOf<Texture?>(null) }
    val origInteriorTexture = remember { mutableStateOf<Texture?>(null) }

    val viewerWidth  = if (isMobile) 360.0 else 900.0
    val viewerHeight = if (isMobile) 220.0 else 560.0

    // --- Layout ---
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ---- Header -------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.px)
                .backgroundColor(Color("#222222"))
                .padding(leftRight = if (isMobile) 16.px else 48.px),
            contentAlignment = Alignment.CenterStart
        ) {
            SpanText(
                text = "3D Beech-Pine Bookshelf",
                modifier = Modifier
                    .color(Colors.White)
                    .fontSize(if (isMobile) 18.px else 24.px)
                    .fontWeight(FontWeight.Bold)
            )
        }

        // ---- Main content area --------------------------------------------
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Color picker — floated to the left on desktop, top on mobile
            Column(
                modifier = Modifier
                    .align(
                        if (isMobile) Alignment.TopCenter
                        else Alignment.CenterStart
                    )
                    .margin(
                        top  = if (isMobile) 12.px else 0.px,
                        left = if (isMobile) 0.px  else 24.px
                    )
                    .padding(16.px),
                verticalArrangement = Arrangement.spacedBy(8.px)
            ) {
                SpanText(
                    text = "Material",
                    modifier = Modifier
                        .fontSize(12.px)
                        .color(Color("#888888"))
                        .fontWeight(FontWeight.Bold)
                        .styleModifier { property("text-transform", "uppercase") }
                        .styleModifier { property("letter-spacing", "0.08em") }
                )
                SpanText(
                    text = "Beech-Pine",
                    modifier = Modifier
                        .fontSize(if (isMobile) 14.px else 16.px)
                        .fontWeight(FontWeight.Bold)
                )

                SpanText(
                    text = "Interior / Exterior",
                    modifier = Modifier
                        .fontSize(12.px)
                        .color(Color("#888888"))
                        .margin(top = 8.px)
                )

                // Five dual-tone swatches
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WOOD_PAINTS.forEachIndexed { idx, paint ->
                        WoodColorSwatch(
                            paint = paint,
                            index = idx,
                            selectedIndex = selectedColorIndex.value,
                            size = if (isMobile) 32 else 40,
                            onClick = { clickedIdx ->
                                val s = scene.value ?: return@WoodColorSwatch
                                selectedColorIndex.value = clickedIdx

                                val matExt = s.getObjectByName("wood_white")
                                    ?.material as? MeshPhysicalMaterial ?: return@WoodColorSwatch
                                val matInt = s.getObjectByName("wood_brown")
                                    ?.material as? MeshPhysicalMaterial ?: return@WoodColorSwatch

                                // Capture original textures on first change
                                if (origExteriorTexture.value == null) {
                                    origExteriorTexture.value = matExt.map
                                    origInteriorTexture.value = matInt.map
                                }

                                when (clickedIdx) {
                                    // Oak / White — restore original wood texture
                                    0 -> {
                                        matExt.map = origExteriorTexture.value
                                        matExt.color = Color()
                                        matExt.needsUpdate = true
                                        matInt.map = origInteriorTexture.value
                                        matInt.color = Color()
                                        matInt.needsUpdate = true
                                    }
                                    // Honey Walnut
                                    1 -> {
                                        matExt.map = origExteriorTexture.value
                                        matExt.color.set(0x614e40)
                                        matExt.needsUpdate = true
                                        matInt.map = origInteriorTexture.value
                                        matInt.color.set(0xc08951)
                                        matInt.needsUpdate = true
                                    }
                                    // Maun Beech
                                    2 -> {
                                        matExt.map = origExteriorTexture.value
                                        matExt.color.set(0xb65c53)
                                        matExt.needsUpdate = true
                                        matInt.map = origInteriorTexture.value
                                        matInt.color.set(0xb65c53)
                                        matInt.needsUpdate = true
                                    }
                                    // White / White
                                    3 -> {
                                        matExt.map = null
                                        matExt.color.set(0xd7d6c8)
                                        matExt.needsUpdate = true
                                        matInt.map = null
                                        matInt.color.set(0xd7d6c8)
                                        matInt.needsUpdate = true
                                    }
                                    // Walnut / Walnut
                                    4 -> {
                                        matExt.map = origExteriorTexture.value
                                        matExt.color.set(0x614e40)
                                        matExt.needsUpdate = true
                                        matInt.map = origInteriorTexture.value
                                        matInt.color.set(0xc17d50)
                                        matInt.needsUpdate = true
                                    }
                                }
                            }
                        )
                    }
                }

                // Selected color name label
                SpanText(
                    text = WOOD_PAINTS[selectedColorIndex.value].name,
                    modifier = Modifier
                        .fontSize(12.px)
                        .color(Color("#555555"))
                        .margin(top = 4.px)
                )
            }

            // 3D viewer
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Div(attrs = {
                    id("bookshelf-container")
                    style {
                        property("overflow", "hidden")
                        property("position", "relative")
                    }
                }) {
                    // LaunchedEffect runs once when this composable first enters
                    // the composition. It calls into Three.js and stores the
                    // returned Scene reference in Compose state so the color
                    // picker callbacks above can mutate it.
                    LaunchedEffect(Unit) {
                        scene.value = setupBookshelfModel(
                            containerId = "bookshelf-container",
                            width = viewerWidth,
                            height = viewerHeight
                        )
                    }
                }
            }

            // Order button
            Box(
                modifier = Modifier
                    .align(
                        if (isMobile) Alignment.BottomCenter
                        else Alignment.BottomEnd
                    )
                    .margin(
                        bottom = if (isMobile) 16.px else 40.px,
                        right  = if (isMobile) 0.px  else 40.px
                    )
                    .backgroundColor(Color("#ead8b4"))
                    .borderRadius(25.px)
                    .padding(topBottom = 12.px, leftRight = 28.px)
                    .cursor(Cursor.Pointer)
                    .onClick {
                        val varId = WOOD_PAINTS[selectedColorIndex.value].etsyVariationId
                        window.open("$ETSY_BASE_URL$varId", target = "_blank")
                    }
                    .styleModifier {
                        property("transition", "opacity 0.15s ease, transform 0.15s ease")
                    }
            ) {
                SpanText(
                    text = "Order on Etsy →",
                    modifier = Modifier
                        .fontWeight(FontWeight.Bold)
                        .fontSize(if (isMobile) 14.px else 16.px)
                        .color(Color("#333333"))
                        .styleModifier { property("user-select", "none") }
                )
            }
        }
    }
}
