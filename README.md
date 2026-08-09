# Kobweb 3D Bookshelf Demo

An interactive 3D product configurator built entirely in **Kotlin** — no JavaScript written by hand.

Live demo: [ahrarwood.com/create-miniature-bookshelf](https://ahrarwood.com/create-miniature-bookshelf) (select the Beech-Pine option)

![demo screenshot placeholder](docs/screenshot.png)

---

## What this project demonstrates

| Technology | Role in this project |
|------------|----------------------|
| **Kobweb** | Full-stack Kotlin web framework — routing, build tooling, Gradle plugin |
| **Jetpack Compose (Web)** | Declarative UI: layouts, state management, reactive re-renders |
| **Three.js** | WebGL 3D rendering — loaded as an npm dependency, called from Kotlin via `external` declarations |

The key idea: **Compose manages state and HTML structure; Three.js owns the WebGL canvas.** The two worlds share a single `Scene` reference — when a user clicks a color swatch, Compose state updates (re-renders the swatch border), and we also call `scene.getObjectByName("wood_white").material.color.set(hex)` directly into Three.js. No re-render of the 3D canvas needed.

---

## Tech stack at a glance

```
Kotlin 2.1 / Kotlin Multiplatform
├── JS target  (the entire frontend)
│   ├── Kobweb 0.20   — routing, @Page, @App, Silk design system
│   ├── Compose HTML  — @Composable layouts compiled to DOM operations
│   └── Three.js 0.172 (npm) — WebGL renderer, GLTF loader, OrbitControls
└── No JVM server — exported as a static site (pure JS + HTML)
```

---

## Project structure

```
site/src/jsMain/kotlin/com/example/bookshelf/
│
├── AppEntry.kt              # @App root — wraps every page in SilkApp
│
├── pages/
│   └── Index.kt             # The page at route "/" — all UI logic lives here
│
├── components/
│   └── WoodColorPicker.kt   # @Composable swatch — CSS gradient + hover effect
│
├── models/
│   └── WoodPaint.kt         # Data class: name, exterior color, interior color, Etsy ID
│
└── threejs/
    ├── ThreeJsExternals.kt  # `external` declarations for Scene, Camera, Renderer…
    ├── GltfLoader.kt        # GLTFLoader external (lives in three/examples/jsm)
    ├── OrbitControls.kt     # OrbitControls external
    └── BookshelfModel.kt    # Bootstraps the Three.js scene & animation loop
```

---

## How Kobweb routing works

Kobweb uses **file-based routing** — no route registration:

```
pages/Index.kt   →  /
pages/About.kt   →  /about
pages/foo/Bar.kt →  /foo/bar
```

Each file contains one `@Page @Composable fun` annotated function. Kobweb's Gradle plugin scans for them at build time and generates the router automatically.

---

## How Compose state connects to Three.js

```kotlin
// In Index.kt

// 1. Compose state — changing this triggers a Compose re-render (swatch border)
val selectedColorIndex = remember { mutableStateOf(0) }

// 2. Three.js scene reference — stored in state but NOT observed by Compose
val scene = remember { mutableStateOf<Scene?>(null) }

// 3. LaunchedEffect runs once → bootstraps Three.js, returns the Scene
LaunchedEffect(Unit) {
    scene.value = setupBookshelfModel("bookshelf-container", width, height)
}

// 4. Color swatch click: update Compose state AND mutate Three.js material
WoodColorSwatch(
    selectedIndex = selectedColorIndex.value,
    onClick = { idx ->
        selectedColorIndex.value = idx           // triggers Compose re-render

        val mat = scene.value
            ?.getObjectByName("wood_white")
            ?.material as? MeshPhysicalMaterial
        mat?.color?.set(0x614e40)                // mutates Three.js directly
        mat?.needsUpdate = true                  // Three.js picks it up next frame
    }
)
```

---

## How Three.js is called from Kotlin

Kotlin/JS cannot call JavaScript APIs out of the box — you describe them with `external` declarations and the compiler generates the correct interop:

```kotlin
// threejs/ThreeJsExternals.kt

@file:JsModule("three")   // tells the compiler: import from the "three" npm package
@file:JsNonModule

external class Scene {
    fun add(obj: Any)
    fun getObjectByName(name: String): Object3D?
}

external interface MeshPhysicalMaterial : Material {
    var color: Color
    var map: Texture?
}
```

No JavaScript files needed — the Kotlin compiler and webpack bundle everything together.

---

## Getting started

### Prerequisites

- **JDK 17+**
- **Kobweb CLI** (optional but recommended) — install via [kobweb.varabyte.com](https://kobweb.varabyte.com)

### Getting the 3D model

The `.glb` file is too large for git. Download it from the live site or use your own:

```bash
# Using wget
wget https://ahrarwood.com/raw/bookshelf2.glb \
     -O site/src/jsMain/resources/public/raw/bookshelf2.glb

# Or curl
curl -L https://ahrarwood.com/raw/bookshelf2.glb \
     -o site/src/jsMain/resources/public/raw/bookshelf2.glb
```

> You can also substitute any GLTF/GLB model — the viewer is generic.  
> Just make sure the exterior mesh is named `wood_white` and the interior mesh `wood_brown` if you want the color picker to work, or adapt the mesh names in `BookshelfModel.kt`.

### Running locally

```bash
# With Kobweb CLI
kobweb run

# Without Kobweb CLI (Gradle only)
./gradlew -t kobweb:run
```

Then open [http://localhost:8080](http://localhost:8080).

### Exporting a static site

```bash
kobweb export --layout static

# or
./gradlew kobweb:export
```

The output lands in `.kobweb/site/` and can be deployed to any static host (Netlify, Vercel, GitHub Pages, Railway, etc.).

---

## Key concepts to explore further

### Kobweb
- [kobweb.varabyte.com](https://kobweb.varabyte.com) — official docs & tutorials
- Silk design system: responsive breakpoints, dark mode, CSS-in-Kotlin style sheets
- `@InitSilk` — hook for registering custom CSS variables and palettes

### Compose for Web
- [Compose HTML docs](https://github.com/JetBrains/compose-multiplatform#compose-html) — the `@Composable` / `remember` / `LaunchedEffect` model
- State hoisting — why `scene` is declared in `IndexPage` and passed down as a lambda

### Three.js
- [threejs.org](https://threejs.org) — official docs and examples
- GLTF format: [gltf.report](https://gltf.report) to inspect/optimize `.glb` files
- `MeshPhysicalMaterial` — PBR material that reacts to the scene lights

---

## Credits

3D model and product by **AhrarWood** — handcrafted beech-pine bookshelves.  
Visit the shop: [ahrarwood.etsy.com](https://ahrarwood.etsy.com)
