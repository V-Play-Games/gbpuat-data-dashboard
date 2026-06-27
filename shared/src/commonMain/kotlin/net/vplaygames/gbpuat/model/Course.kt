package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

@Serializable
data class Course(
    val id: String,
    val name: String,
    val facultyId: String,
    val collegeId: String,
    val studentCount: Int,
    val exams: List<String> = emptyList()
)
