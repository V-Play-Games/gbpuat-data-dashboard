package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class IfmsStudent(
    @SerialName("id")
    val studentId: Int,
    val name: String,
    val batch: String,
    val course: String,
    val lastSem: String
)
