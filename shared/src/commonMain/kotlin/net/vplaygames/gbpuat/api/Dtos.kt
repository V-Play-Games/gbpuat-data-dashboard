package net.vplaygames.gbpuat.api

import kotlinx.serialization.Serializable
import net.vplaygames.gbpuat.model.ExamSlot

@Serializable
data class ExamAllocationDetail(
    val examId: String,
    val courseId: String,
    val courseName: String,
    val date: String,
    val slot: ExamSlot,
    val roomId: String,
    val roomName: String,
    val building: String,
    val invigilatorId: String?,
    val invigilatorName: String?,
    val isCompartment: Boolean
)

@Serializable
data class InvigilationDuty(
    val examId: String,
    val courseId: String,
    val courseName: String,
    val date: String,
    val slot: ExamSlot,
    val roomId: String,
    val roomName: String,
    val studentCount: Int
)

@Serializable
data class RoomSlot(
    val date: String,
    val slot: ExamSlot,
    val courseId: String,
    val courseName: String,
    val invigilatorId: String?,
    val invigilatorName: String?,
    val studentCount: Int
)

@Serializable
data class CollegeDetail(
    val id: String,
    val name: String,
    val departments: List<String>, // list of department IDs
    val totalDepartments: Int,
    val totalFaculty: Int,
    val totalCourses: Int,
    val totalStudents: Int
)
