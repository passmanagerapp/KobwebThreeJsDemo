package com.example.bookshelf.threejs

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bootstraps a Three.js scene inside [containerId] and loads the bookshelf GLB.
 *
 * This function is the bridge between Kotlin/Compose state and the Three.js
 * imperative world.  It is called once inside a [androidx.compose.runtime.LaunchedEffect]
 * so Three.js owns its own render loop while Compose manages state above it.
 *
 * @param containerId  The HTML element ID of the `<div>` that receives the canvas.
 * @param width        Canvas width in pixels.
 * @param height       Canvas height in pixels.
 * @return The live [Scene] so the caller can look up meshes by name for color changes.
 */
fun setupBookshelfModel(
    containerId: String,
    width: Double,
    height: Double
): Scene {
    val scene = Scene()

    // -----------------------------------------------------------------------
    // Loading overlay (pure DOM — built before Three.js is involved)
    // -----------------------------------------------------------------------
    val loadingDiv = buildLoadingOverlay(containerId)
    document.getElementById(containerId)?.appendChild(loadingDiv)

    val removeLoading = {
        document.getElementById(loadingDiv.id)?.let { it.parentElement?.removeChild(it) }
    }

    window.onbeforeunload = { removeLoading(); null }

    // -----------------------------------------------------------------------
    // Camera
    // -----------------------------------------------------------------------
    val camera = PerspectiveCamera(
        fov = 75.0,
        aspect = width / height,
        near = 0.1,
        far = 1000.0
    )
    camera.position.z = 10

    // -----------------------------------------------------------------------
    // Lights — multiple angles so every surface is well-lit
    // -----------------------------------------------------------------------
    scene.add(AmbientLight(0xffffff, 2.0))

    DirectionalLight(0xffffff, 4.0).also {
        it.position.set(5, 10, 7.5); scene.add(it)
    }
    DirectionalLight(0xffffff, 3.0).also {
        it.position.set(-5, 0, -10); scene.add(it)
    }
    DirectionalLight(0xffffff, 2.5).also {
        it.position.set(0, 15, 0); scene.add(it)
    }
    DirectionalLight(0xffffff, 2.0).also {
        it.position.set(15, 0, 0); scene.add(it)
    }
    DirectionalLight(0xffffff, 2.0).also {
        it.position.set(-15, 0, 0); scene.add(it)
    }

    // -----------------------------------------------------------------------
    // Renderer — transparent background so the page CSS shows through
    // -----------------------------------------------------------------------
    val rendererOptions = js("{}").unsafeCast<WebGLRendererOptions>().apply {
        antialias = true
        alpha = true
        precision = "highp"
        preserveDrawingBuffer = true
    }
    val renderer = WebGLRenderer(rendererOptions)
    renderer.setClearColor(0x000000, 0.0)
    renderer.setPixelRatio(window.devicePixelRatio)
    renderer.setSize(width.toInt(), height.toInt())
    renderer.outputColorSpace = "srgb"
    renderer.toneMapping = 4          // ACESFilmicToneMapping
    renderer.toneMappingExposure = 1.2
    document.getElementById(containerId)?.appendChild(renderer.domElement)

    // -----------------------------------------------------------------------
    // OrbitControls — drag/zoom/pan with mouse or touch
    // -----------------------------------------------------------------------
    val controls = OrbitControls(camera, renderer.domElement)

    // Start the render loop immediately so the canvas is active before the model loads.
    startRenderLoop(renderer, scene, camera, controls)

    // -----------------------------------------------------------------------
    // Load the GLB model from /public/raw/bookshelf2.glb
    // -----------------------------------------------------------------------
    val loader = GLTFLoader()
    loader.load(
        url = "/raw/bookshelf2.glb",
        onLoad = { gltf ->
            removeLoading()

            // Auto-scale: measure the model's bounding box, then scale it to
            // fill ~80 % of the camera's view frustum regardless of original size.
            val box = Box3().setFromObject(gltf.scene)
            val center = box.getCenter(Vector3())
            val size = box.getSize(Vector3())
            val maxDim = maxOf(size.x, size.y, size.z)
            val scale = 8.0 / maxDim

            gltf.scene.asDynamic().position.x = -center.x * scale
            gltf.scene.asDynamic().position.y = -center.y * scale
            gltf.scene.asDynamic().position.z = -center.z * scale
            gltf.scene.asDynamic().scale.set(scale, scale, scale)

            scene.add(gltf.scene)
        },
        onProgress = { event ->
            // Update the circular SVG progress indicator
            val pct = (event.loaded.toDouble() / event.total.toDouble() * 100)
                .toInt().coerceAtMost(100)
            val dashOffset = 251.2 * (1 - pct / 100.0)
            document.getElementById("loading-circle-$containerId")
                ?.setAttribute("stroke-dashoffset", dashOffset.toString())
        },
        onError = { err ->
            loadingDiv.textContent = "Failed to load model: ${err.message}"
        }
    )

    return scene
}

