# GBPUAT Exam Portal - Feature List Reference

This document provides a detailed breakdown of the features and architectural components implemented in the GBPUAT Exam Portal codebase.

---

## 🏛️ 1. Project Architecture & Structure
The project is built as a **Kotlin Multiplatform (KMP)** monorepo split into three modules:
*   **[:shared](file:///d:/Projects/PantnagarData2/shared)**: Houses the unified data models, shared serializable DTOs, endpoint routes, and common search request configurations.
*   **[:server](file:///d:/Projects/PantnagarData2/server)**: A lightweight Ktor REST API backend server powered by the Netty engine that handles database loading, in-memory indexing, and route handlers.
*   **[:androidApp](file:///d:/Projects/PantnagarData2/androidApp)**: A premium Jetpack Compose native client application designed with modern Material 3 guidelines.

---

## ⚙️ 2. Backend & Server Features (`:server`)
The backend is designed for high-performance, low-latency lookups using custom memory indexing rather than traditional databases:
*   **Prefix Trie Search Indexing**: Implements a prefix-tree data structure to offer fast global lookups ($O(\text{prefix length})$ complexity) for colleges, departments, faculty, rooms, courses, and students.
*   **Inverted Index Tokenizer**: Implements tokenized inverted indices (`studentNameInvertedIndex` and `facultyNameInvertedIndex`) to support multi-word search matching for students and faculty.
*   **Derived Precomputed Lookups**: Precalculates relational data maps at startup to perform $O(1)$ reverse-relationship queries:
    *   **Student Exam Schedules**: Mapped per-student and pre-sorted chronologically.
    *   **Faculty Invigilation Duties**: Mapped per-faculty member and pre-sorted chronologically.
    *   **Room Calendars**: Mapped per-room to display usage slots chronologically.
    *   **Course Exams & Chronological Exam Calendar**: Sorted with a binary tree `TreeMap` for chronological groupings.
*   **REST API Layer**:
    *   `GET /api/search`: Global search supporting query filtering by entity type (`types`), limits, and offsets.
    *   `GET /api/students` & `GET /api/students/{id}` & `GET /api/students/{id}/exams`: Fetches students list (with batch/course/college filters), details, and personal exam schedules.
    *   `GET /api/exams` & `GET /api/exams/{id}`: Fetches exam rosters (with course, date, and semester filtering) and exam detail reports.
    *   `GET /api/faculty` & `GET /api/faculty/{id}` & `GET /api/faculty/{id}/duties`: Fetches faculty lists, individual records, and invigilation timelines.
    *   `GET /api/rooms` & `GET /api/rooms/{id}` & `GET /api/rooms/{id}/schedule`: Fetches physical rooms (filtered by building), capacities, and room timelines.
    *   `GET /api/courses` & `GET /api/courses/{id}`: Fetches active courses.
    *   `GET /api/departments` & `GET /api/departments/{id}`: Fetches departments and lists of faculty members working under them.
    *   `GET /api/colleges` & `GET /api/colleges/{id}`: Fetches colleges and summarizes metrics such as totals for departments, faculty, courses, and students.
*   **API Performance & Reliability Plugins**:
    *   `CORS`: Configured with wildcards to allow cross-origin requests from the emulator or other dev hosts.
    *   `StatusPages`: Graceful exception interceptors converting backend failures to clean JSON error payloads.
    *   `CallLogging`: Server log tracing.
    *   `CachingHeaders`: Automatically responds with client caching directives (`Cache-Control: Max-Age=3600`) for all application JSON responses.

---

## 📱 3. Android Client UI Features (`:androidApp`)
The Android client features a modern, fluid visual layout built with Material 3:
*   **Adaptive Edge-to-Edge Layout**: Correctly handles system status and navigation bar window insets (`enableEdgeToEdge()`) to ensure no elements overlap with system controls.
    *   *System bar insets*: List and detail scaffolds use custom content padding calculations (`bottomContentPad = paddingValues.calculateBottomPadding() + 84.dp` under lists with bottom nav bars) to ensure scrollable lists clear the floating island navigation bar and system status/nav bars.
    *   *Translucent fading scrim*: Renders a Telegram-style gradient scrim behind the floating nav bar to smoothly fade out list items as they scroll beneath it.
*   **Telegram-Style Floating Island Navigation Bar**: A scrolling, floating nav pill at the bottom of the screen.
    *   *Micro-animations*: Includes animated icon color highlights and dynamic label-sliding transitions using state animations.
    *   *Context-aware visibility*: Automatically slides off-screen via offset animations when deep-diving into detail pages to maximize viewing space while preserving scroll position inside the navigation bar.
*   **Premium Visual Styles**: Incorporates custom glassmorphic panels (`GlassCard`, `SurfaceGlass`) and a premium gradient backdrop (`FluidGradientBackground`).
*   **Unified Global Search Panel**:
    *   *Debounced Typing*: Delays queries by `300ms` during active typing to throttle server requests.
    *   *Filter Chips*: Quick-toggle chips representing colleges, departments, faculty, rooms, courses, exams, and students.
    *   *Synchronous UI loading*: Reads matching search items instantly from memory cache to avoid loading screens.
*   **Entity Lists & Directories**:
    *   **Student Directory**: Searchable by name or student ID, with a batch year filter chip row.
    *   **Exam Calendar Directory**: Filters exams by semester (I Sem vs II Sem).
    *   **Directories for Faculty, Rooms, Courses, Departments, and Colleges**.
*   **Comprehensive Detail Screens**:
    *   **Student Profile View**: Profile details (Advisor, College, Batch, Course, Contact Info) linked directly to their chronologically-ordered exam schedule.
    *   **Exam details View**: Displays basic course details, semester, and slots. Features card components showcasing rooms, invigilating faculty, and seating charts displayed as a flow layout grid of clickable student chips.
    *   **Faculty Profile View**: Details advisor departments and highlights invigilation shifts in a chronological timeline view.
    *   **Room Detail View**: Shows building location, seating capacity, and a complete chronological room schedule timeline.
    *   **Course, Department, and College Views**: Lists associated departments, courses, and lists of faculty members.
*   **Navigation Architecture**: Utilizes Android Jetpack **Navigation 3** with type-safe route serialization using Kotlin Serialization.
*   **User Feedback & Interactivity**: Custom screens feature animated loading shimmers (`ShimmerItem` & `ShimmerCardList`), clean empty-state cards (`EmptySectionCard`), and action-oriented error states with built-in retry hooks.

---

## 🔄 4. Caching & Optimization Framework
The app applies a **two-tier cache architecture** to optimize performance and support network-resiliency:
1.  **Disk Cache (OkHttp Cache)**: The Ktor Android client uses OkHttp as its engine, utilizing a `50 MiB` http cache directory (`http_cache`) in the application sandbox.
2.  **In-Memory Repository Cache**: The client-side `Repository` class maintains concurrent memory caches (`ConcurrentHashMap`) for search queries, student lists, detailed student profiles, exams, invigilators, and room timetables. Cache contents are instantaneously rendered onto the UI during parallel background refresh routines.
3.  **Server Caching Directives**: The backend instructs HTTP clients that JSON responses are immutable/cachable for up to 1 hour (`MaxAge(3600)`), maximizing bandwidth efficiency.

---

## 📊 5. Data Reconciliation & Integration
*   **Data Compilation**: Merges student records from three independent database streams (`ccf.json` profiles, `ifms.json` academic states, and `students.json` schedule lookups) into a single unified data model (`ConsolidatedStudent`).
*   **Format Flexibility**: Relies on `kotlinx.serialization` globally across the server, common main code, and client apps to validate JSON parsing while ignoring unknown data properties.
