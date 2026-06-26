# Implementation Plan — GBPUAT Exam Portal (KMP)

A Kotlin Multiplatform project with a **Ktor REST API server** and an **Android Compose client** for searching, browsing, and cross-navigating all GBPUAT academic data.

---

## 1. Purpose

Students, faculty, and staff at GBPUAT need a fast way to look up exam schedules, seating allocations, course details, and faculty information. This app replaces the current workflow of scanning through massive PDFs and spreadsheets.

The server loads and indexes all `.data/*.json` files at startup and exposes a REST API. The Android app consumes this API and presents a unified search experience across every data type.

---

## 2. KMP Project Structure

```
PantnagarData2/
├── shared/                          ← KMP shared module (JVM + Android)
│   └── src/commonMain/kotlin/
│       └── net/vplaygames/gbpuat/
│           ├── model/               ← Data classes (serializable, platform-agnostic)
│           ├── api/                 ← API route constants & request/response DTOs
│           └── search/              ← Shared search types (SearchResultType enum, filters)
│
├── server/                          ← Ktor server module (JVM only)
│   └── src/main/kotlin/
│       └── net/vplaygames/gbpuat/server/
│           ├── Application.kt       ← Ktor entry point, JSON loading, index building
│           ├── routes/              ← Route handlers (one file per entity + global search)
│           ├── index/               ← Search index data structures (Trie, InvertedIndex)
│           └── service/             ← Business logic / query orchestration
│
├── androidApp/                      ← Android Compose client module
│   └── src/main/kotlin/
│       └── net/vplaygames/gbpuat/android/
│           ├── ui/
│           │   ├── search/          ← Global search screen & advanced filters
│           │   ├── student/         ← Student list + detail screens
│           │   ├── exam/            ← Exam list + detail screens
│           │   ├── faculty/         ← Faculty list + detail screens
│           │   ├── room/            ← Room list + detail screens
│           │   ├── course/          ← Course list + detail screens
│           │   ├── department/      ← Department list + detail screens
│           │   ├── college/         ← College list + detail screens
│           │   └── components/      ← Reusable composables (cards, search bar, chips)
│           ├── data/                ← Ktor HttpClient, Repository classes
│           └── navigation/          ← NavHost & route definitions
│
├── .data/                           ← Raw JSON data files (existing)
├── build.gradle.kts                 ← Root build config
└── settings.gradle.kts
```

---

## 3. Shared Module — Data Models

These are `@Serializable` data classes used by both the server and the Android client. They mirror the existing Kotlin models but use `kotlinx.serialization` instead of Jackson.

| Model | Fields | JSON Source |
|:---|:---|:---|
| `College` | `id`, `name` | `colleges.json` |
| `Department` | `id`, `name`, `faculties: List<String>` | `departments.json` |
| `Faculty` | `id`, `name`, `departmentId`, `exams: List<String>` | `faculties.json` |
| `Course` | `id`, `name`, `facultyId`, `collegeId`, `studentCount`, `exams: List<String>` | `courses.json` |
| `Room` | `id`, `name`, `building`, `capacityEstimate` | `rooms.json` |
| `ExamSlot` | `name`, `start`, `end` | embedded in `Exam` |
| `Allocation` | `roomId`, `invigilator`, `studentIds: List<String>`, `compartmentStudentIds: List<String>` | embedded in `Exam` |
| `Exam` | `id`, `courseId`, `year`, `semester`, `date`, `slot: ExamSlot`, `allocations: List<Allocation>` | `exams.json` |
| `IfmsStudent` | `studentId (Int)`, `name`, `batch`, `course`, `lastSem` | `ifms.json` |
| `CcfStudent` | `ccfId`, `name`, `college`, `degree`, `department`, `batch`, `year`, `advisor`, `hostel`, `room`, `email`, `phoneNo`, `img` | `ccf.json` |
| `ConsolidatedStudent` | `id`, `name`, `batch`, `course`, `lastSem`, `exams`, `compartmentExams`, `ccfId`, `college`, `advisor`, `email`, `phoneNo` | `consolidated_students.json` |

### Shared Search Types