// ---------------------------------------------------------------------------
// Animation loop
// ---------------------------------------------------------------------------

/**
 * Starts Three.js's animation loop.
 *
 * The model auto-rotates until the user touches OrbitControls.  After 5 s of
 * inactivity the rotation resumes — a small UX touch that keeps the product
 * looking alive.
 */
private fun startRenderLoop(
    renderer: WebGLRenderer,
    scene: Scene,
    camera: PerspectiveCamera,
    controls: OrbitControls
) {
    var autoRotate = true
    var angle = atan2(camera.position.z as Double, camera.position.x as Double)
    var restartTimeout: Int? = null
    val radius = camera.position.asDynamic().length() as Double

    fun animate() {
        window.requestAnimationFrame { animate() }
        if (autoRotate) {
            angle += 0.001
            camera.position.x = radius * cos(angle)
            camera.position.z = radius * sin(angle)
            camera.asDynamic().lookAt(scene.asDynamic().position)
        }
        controls.update()
        renderer.render(scene, camera)
    }

    controls.asDynamic().addEventListener("start", {
        autoRotate = false
        restartTimeout?.let { window.clearTimeout(it) }
    })
    controls.asDynamic().addEventListener("end", {
        restartTimeout = window.setTimeout({ autoRotate = true }, 5000)
    })

    animate()
}

// ---------------------------------------------------------------------------
// DOM helpers for the loading overlay
// ---------------------------------------------------------------------------

private fun buildLoadingOverlay(containerId: String): Element {
    val div = document.createElement("div")
    div.id = "loading-container-$containerId"
    div.setAttribute(
        "style", """
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 10px;
    """.trimIndent()
    )
    div.appendChild(buildProgressSvg(containerId))
    div.appendChild(buildLoadingText(containerId))
    return div
}

private fun buildProgressSvg(containerId: String): Element {
    val svgNS = "http://www.w3.org/2000/svg"
    val svg = document.createElementNS(svgNS, "svg").also {
        it.setAttribute("width", "60")
        it.setAttribute("height", "60")
        it.setAttribute("viewBox", "0 0 100 100")
    }
    document.createElementNS(svgNS, "circle").also {
        it.setAttribute("cx", "50"); it.setAttribute("cy", "50"); it.setAttribute("r", "40")
        it.setAttribute("stroke", "#ddd"); it.setAttribute("stroke-width", "8")
        it.setAttribute("fill", "none")
        svg.appendChild(it)
    }
    document.createElementNS(svgNS, "circle").also {
        it.id = "loading-circle-$containerId"
        it.setAttribute("cx", "50"); it.setAttribute("cy", "50"); it.setAttribute("r", "40")
        it.setAttribute("stroke", "#3498db"); it.setAttribute("stroke-width", "8")
        it.setAttribute("fill", "none")
        it.setAttribute("stroke-dasharray", "251.2")
        it.setAttribute("stroke-dashoffset", "251.2")
        it.setAttribute("stroke-linecap", "round")
        it.setAttribute("transform", "rotate(-90 50 50)")
        it.setAttribute("style", "transition: stroke-dashoffset 0.35s cubic-bezier(0.4,0,0.2,1);")
        svg.appendChild(it)
    }
    return svg
}

private fun buildLoadingText(containerId: String): Element {
    return document.createElement("div").also {
        it.id = "loading-text-$containerId"
        it.textContent = "Loading…"
        it.setAttribute(
            "style", """
            font-size: 14px;
            color: #3498db;
            font-weight: bold;
            font-family: sans-serif;
        """.trimIndent()
        )
    }
}
