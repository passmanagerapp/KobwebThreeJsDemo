/**
 * Kotlin/JS external declarations for the Three.js library.
 *
 * Kotlin/JS cannot call JavaScript APIs directly. We describe the JS types we
 * care about using `external` declarations, and the Kotlin compiler generates
 * the correct interop code at compile time.
 *
 * The `@file:JsModule` annotation tells the compiler these declarations live
 * inside the "three" npm package, so no manual `require()` calls are needed.
 */
@file:JsModule("three")
@file:JsNonModule

package com.example.bookshelf.threejs

// ---------------------------------------------------------------------------
// Core scene graph
// ---------------------------------------------------------------------------

/** The root container that holds every object in the 3D world. */
external class Scene {
    val children: Array<Object3D>
    fun add(obj: Any)
    fun remove(obj: Object3D)
    fun getObjectByName(name: String): Object3D?
}

/**
 * A perspective (realistic) camera.
 * @param fov  Field of view in degrees.
 * @param aspect Canvas width / height.
 * @param near Closest visible distance.
 * @param far  Farthest visible distance.
 */
external class PerspectiveCamera(fov: Double, aspect: Double, near: Double, far: Double) {
    var position: dynamic
    fun length(): Double
}

/** The base class for anything that can be placed in a scene. */
open external class Object3D {
    val scale: Vector3
    val position: Vector3
    var name: String
    var material: Material
    val children: Array<Object3D>
    val parent: Object3D
    fun traverse(callback: (child: Any) -> Unit)
    fun removeFromParent()
    fun remove(obj: Object3D)
    fun add(obj: Object3D)
}

// ---------------------------------------------------------------------------
// Materials & textures
// ---------------------------------------------------------------------------

external interface Material {
    val type: String
    val name: String
    var needsUpdate: Boolean
}

/**
 * A physically-based material that supports real-world texture maps and
 * color tinting. The `wood_white` and `wood_brown` meshes in our model use
 * this material type.
 */
external interface MeshPhysicalMaterial : Material {
    var color: Color
    var map: Texture?
}

/** Represents a loaded image/texture that can be applied to a material. */
external class Texture {
    var id: Int
}

/** A Three.js Color object — can be set by hex int, CSS string, or RGB. */
open external class Color {
    fun set(color: Color): Color
    fun set(color: Int): Color
    fun set(color: String): Color
    fun set(r: Double, g: Double, b: Double): Color
    fun getHex(): Int
}

// ---------------------------------------------------------------------------
// Lights
// ---------------------------------------------------------------------------

/** Soft uniform light that illuminates all surfaces equally (no direction). */
external class AmbientLight(color: Int, intensity: Double = definedExternally)

/**
 * A directional light — like sunlight, all rays are parallel.
 * Position the light to create natural-looking shadows and highlights.
 */
external class DirectionalLight(color: Int, intensity: Double = definedExternally) {
    var position: dynamic
}

// ---------------------------------------------------------------------------
// Renderer
// ---------------------------------------------------------------------------

external interface WebGLRendererOptions {
    var antialias: Boolean
    var alpha: Boolean
    var precision: String
    var preserveDrawingBuffer: Boolean
}

/**
 * The WebGL renderer. It writes pixels into its `domElement` (a `<canvas>`)
 * which we manually append to the DOM inside a target `<div>`.
 */
external class WebGLRenderer(options: WebGLRendererOptions = definedExternally) {
    fun setSize(width: Int, height: Int)
    val domElement: dynamic
    fun setPixelRatio(ratio: Double)
    var outputColorSpace: String
    var toneMapping: Int
    var toneMappingExposure: Double
    fun setClearColor(color: Int, alpha: Double = definedExternally)
    fun render(scene: Scene, camera: PerspectiveCamera)
}

// ---------------------------------------------------------------------------
// Mouse / raycasting (picking objects by click)
// ---------------------------------------------------------------------------

external class Vector2 {
    var x: Double
    var y: Double
}

external class Vector3 {
    var x: Double
    var y: Double
    var z: Double
    fun set(x: Double, y: Double, z: Double): Vector3
    fun length(): Double
}

external interface Intersection {
    val distance: Double
    val `object`: Object3D
}

/**
 * A Raycaster casts an invisible ray from the camera through the mouse
 * position. Any mesh that the ray hits is "intersected" — this is how
 * Three.js implements 3D click detection.
 */
external class Raycaster {
    fun setFromCamera(coords: Vector2, camera: PerspectiveCamera)
    fun intersectObjects(objects: Array<dynamic>, recursive: Boolean = definedExternally): Array<Intersection>
}

// ---------------------------------------------------------------------------
// Geometry helpers
// ---------------------------------------------------------------------------

/** An axis-aligned bounding box — used to measure the model's size. */
external class Box3 {
    var min: Vector3
    var max: Vector3
    fun setFromObject(obj: dynamic): Box3
    fun getCenter(target: Vector3): Vector3
    fun getSize(target: Vector3): Vector3
}