```kotlin
enum class SearchResultType {
    STUDENT, EXAM, FACULTY, ROOM, COURSE, DEPARTMENT, COLLEGE
}

@Serializable
data class SearchResult(
    val type: SearchResultType,
    val id: String,
    val title: String,      // display name / primary label
    val subtitle: String?,  // secondary info (e.g. department, building)
)

@Serializable
data class SearchRequest(
    val query: String,
    val types: Set<SearchResultType>? = null,  // null = search all
    val limit: Int = 20,
    val offset: Int = 0,
)
```

---

## 4. Server Module — Ktor REST API

### 4.1 Startup & Data Loading (`Application.kt`)

1. Parse all JSON files from `.data/` using `kotlinx.serialization`.
2. Store each dataset in a typed in-memory `Map<String, T>`.
3. Build search indexes (see §5).

### 4.2 REST API Endpoints

| Method | Path | Description | Response |
|:---|:---|:---|:---|
| `GET` | `/api/search?q=&types=&limit=&offset=` | **Global consolidated search** | `List<SearchResult>` |
| `GET` | `/api/students` | List students (paginated, filterable by `batch`, `course`, `college`) | `List<ConsolidatedStudent>` |
| `GET` | `/api/students/{id}` | Student detail | `ConsolidatedStudent` |
| `GET` | `/api/students/{id}/exams` | All exams a student is allocated to, with room & slot details | `List<ExamAllocationDetail>` |
| `GET` | `/api/exams` | List exams (filterable by `date`, `courseId`, `semester`) | `List<Exam>` |
| `GET` | `/api/exams/{id}` | Exam detail with full allocations | `Exam` |
| `GET` | `/api/faculty` | List faculty (filterable by `departmentId`) | `List<Faculty>` |
| `GET` | `/api/faculty/{id}` | Faculty detail | `Faculty` |
| `GET` | `/api/faculty/{id}/duties` | Exams this faculty is invigilating, with room & student count | `List<InvigilationDuty>` |
| `GET` | `/api/rooms` | List rooms (filterable by `building`) | `List<Room>` |
| `GET` | `/api/rooms/{id}` | Room detail | `Room` |
| `GET` | `/api/rooms/{id}/schedule` | Chronological exam schedule for a room | `List<RoomSlot>` |
| `GET` | `/api/courses` | List courses (filterable by `collegeId`) | `List<Course>` |
| `GET` | `/api/courses/{id}` | Course detail | `Course` |
| `GET` | `/api/departments` | List departments | `List<Department>` |
| `GET` | `/api/departments/{id}` | Department detail with faculty list | `Department` |
| `GET` | `/api/colleges` | List colleges | `List<College>` |
| `GET` | `/api/colleges/{id}` | College detail with department & stats | `CollegeDetail` |

---

## 5. Server-Side Search Index — Data Structures

All indexes are built **once at startup** and held in memory. The total dataset is ~11 MB of JSON; the indexes add roughly 5–10 MB of overhead — trivial for a server.

### 5.1 Global Search Index — Prefix Trie

A single **Trie (Prefix Tree)** is built over all searchable tokens across every entity type. Each leaf/intermediate node stores a list of `SearchResult` references.

**What gets indexed:** Every entity's ID and every word token from its display name.

```
Trie Insert Examples:
  "60171"          → SearchResult(STUDENT, "60171", "Ravi Kumar", "B.Tech 2022")
  "ravi"           → SearchResult(STUDENT, "60171", …) + SearchResult(FACULTY, "faculty_dr_ravi_kiran_…", …)
  "AEC332"         → SearchResult(COURSE, "AEC332", …) + SearchResult(EXAM, "exam_2026_06_03_aec332", …)
  "agriculture"    → SearchResult(COLLEGE, "college_of_agriculture", …)
```

**Lookup:** User types `"rav"` → traverse Trie to node `r→a→v` → collect all `SearchResult` refs below that node.
**Filtering:** If `types` is specified in the request, filter the collected results to only those types.

```kotlin
class TrieNode {
    val children = HashMap<Char, TrieNode>(4)
    val results = mutableListOf<SearchResult>()
}

class PrefixTrie {
    private val root = TrieNode()

    fun insert(key: String, result: SearchResult) { /* walk/create nodes, attach result at leaf */ }
    fun search(prefix: String, types: Set<SearchResultType>?): List<SearchResult> { /* DFS from prefix node */ }
}
```

