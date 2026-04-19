# Tech Stack Decisions

## 1. CameraX vs Camera2

### Decision
Use **CameraX as the application shell** and **Camera2 selectively for low-level control and metadata-sensitive paths**.

### Why
- CameraX gives easier lifecycle, preview, use case binding, and general Android compatibility.
- Camera2 is still necessary where you need deeper control over:
  - burst behavior
  - exposure and sensor metadata
  - RAW capture detail
  - advanced request/result handling

### Rule
Do not frame this as choosing one or the other.
The product shell is CameraX.
The imaging core must remain Camera2-aware.

## 2. RAW-first vs YUV-first MVP

### Decision
Ship a **dual-path architecture**, but implement the first MVP around **YUV-first burst processing with RAW-capable hooks**.

### Why
- RAW access quality and performance vary badly across devices.
- YUV is more portable and easier to stand up for first visible gains.
- A clean YUV burst pipeline gives useful product validation sooner.
- RAW-first can become the premium path on capable devices in v2.

### Rule
The pipeline interfaces must not assume one format forever.
Design common frame abstractions.

## 3. Halide vs straight C++ kernels

### Decision
Architect for **Halide-ready kernels**, but start with **plain C++/NDK implementations** where speed of development matters most.

### Why
- Halide is excellent for image pipelines and future optimization.
- Straight C++ is easier for early debugging and broader contributor understanding.
- Port the hottest stable kernels to Halide after correctness is proven.

### Rule
Do not prematurely Halide-ify everything.
Get correct output first.

## 4. OpenCV vs custom CV code

### Decision
Use **OpenCV tactically**, not as the entire engine.

### Good uses
- prototyping alignment methods
- ECC / feature detection baselines
- debug visualizations
- validation utilities

### Avoid
- dragging in giant OpenCV reliance for every operation
- shaping the full architecture around whatever OpenCV makes convenient

### Rule
Use OpenCV as a bootstrap and benchmark reference.
Replace with custom or more targeted code where it matters.

## 5. Vulkan/OpenGL compute

### Decision
Do **not** start with custom GPU compute for everything.

### Why
- GPU compute can help later
- it raises complexity, debugging burden, and device variability
- CPU/NEON plus careful tiling may be enough for MVP on many paths

### Rule
Only move a stage to GPU after profiling proves it is the bottleneck and worth the maintenance cost.

## 6. Compose vs classic views

### Decision
Use **Jetpack Compose** for the shell UI.

### Why
- fast iteration
- clean modern UI
- easier state-driven controls
- no need for legacy UI complexity in this product

## 7. Dependency philosophy

### Allowed
- CameraX / Camera2
- Kotlin coroutines / flows
- NDK / CMake
- OpenCV tactical use
- libjpeg-turbo
- optional tiny MediaPipe or ML Kit helpers later

### Avoid
- paid SDK dependencies
- cloud APIs
- opaque photo-enhancement libraries
- giant mobile vision stacks early

## 8. Build philosophy

### Development order
1. correctness
2. observability
3. portability
4. optimization
5. optional specialization

Do not optimize a pipeline you cannot inspect and trust.
