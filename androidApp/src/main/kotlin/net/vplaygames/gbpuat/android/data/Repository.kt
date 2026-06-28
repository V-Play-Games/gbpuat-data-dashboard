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

object Repository {
    private val client = ApiClient.client
    private const val BASE = ApiClient.BASE_URL

    suspend fun search(
        query: String,
        types: Set<SearchResultType>? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<SearchResult> {
        val typesString = types?.joinToString(",") { it.name }
        return client.get("$BASE/api/search") {
            parameter("q", query)
            if (typesString != null) parameter("types", typesString)
            parameter("limit", limit)
            parameter("offset", offset)
        }.body()
    }

    suspend fun getStudents(
        query: String? = null,
        batch: String? = null,
        course: String? = null,
        college: String? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<ConsolidatedStudent> {
        return client.get("$BASE/api/students") {
            if (query != null) parameter("q", query)
            if (batch != null) parameter("batch", batch)
            if (course != null) parameter("course", course)
            if (college != null) parameter("college", college)
            parameter("limit", limit)
            parameter("offset", offset)
        }.body()
    }

    suspend fun getStudentDetail(id: String): ConsolidatedStudent {
        return client.get("$BASE/api/students/$id").body()
    }

    suspend fun getStudentExams(id: String): List<ExamAllocationDetail> {
        return client.get("$BASE/api/students/$id/exams").body()
    }

    suspend fun getExams(
        date: String? = null,
        courseId: String? = null,
        semester: String? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<Exam> {
        return client.get("$BASE/api/exams") {
            if (date != null) parameter("date", date)
            if (courseId != null) parameter("courseId", courseId)
            if (semester != null) parameter("semester", semester)
            parameter("limit", limit)
            parameter("offset", offset)
        }.body()
    }

    suspend fun getExamDetail(id: String): Exam {
        return client.get("$BASE/api/exams/$id").body()
    }

    suspend fun getFaculty(
        query: String? = null,
        departmentId: String? = null,
        limit: Int = 50,
        offset: Int = 0
    ): List<Faculty> {
        return client.get("$BASE/api/faculty") {
            if (query != null) parameter("q", query)
            if (departmentId != null) parameter("departmentId", departmentId)
            parameter("limit", limit)
            parameter("offset", offset)
        }.body()
    }

    suspend fun getFacultyDetail(id: String): Faculty {
        return client.get("$BASE/api/faculty/$id").body()
    }

    suspend fun getFacultyDuties(id: String): List<InvigilationDuty> {
        return client.get("$BASE/api/faculty/$id/duties").body()
    }

    suspend fun getRooms(building: String? = null): List<Room> {
        return client.get("$BASE/api/rooms") {
            if (building != null) parameter("building", building)
        }.body()
    }

    suspend fun getRoomDetail(id: String): Room {
        return client.get("$BASE/api/rooms/$id").body()
    }

    suspend fun getRoomSchedule(id: String): List<RoomSlot> {
        return client.get("$BASE/api/rooms/$id/schedule").body()
    }

    suspend fun getCourses(collegeId: String? = null, query: String? = null): List<Course> {
        return client.get("$BASE/api/courses") {
            if (collegeId != null) parameter("collegeId", collegeId)
            if (query != null) parameter("q", query)
        }.body()
    }

    suspend fun getCourseDetail(id: String): Course {
        return client.get("$BASE/api/courses/$id").body()
    }

    suspend fun getDepartments(): List<Department> {
        return client.get("$BASE/api/departments").body()
    }

    suspend fun getDepartmentDetail(id: String): Department {
        return client.get("$BASE/api/departments/$id").body()
    }

    suspend fun getColleges(): List<College> {
        return client.get("$BASE/api/colleges").body()
    }

    suspend fun getCollegeDetail(id: String): CollegeDetail {
        return client.get("$BASE/api/colleges/$id").body()
    }
}