**Why Trie:** O(k) prefix lookup where k = query length, regardless of dataset size. Perfect for autocomplete.

### 5.2 Per-Entity Indexes

| Entity | Index Structure | Key → Value | Rationale |
|:---|:---|:---|:---|
| **Students** | `HashMap<String, ConsolidatedStudent>` | studentId → student | O(1) direct ID lookup. ~12K entries, ~2 MB. |
| | `HashMap<String, MutableList<String>>` (Inverted Index) | lowercase name token → list of studentIds | Supports multi-word name search in any order. ~24K tokens. |
| **Exams** | `HashMap<String, Exam>` | examId → exam | O(1) by exam ID. |
| | `HashMap<String, MutableList<Exam>>` | courseId → exams | Instant lookup of all exams for a course. |
| | `TreeMap<LocalDate, MutableList<Exam>>` (Sorted Map) | date → exams on that date | Date-range queries via `subMap()`. Enables "exams on June 5th" or "exams between June 3–10". |
| | `HashMap<String, MutableList<ExamAllocationRef>>` | studentId → list of (examId, roomId, slot) | **Pre-computed reverse index.** Built at startup by iterating all allocations. Enables instant "show me all exams for student X". |
| **Faculty** | `HashMap<String, Faculty>` | facultyId → faculty | O(1) direct lookup. |
| | Inverted token index (same as students) | name token → facultyIds | Multi-word name search. |
| | `HashMap<String, MutableList<InvigilationDuty>>` | facultyId → list of duties | Pre-computed from exam allocations. |
| **Rooms** | `HashMap<String, Room>` | roomId → room | O(1). Small dataset (48 rooms). |
| | `HashMap<String, MutableList<RoomSlot>>` | roomId → chronological list of exam slots | Pre-computed schedule per room. |
| **Courses** | `HashMap<String, Course>` | courseId → course | O(1). ~700 courses. |
| **Departments** | `List<Department>` + linear scan | — | Only ~55 departments. Linear filtering is faster than hash overhead for this size. |
| **Colleges** | `List<College>` + linear scan | — | Only 7 colleges. Trivially fast. |

### 5.3 Student-to-Exam Reverse Index (Critical)

This is the most important derived index. At startup, the server iterates every `Exam → Allocation → studentIds` and builds:

```kotlin
// studentId → List<ExamAllocationRef>
val studentExamIndex: HashMap<String, MutableList<ExamAllocationRef>>

data class ExamAllocationRef(
    val examId: String,
    val courseId: String,
    val date: LocalDate,
    val slot: ExamSlot,
    val roomId: String,
    val invigilatorId: String?,
    val isCompartment: Boolean,
)
```

This enables the **Student Detail → Exam Schedule** screen to load in O(1) per student instead of scanning all ~1000 exams.

---

## 6. Android App — Screens

### 6.1 Global Search Screen (Home)

- **Search bar** pinned at top.
- **Filter chips** row: `All`, `Students`, `Exams`, `Faculty`, `Rooms`, `Courses`, `Departments`, `Colleges`. Tapping a chip toggles that type filter.
- **Results list**: Grouped by type with section headers. Each result is a card showing the icon, title, and subtitle.
- Tapping a result navigates to the corresponding **Detail Screen**.
- **Debounced search**: 300ms debounce on keystrokes before calling `/api/search`.

### 6.2 Students Screen

- **List View**: Searchable list of students. Filter chips for `Batch` and `Course`.
- **Detail View** (navigated from list or global search):
  - **Profile Card**: Name, ID, CCF Roll, Batch, Degree, Advisor, Hostel + Room, Email, Phone.
  - **Exam Timeline**: Chronological cards showing each exam's Course ID, Date, Slot, Room (tappable → Room Detail), Building, and Invigilator (tappable → Faculty Detail).
  - **Compartment Exams Section**: Separated and highlighted in amber.

### 6.3 Exams Screen

- **List View**: Chronological list with date section headers. Filter chips for `Date`, `Semester`, `Course`.
- **Detail View**:
  - Course ID (tappable → Course Detail), Year, Semester, Date, Time Slot.
  - **Allocations list**: Each allocation card shows Room (tappable → Room Detail), Invigilator (tappable → Faculty Detail), student count, and an expandable list of student IDs (each tappable → Student Detail).

