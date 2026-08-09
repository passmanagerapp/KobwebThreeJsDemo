/**
 * External declaration for Three.js's GLTFLoader add-on.
 *
 * GLTFLoader lives in Three.js's "examples/jsm" subtree, not the main
 * "three" module, so it gets its own @file:JsModule annotation.
 *
 * GLTF (GL Transmission Format) / GLB (binary GLTF) is the standard
 * open format for 3D models on the web — like "JPEG for 3D".
 */
@file:JsModule("three/examples/jsm/loaders/GLTFLoader")
@file:JsNonModule

package com.example.bookshelf.threejs

import com.example.bookshelf.threejs.Scene
import org.w3c.xhr.ProgressEvent

external class GLTFLoader {
    fun load(
        url: String,
        onLoad: (gltf: GLTF) -> Unit,
        onProgress: ((event: ProgressEvent) -> Unit)? = definedExternally,
        onError: ((event: LoadError) -> Unit)? = definedExternally
    )
}

external interface GLTF {
    val scene: Scene
}

external interface LoadError {
    val message: String
}
