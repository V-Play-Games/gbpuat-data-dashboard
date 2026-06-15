package net.vplaygames.gbpuat.data

data class Department(
    override val id: String,
    val name: String,
    val faculties: MutableList<String> = mutableListOf()
) : Resource(id)
