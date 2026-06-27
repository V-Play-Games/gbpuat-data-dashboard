package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

/** Raw Student schedule record (from students.json). */
@Serializable
data class Student(
    val id: String,
    val exams: List<String> = emptyList(),
    val compartmentExams: List<String> = emptyList()
)
