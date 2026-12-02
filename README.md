# Pulse — Real-Time Service Health & Outage Monitor


# Repo Link
- https://github.com/stuartiek/pulse.git


## Key Information
* **App Title:** Pulse
* **Developer:** Stuart Keith
* **Student ID:** 2210286
* **Module Code:** CM3147 — Native Mobile Apps
* **Academic Year:** 2026-27 (Semester 1)
* **Target Platform:** Android (API 26+ / Android 8.0+, Target SDK 35)
* **Main Branch:** `main`

---

## Tool Review & Evaluation (LO2)

Throughout the design, implementation, and testing of **Pulse**, a range of modern industry-standard Android development tools were utilized:

### 1. Design & UI Inspection Tools
* **Jetpack Compose `@Preview` Tooling:** Provided real-time, interactive rendering of composables directly within Android Studio. This enabled rapid prototyping of the `ServiceStatusCard`, status badges, and `OutageChart` without needing full app rebuilds or emulator deployments.
* **Layout Inspector & Device Streaming:** Used to verify edge-to-edge padding (`enableEdgeToEdge`), status bar inset handling, and Material 3 design system compliance across portrait and landscape orientations.

### 2. Implementation & Code Management
* **Android Studio & Kotlin 2.2:** Served as the primary IDE. Leveraged Kotlin coroutines, `StateFlow`, and Unidirectional Data Flow (UDF) architecture.
* **Git & GitHub:** Utilized for source code management with clear, atomic commit messages tracking feature additions (such as Retrofit integration, Canvas drawing, and adaptive grid layouts).
* **Gradle & Version Catalog (`libs.versions.toml`):** Managed dependencies cleanly using centralized version management, ensuring compatibility between Android Gradle Plugin (AGP `9.4.1`), Material 3, and Retrofit libraries.

### 3. Networking & Diagnostics Tools
* **Retrofit 2.11 & OkHttp:** Handled asynchronous REST API communication over HTTPS to public status endpoints (GitHub, Discord, Cloudflare, Reddit, Vercel, Dropbox).
* **Logcat & Android Profiler:** Utilized to inspect network latency, memory usage during orientation changes, and trace coroutine execution during asynchronous API fetching.

### Reflective Experience & Future Lessons
Using Compose Previews alongside Android Architecture Components highlighted the power of declarative UI development. In future projects, establishing centralized theme tokens and early repository abstractions prior to UI construction will further streamline development velocity.

---

## Generative AI Usage Statement & Acknowledgement (Category ❺ — Full AI)

### Official RGU GenAI Acknowledgement
* I acknowledge the use of **Android Studio AI Agent / Gemini AI** (https://developer.android.com/studio/preview/gemini) to assist in completing this assessment.
* GenAI was used in the following ways:
  - To generate initial boilerplate code and schema definitions.
  - To assist in configuring Retrofit, OkHttp, and Kotlinx Serialization dependencies.
  - To suggest Jetpack Compose `Canvas` drawing APIs for custom chart rendering.
  - To assist in debugging compiler errors, type mismatches, and Gradle build issues.
  - To help edit and refine technical documentation files.

---

### Reflective AI Component & Critical Human Oversight

#### 1. Key Prompts and Strategies
* **Iterative Strategy:** Prompts were structured around single architectural components (e.g., "Walk me through creating the ViewModel and StateFlow for the Dashboard without coding the whole solution at once").
* **Targeted Debugging:** Error logs and compiler outputs were fed back to the AI assistant to diagnose specific syntax and dependency issues.

#### 2. Diagnosis and Correction of AI Errors

During development, two specific instances occurred where AI-generated code contained logical or syntax flaws that required human intervention:

* **Instance 1: Kotlin `data class` Syntax Error**
  * *Flaw:* The AI suggested defining property parameters of the `ServiceStatus` class inside curly braces `{}` rather than primary constructor parentheses `()`.
  * *Diagnosis & Fix:* Android Studio flagged multiple syntax errors (`Class properties must be initialized`). I identified that Kotlin data classes require primary constructor parameters within `(...)` and refactored the file to `data class ServiceStatus(val id: String, ...)` to restore valid compilation.

* **Instance 2: Composable Parameter Signature Mismatch**
  * *Flaw:* The AI generated `onSearchQueryChange` as a parameter name in the `DashboardScreenPreview` function, whereas the main `DashboardScreen` composable expected `onSearchQueryChanged` (with a trailing 'd').
  * *Diagnosis & Fix:* The build failed with `No value passed for parameter 'onSearchQueryChanged'`. Using the IDE analyzer, I traced the signature discrepancy between `DashboardScreen.kt` and `DashboardScreenPreview` and unified the parameter name across call sites.

#### 3. Human Design Choices vs. AI Suggestions
* **Architecture:** While AI suggested monolithic single-file composables, I deliberately enforced a clean separation of concerns by creating dedicated packages (`model`, `ui`, `network`, `repository`) adhering to modern Android MVVM guidelines.
* **Fallback Strategy:** Rather than allowing network errors to crash the app, I designed a graceful fallback mechanism in `PulseRepository` to serve cached offline telemetry whenever remote status APIs fail or time out.
