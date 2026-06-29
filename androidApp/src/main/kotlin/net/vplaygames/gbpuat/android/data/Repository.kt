package net.vplaygames.gbpuat.android.data

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import net.vplaygames.gbpuat.api.CollegeDetail
import net.vplaygames.gbpuat.api.ExamAllocationDetail
import net.vplaygames.gbpuat.api.InvigilationDuty
import net.vplaygames.gbpuat.api.RoomSlot
import net.vplaygames.gbpuat.model.College
import net.vplaygames.gbpuat.model.ConsolidatedStudent
import net.vplaygames.gbpuat.model.Course
import net.vplaygames.gbpuat.model.Department
import net.vplaygames.gbpuat.model.Exam
import net.vplaygames.gbpuat.model.Faculty
import net.vplaygames.gbpuat.model.Room
import net.vplaygames.gbpuat.search.SearchResult
import net.vplaygames.gbpuat.search.SearchResultType
import net.vplaygames.gbpuat.android.data.ApiClient
import java.util.concurrent.ConcurrentHashMap

object Repository {
    private val client = ApiClient.client
    private const val BASE = ApiClient.BASE_URL

    // Cache stores
    private val searchCache = ConcurrentHashMap<String, List<SearchResult>>()
    private val studentsCache = ConcurrentHashMap<String, List<ConsolidatedStudent>>()
    private val studentDetailCache = ConcurrentHashMap<String, ConsolidatedStudent>()
    private val studentExamsCache = ConcurrentHashMap<String, List<ExamAllocationDetail>>()
    private val examsCache = ConcurrentHashMap<String, List<Exam>>()
    private val examDetailCache = ConcurrentHashMap<String, Exam>()
    private val facultyCache = ConcurrentHashMap<String, List<Faculty>>()
    private val facultyDetailCache = ConcurrentHashMap<String, Faculty>()
    private val facultyDutiesCache = ConcurrentHashMap<String, List<InvigilationDuty>>()
    private val roomsCache = ConcurrentHashMap<String, List<Room>>()
    private val roomDetailCache = ConcurrentHashMap<String, Room>()
    private val roomScheduleCache = ConcurrentHashMap<String, List<RoomSlot>>()
    private val coursesCache = ConcurrentHashMap<String, List<Course>>()
    private val courseDetailCache = ConcurrentHashMap<String, Course>()
    
    @Volatile
    private var departmentsCache: List<Department>? = null
    private val departmentDetailCache = ConcurrentHashMap<String, Department>()
    
    @Volatile
    private var collegesCache: List<College>? = null
    private val collegeDetailCache = ConcurrentHashMap<String, CollegeDetail>()

