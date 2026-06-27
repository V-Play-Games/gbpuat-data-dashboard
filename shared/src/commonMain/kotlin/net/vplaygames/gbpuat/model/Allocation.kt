package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

@Serializable
data class Allocation(
    val roomId: String,
    val invigilator: String,
    val studentIds: List<String> = emptyList(),
    val compartmentStudentIds: List<String> = emptyList()
)