### 6.4 Faculty Screen

- **List View**: Alphabetical directory. Filter chips for `Department`.
- **Detail View**:
  - Name, Department (tappable → Department Detail).
  - **Invigilation Duties Timeline**: Chronological list of exam duties showing Date, Slot, Room, and student count per room.

### 6.5 Rooms Screen

- **List View**: Grouped by Building. Each room card shows Room Name, Building, and Capacity Estimate with a visual capacity bar.
- **Detail View**:
  - Room name, building, capacity.
  - **Schedule Timeline**: All exam slots scheduled in this room, chronologically. Each slot card shows Date, Time, Course ID (tappable), Invigilator (tappable), and student count.

### 6.6 Courses Screen

- **List View**: Searchable by Course Code or Name. Filter chips for `College`.
- **Detail View**:
  - Course Code, Title, College (tappable → College Detail), Faculty (tappable → Faculty Detail), Student Count.
  - **Exams list**: All scheduled exams for this course (tappable → Exam Detail).

### 6.7 Departments Screen

- **List View**: Grouped by College.
- **Detail View**:
  - Department name.
  - **Faculty Directory**: List of faculty members (each tappable → Faculty Detail).

### 6.8 Colleges Screen

- **List View**: Card grid of all 7 colleges.
- **Detail View**:
  - College name.
  - **Departments list** (each tappable → Department Detail).
  - Statistics: total departments, total faculty, total courses, total students.

---

## 7. Navigation Graph

Every entity ID shown in any detail screen is a **tappable link** to that entity's detail screen. This creates a fully interconnected navigation graph:

```mermaid
graph LR
    GS[Global Search] --> SD[Student Detail]
    GS --> ED[Exam Detail]
    GS --> FD[Faculty Detail]
    GS --> RD[Room Detail]
    GS --> CD[Course Detail]
    GS --> DD[Department Detail]
    GS --> CLD[College Detail]

    SD -- exam card --> ED
    SD -- room link --> RD
    SD -- invigilator link --> FD

    ED -- course link --> CD
    ED -- room link --> RD
    ED -- invigilator link --> FD
    ED -- student link --> SD

    FD -- department link --> DD
    FD -- duty card --> ED

    RD -- exam slot --> ED

    CD -- college link --> CLD
    CD -- faculty link --> FD
    CD -- exam link --> ED

    DD -- faculty link --> FD
    DD -- college link --> CLD

    CLD -- department link --> DD
```

---

## 8. Development Phases

The project is split into **6 incremental phases**. Each phase produces a working, testable artifact before moving on.

```mermaid
graph LR
    P1[Phase 1: KMP Scaffold + Shared Models] --> P2[Phase 2: Server Data Loading + Basic API]
    P2 --> P3[Phase 3: Search Indexes + Global Search API]
    P3 --> P4[Phase 4: Android Shell + Global Search UI]
    P4 --> P5[Phase 5: All Entity Screens + Cross-Navigation]
    P5 --> P6[Phase 6: Polish, Filters, and Testing]
```

---

## Phase 1 — KMP Scaffold + Shared Models

**Goal:** A compiling KMP project with all shared data models and no runtime logic yet.

### Deliverables
- Root `build.gradle.kts` and `settings.gradle.kts` configured for KMP (shared, server, androidApp modules).
- `shared/` module with all `@Serializable` data classes (see §3).
- `shared/` module compiles for both JVM and Android targets.

### Tasks
1. Restructure the Gradle build to a multi-module KMP layout.
2. Add `kotlinx.serialization` plugin and dependency to `shared/`.
3. Create all model classes in `shared/src/commonMain/kotlin/.../model/`.
4. Create `SearchResultType`, `SearchResult`, `SearchRequest` in `shared/.../search/`.
5. Create API route constants in `shared/.../api/ApiRoutes.kt`.

### How to Test
| What | How | Pass Criteria |
|:---|:---|:---|
| Shared module compiles | `./gradlew :shared:build` | BUILD SUCCESSFUL for both JVM and Android targets. |
| Serialization round-trip | Write a JVM test in `shared/src/jvmTest/` that serializes a `College("test_id", "Test College")` to JSON and deserializes it back. | Deserialized object equals the original. |
| All models present | Grep for each class name in `shared/src/commonMain/` | All 11 model classes exist and compile. |

