package net.vplaygames.gbpuat.data

data class Room(
    override val id: String,
    val name: String,
    var building: String? = null,
    var capacityEstimate: Int = 0
) : Resource(id)
