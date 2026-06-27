package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

@Serializable
data class Exam(
    val id: String,
    val courseId: String,
    val year: String,
    val semester: String,
    val date: String,
    val slot: ExamSlot,
    val allocations: List<Allocation> = emptyList()
)
