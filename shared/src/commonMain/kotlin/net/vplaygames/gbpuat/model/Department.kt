package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

@Serializable
data class Department(
    val id: String,
    val name: String,
    val faculties: List<String> = emptyList()
)