---

## Phase 2 — Server: Data Loading + Basic CRUD API

**Goal:** A running Ktor server that loads all JSON files and exposes simple list/detail endpoints (no search yet).

### Deliverables
- `server/` module with Ktor configured (Netty engine, ContentNegotiation with kotlinx.serialization).
- All 10 JSON files parsed at startup into typed in-memory maps.
- Basic CRUD-style endpoints: list all + get by ID for each entity.
- Startup log printing counts (e.g., "Loaded 7 colleges, 55 departments, …").

### Tasks
1. Add `server/build.gradle.kts` with Ktor dependencies (`ktor-server-netty`, `ktor-server-content-negotiation`, `ktor-serialization-kotlinx-json`).
2. Implement `Application.kt`: read `.data/` directory, parse each JSON file.
3. Store parsed data in typed `HashMap<String, T>` instances inside a `DataStore` singleton.
4. Implement route files: `CollegeRoutes.kt`, `DepartmentRoutes.kt`, `FacultyRoutes.kt`, `CourseRoutes.kt`, `RoomRoutes.kt`, `ExamRoutes.kt`, `StudentRoutes.kt`.
5. Each route file registers `GET /api/{entity}` (list) and `GET /api/{entity}/{id}` (detail).

### How to Test
| What | How | Pass Criteria |
|:---|:---|:---|
| Server starts | `./gradlew :server:run` | Console prints "Loaded 7 colleges, 55 departments, …" and "Server running on port 8080". |
| List endpoint | `curl http://localhost:8080/api/colleges` | Returns JSON array of 7 colleges. |
| Detail endpoint | `curl http://localhost:8080/api/rooms/101N_AG` | Returns JSON object with `name: "101N"`, `building: "College of Agriculture"`, `capacityEstimate: 81`. |
| Student detail | `curl http://localhost:8080/api/students/60171` | Returns a `ConsolidatedStudent` with correct name, batch, and course. |
| 404 handling | `curl http://localhost:8080/api/students/99999` | Returns HTTP 404 with an error message. |
| Exam detail | `curl http://localhost:8080/api/exams/exam_2026_06_03_aec332` | Returns full exam with 8 allocations. |
| All entity counts | Write a script that hits every list endpoint and counts results. | Colleges=7, Departments=55+, Faculties=200+, Courses=700+, Rooms=48, Exams=1000+, Students=12000+. |

---

## Phase 3 — Server: Search Indexes + Global Search + Derived Endpoints

**Goal:** All search data structures (Trie, inverted indexes, reverse indexes) are built at startup. The `/api/search` endpoint and derived endpoints (`/students/{id}/exams`, `/faculty/{id}/duties`, `/rooms/{id}/schedule`) are working.

### Deliverables
- `PrefixTrie` class fully implemented.
- Per-entity indexes built (HashMap, Inverted Index, TreeMap, reverse student-exam index).
- `GET /api/search?q=&types=&limit=&offset=` returns grouped results.
- `GET /api/students/{id}/exams` returns the student's exam schedule.
- `GET /api/faculty/{id}/duties` returns invigilation duties.
- `GET /api/rooms/{id}/schedule` returns room's exam timeline.

### Tasks
1. Implement `PrefixTrie` in `server/.../index/PrefixTrie.kt`.
2. Implement `InvertedIndex` in `server/.../index/InvertedIndex.kt`.
3. At startup, after loading data, build:
   - Global Trie (index all entity IDs + name tokens).
   - Student HashMap + name inverted index.
   - Exam HashMap + courseId index + date TreeMap.
   - Student-to-exam reverse index (iterate all allocations).
   - Faculty HashMap + name inverted index + invigilation duties index.
   - Room HashMap + room schedule index.
4. Implement `SearchRoutes.kt` with the `/api/search` endpoint.
5. Implement derived endpoints on existing route files.

