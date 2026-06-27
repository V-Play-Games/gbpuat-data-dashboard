package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

@Serializable
data class Faculty(
    val id: String,
    val name: String,
    val departmentId: String? = null,
    val exams: List<String> = emptyList()
)
