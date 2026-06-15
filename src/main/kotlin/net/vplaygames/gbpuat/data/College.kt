package net.vplaygames.gbpuat.data

data class College(
    override val id: String,
    val name: String
) : Resource(id)