### How to Test
| What | How | Pass Criteria |
|:---|:---|:---|
| Trie unit test | JUnit test: insert "ravi", "ravindra", "room"; search prefix "rav". | Returns results for "ravi" and "ravindra" but not "room". |
| Global search | `curl "http://localhost:8080/api/search?q=AEC332"` | Returns results of types COURSE and EXAM containing "AEC332". |
| Filtered search | `curl "http://localhost:8080/api/search?q=ravi&types=FACULTY"` | Returns only faculty results, no students. |
| Student exams | `curl http://localhost:8080/api/students/60171/exams` | Returns a list of `ExamAllocationRef` objects. Cross-check: for each returned examId, verify in `exams.json` that student `60171` appears in that exam's allocations. |
| Faculty duties | `curl http://localhost:8080/api/faculty/faculty_dr_ravi_kiran_department_agrometeorology/duties` | Returns invigilation duties. Cross-check against `exams.json` allocations where this faculty is the invigilator. |
| Room schedule | `curl http://localhost:8080/api/rooms/101N_AG/schedule` | Returns chronological exam slots for that room. |
| Empty search | `curl "http://localhost:8080/api/search?q=zzzzzzz"` | Returns empty list, HTTP 200. |
| Pagination | `curl "http://localhost:8080/api/search?q=a&limit=5&offset=0"` then `offset=5`. | First call returns 5 results, second call returns a different set of 5. |

---

## Phase 4 — Android: App Shell + Global Search UI

**Goal:** A working Android app with navigation scaffolding and a functional Global Search screen that queries the running server.

