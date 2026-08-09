/**
 * External declaration for Three.js's OrbitControls add-on.
 *
 * OrbitControls adds mouse/touch interaction to the camera:
 * - Left drag  → orbit around target
 * - Right drag → pan
 * - Scroll     → zoom in/out
 */
@file:JsModule("three/examples/jsm/controls/OrbitControls")
@file:JsNonModule

package com.example.bookshelf.threejs

@JsName("OrbitControls")
external class OrbitControls(camera: PerspectiveCamera, domElement: dynamic) {
    fun update()
}