    // Synchronous Cache Accessors
    fun getCachedSearch(
        query: String,
        types: Set<SearchResultType>? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<SearchResult>? {
        val typesString = types?.joinToString(",") { it.name }
        return searchCache["$query|$typesString|$limit|$offset"]
    }

    fun getCachedStudents(
        query: String? = null,
        batch: String? = null,
        course: String? = null,
        college: String? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<ConsolidatedStudent>? {
        return studentsCache["$query|$batch|$course|$college|$limit|$offset"]
    }

    fun getCachedStudentDetail(id: String): ConsolidatedStudent? {
        return studentDetailCache[id]
    }

    fun getCachedStudentExams(id: String): List<ExamAllocationDetail>? {
        return studentExamsCache[id]
    }

    fun getCachedExams(
        date: String? = null,
        courseId: String? = null,
        semester: String? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<Exam>? {
        return examsCache["$date|$courseId|$semester|$limit|$offset"]
    }

    fun getCachedExamDetail(id: String): Exam? {
        return examDetailCache[id]
    }

    fun getCachedFaculty(
        query: String? = null,
        departmentId: String? = null,
        limit: Int = 50,
        offset: Int = 0
    ): List<Faculty>? {
        return facultyCache["$query|$departmentId|$limit|$offset"]
    }

    fun getCachedFacultyDetail(id: String): Faculty? {
        return facultyDetailCache[id]
    }

    fun getCachedFacultyDuties(id: String): List<InvigilationDuty>? {
        return facultyDutiesCache[id]
    }

    fun getCachedRooms(building: String? = null): List<Room>? {
        return roomsCache[building ?: "ALL"]
    }

    fun getCachedRoomDetail(id: String): Room? {
        return roomDetailCache[id]
    }

    fun getCachedRoomSchedule(id: String): List<RoomSlot>? {
        return roomScheduleCache[id]
    }

    fun getCachedCourses(collegeId: String? = null, query: String? = null): List<Course>? {
        return coursesCache["$collegeId|$query"]
    }

    fun getCachedCourseDetail(id: String): Course? {
        return courseDetailCache[id]
    }

    fun getCachedDepartments(): List<Department>? {
        return departmentsCache
    }

    fun getCachedDepartmentDetail(id: String): Department? {
        return departmentDetailCache[id]
    }

    fun getCachedColleges(): List<College>? {
        return collegesCache
    }

    fun getCachedCollegeDetail(id: String): CollegeDetail? {
        return collegeDetailCache[id]
    }

    // API suspend calls with caching logic
    suspend fun search(
        query: String,
        types: Set<SearchResultType>? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<SearchResult> {
        val typesString = types?.joinToString(",") { it.name }
        val key = "$query|$typesString|$limit|$offset"
        searchCache[key]?.let { return it }

        val result = client.get("$BASE/api/search") {
            parameter("q", query)
            if (typesString != null) parameter("types", typesString)
            parameter("limit", limit)
            parameter("offset", offset)
        }.body<List<SearchResult>>()

        searchCache[key] = result
        return result
    }

    suspend fun getStudents(
        query: String? = null,
        batch: String? = null,
        course: String? = null,
        college: String? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<ConsolidatedStudent> {
        val key = "$query|$batch|$course|$college|$limit|$offset"
        studentsCache[key]?.let { return it }

        val result = client.get("$BASE/api/students") {
            if (query != null) parameter("q", query)
            if (batch != null) parameter("batch", batch)
            if (course != null) parameter("course", course)
            if (college != null) parameter("college", college)
            parameter("limit", limit)
            parameter("offset", offset)
        }.body<List<ConsolidatedStudent>>()

        studentsCache[key] = result
        return result
    }

    suspend fun getStudentDetail(id: String): ConsolidatedStudent {
        studentDetailCache[id]?.let { return it }
        val result = client.get("$BASE/api/students/$id").body<ConsolidatedStudent>()
        studentDetailCache[id] = result
        return result
    }

    suspend fun getStudentExams(id: String): List<ExamAllocationDetail> {
        studentExamsCache[id]?.let { return it }
        val result = client.get("$BASE/api/students/$id/exams").body<List<ExamAllocationDetail>>()
        studentExamsCache[id] = result
        return result
    }

    suspend fun getExams(
        date: String? = null,
        courseId: String? = null,
        semester: String? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<Exam> {
        val key = "$date|$courseId|$semester|$limit|$offset"
        examsCache[key]?.let { return it }

        val result = client.get("$BASE/api/exams") {
            if (date != null) parameter("date", date)
            if (courseId != null) parameter("courseId", courseId)
            if (semester != null) parameter("semester", semester)
            parameter("limit", limit)
            parameter("offset", offset)
        }.body<List<Exam>>()

        examsCache[key] = result
        return result
    }

    suspend fun getExamDetail(id: String): Exam {
        examDetailCache[id]?.let { return it }
        val result = client.get("$BASE/api/exams/$id").body<Exam>()
        examDetailCache[id] = result
        return result
    }

    suspend fun getFaculty(
        query: String? = null,
        departmentId: String? = null,
        limit: Int = 50,
        offset: Int = 0
    ): List<Faculty> {
        val key = "$query|$departmentId|$limit|$offset"
        facultyCache[key]?.let { return it }

        val result = client.get("$BASE/api/faculty") {
            if (query != null) parameter("q", query)
            if (departmentId != null) parameter("departmentId", departmentId)
            parameter("limit", limit)
            parameter("offset", offset)
        }.body<List<Faculty>>()

        facultyCache[key] = result
        return result
    }

    suspend fun getFacultyDetail(id: String): Faculty {
        facultyDetailCache[id]?.let { return it }
        val result = client.get("$BASE/api/faculty/$id").body<Faculty>()
        facultyDetailCache[id] = result
        return result
    }

    suspend fun getFacultyDuties(id: String): List<InvigilationDuty> {
        facultyDutiesCache[id]?.let { return it }
        val result = client.get("$BASE/api/faculty/$id/duties").body<List<InvigilationDuty>>()
        facultyDutiesCache[id] = result
        return result
    }

    suspend fun getRooms(building: String? = null): List<Room> {
        val key = building ?: "ALL"
        roomsCache[key]?.let { return it }

        val result = client.get("$BASE/api/rooms") {
            if (building != null) parameter("building", building)
        }.body<List<Room>>()

        roomsCache[key] = result
        return result
    }

    suspend fun getRoomDetail(id: String): Room {
        roomDetailCache[id]?.let { return it }
        val result = client.get("$BASE/api/rooms/$id").body<Room>()
        roomDetailCache[id] = result
        return result
    }

    suspend fun getRoomSchedule(id: String): List<RoomSlot> {
        roomScheduleCache[id]?.let { return it }
        val result = client.get("$BASE/api/rooms/$id/schedule").body<List<RoomSlot>>()
        roomScheduleCache[id] = result
        return result
    }

    suspend fun getCourses(collegeId: String? = null, query: String? = null): List<Course> {
        val key = "$collegeId|$query"
        coursesCache[key]?.let { return it }

        val result = client.get("$BASE/api/courses") {
            if (collegeId != null) parameter("collegeId", collegeId)
            if (query != null) parameter("q", query)
        }.body<List<Course>>()

        coursesCache[key] = result
        return result
    }

    suspend fun getCourseDetail(id: String): Course {
        courseDetailCache[id]?.let { return it }
        val result = client.get("$BASE/api/courses/$id").body<Course>()
        courseDetailCache[id] = result
        return result
    }

    suspend fun getDepartments(): List<Department> {
        departmentsCache?.let { return it }
        val result = client.get("$BASE/api/departments").body<List<Department>>()
        departmentsCache = result
        return result
    }

    suspend fun getDepartmentDetail(id: String): Department {
        departmentDetailCache[id]?.let { return it }
        val result = client.get("$BASE/api/departments/$id").body<Department>()
        departmentDetailCache[id] = result
        return result
    }

    suspend fun getColleges(): List<College> {
        collegesCache?.let { return it }
        val result = client.get("$BASE/api/colleges").body<List<College>>()
        collegesCache = result
        return result
    }

    suspend fun getCollegeDetail(id: String): CollegeDetail {
        collegeDetailCache[id]?.let { return it }
        val result = client.get("$BASE/api/colleges/$id").body<CollegeDetail>()
        collegeDetailCache[id] = result
        return result
    }
}