### Deliverables
- `androidApp/` module compiling and installable on emulator.
- Ktor `HttpClient` configured for Android with kotlinx.serialization.
- Bottom navigation bar with tabs for each entity category.
- Global Search screen with search bar, filter chips, and grouped results.
- Tapping a result navigates to a placeholder detail screen (showing the entity's ID and type).

### Tasks
1. Set up `androidApp/build.gradle.kts` with Compose, Navigation, and Ktor Client dependencies.
2. Create `ApiClient.kt` wrapping Ktor HttpClient with base URL config.
3. Create `Repository` classes for each entity (calling ApiClient).
4. Implement the Navigation graph with named routes for each entity list/detail.
5. Build `GlobalSearchScreen` composable:
   - Search bar with debounced text input.
   - Filter chip row (toggleable per type).
   - LazyColumn rendering grouped `SearchResult` cards.
6. Build `PlaceholderDetailScreen` that just displays the entity ID/type (temporary).

### How to Test
| What | How | Pass Criteria |
|:---|:---|:---|
| App builds | `./gradlew :androidApp:assembleDebug` | BUILD SUCCESSFUL, APK generated. |
| App installs | Install on Pixel emulator | App launches without crash, shows search screen. |
| Search works | Type "AEC" into search bar (server must be running). | After 300ms debounce, results appear showing courses and exams containing "AEC". |
| Filter chips | Tap "Faculty" chip, type "ravi". | Only faculty results appear, no students. |
| Navigation | Tap any search result. | Navigates to placeholder detail screen showing the entity's ID. |
| Back navigation | Press back from detail screen. | Returns to search screen with previous query preserved. |
| Offline error | Kill the server, then search. | App shows an error message / snackbar, does not crash. |

---

## Phase 5 — Android: All Entity Screens + Cross-Navigation

**Goal:** Replace all placeholder screens with fully designed list and detail screens for every entity. All cross-entity links are tappable and navigate correctly.

### Deliverables
- 7 list screens (Students, Exams, Faculty, Rooms, Courses, Departments, Colleges).
- 7 detail screens with full data display.
- All entity references in detail screens are tappable links to other detail screens.
- Bottom navigation switches between list screens.

### Tasks
1. **Reusable components** (`components/`):
   - `EntityCard` — generic card with icon, title, subtitle.
   - `SearchableList` — LazyColumn with top search bar.
   - `FilterChipRow` — horizontal scrollable chip group.
   - `TimelineCard` — for chronological exam/duty entries.
2. **Students**: List (filterable by batch/course) + Detail (profile card + exam timeline).
3. **Exams**: List (date-grouped, filterable) + Detail (allocations with expandable student lists).
4. **Faculty**: List (alphabetical, filterable by dept) + Detail (duties timeline).
5. **Rooms**: List (grouped by building, capacity bars) + Detail (schedule timeline).
6. **Courses**: List (searchable by code/name) + Detail (exams list, faculty link).
7. **Departments**: List (grouped by college) + Detail (faculty directory).
8. **Colleges**: List (card grid) + Detail (departments, statistics).
9. Wire up all tappable cross-links in detail screens.

### How to Test
| What | How | Pass Criteria |
|:---|:---|:---|
| All list screens render | Navigate to each tab in bottom nav. | Each shows a populated list with data from the server. |
| Student detail | Tap any student in the list. | Profile card shows name, batch, advisor, hostel. Exam timeline shows their schedule. |
| Cross-navigation chain | Student Detail → tap an exam card → Exam Detail → tap a room → Room Detail → tap an exam slot → Exam Detail. | Each screen loads correctly. Back button retraces the entire chain. |
| Faculty → Exam flow | Faculty list → tap faculty → tap a duty → Exam Detail shows correct course/date. | Data matches across screens. |
| Deep link integrity | From Global Search, search "101N", tap the room result. | Room detail loads showing "101N" in "College of Agriculture" with its schedule. |
| College → Department → Faculty | Colleges → tap "College of Technology" → tap a department → tap a faculty member. | Each screen loads the correct entity. |
| Empty states | Navigate to a student detail with no CCF data (`ccfId = null`). | Fields show "N/A" or are hidden gracefully; no crash. |

---

## Phase 6 — Polish, Advanced Filters, Error Handling, and Final Testing

**Goal:** Production-quality UX with proper styling, loading states, error handling, and comprehensive test coverage.

### Deliverables
- Material 3 theming with dark mode support.
- Loading skeletons / shimmer effects while API calls are in-flight.
- Pull-to-refresh on list screens.
- Proper error screens (network failure, server unreachable).
- Server-side pagination for large lists (students, exams).
- Advanced filters on list screens (batch, date range, building, college).
- Comprehensive test suite.

### Tasks
1. **Theming**: Define color scheme, typography (Outfit font), shape system in `Theme.kt`.
2. **Loading states**: Add shimmer placeholder composables.
3. **Error handling**: Network error interceptor in ApiClient; retry logic; user-friendly error screens.
4. **Pagination**: Server endpoints accept `limit` and `offset`; Android uses Paging 3 library.
5. **Advanced filters**: Add query parameters to server list endpoints; add filter dialogs/bottom sheets on Android.
6. **Server tests**: Full JUnit test suite for every endpoint and every index query.
7. **Android tests**: Compose UI tests for each screen; Navigation test for full graph traversal.

### How to Test
| What | How | Pass Criteria |
|:---|:---|:---|
| Dark mode | Toggle system dark mode. | All screens render with dark theme; no white flashes or unreadable text. |
| Loading shimmer | Throttle network in emulator, navigate to students list. | Shimmer placeholders appear before data loads. |
| Error recovery | Kill server → search → restart server → pull-to-refresh. | Error state shown → data loads after refresh. |
| Pagination | Students list shows first 20 → scroll to bottom. | Next page loads seamlessly; no duplicates. |
| Server unit tests | `./gradlew :server:test` | All tests pass. Coverage: every index structure, every endpoint, edge cases (empty query, invalid ID, special characters). |
| Android UI tests | `./gradlew :androidApp:connectedAndroidTest` | All instrumented tests pass. |
| End-to-end smoke test | Install app → Search "60171" → Student Detail → tap first exam → Exam Detail → tap room → Room Detail → verify data consistency across all screens. | All data matches the source JSON files. |
| Performance | Search for single-character "a" (worst-case, broadest query). | Results appear within 500ms. App remains responsive (no frame drops). |

---

## 9. Phase Summary

| Phase | Focus | Key Outcome | Primary Test |
|:---|:---|:---|:---|
| **1** | KMP scaffold + shared models | Compiling multi-module project | `./gradlew :shared:build` |
| **2** | Server data loading + basic API | All CRUD endpoints working | `curl` against every endpoint |
| **3** | Search indexes + global search | Trie, inverted indexes, derived endpoints | Search queries return correct grouped results |
| **4** | Android shell + global search UI | Functional search screen on device | Type a query, see results, tap to navigate |
| **5** | All entity screens + cross-nav | Complete UI for all 7 entity types | Navigate Student → Exam → Room → Faculty chain |
| **6** | Polish, pagination, tests | Production-ready quality | Full test suite passes; dark mode; error handling |
