package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

@Serializable
data class Room(
    val id: String,
    val name: String,
    val building: String,
    val capacityEstimate: Int
)
