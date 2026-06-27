package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

@Serializable
data class ExamSlot(
    val name: String,
    val start: String,
    val end: String
)
