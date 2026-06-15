package net.vplaygames.gbpuat.data

data class Allocation(
    val roomId: String,
    var invigilator: String? = null,
    val studentIds: MutableList<String> = mutableListOf(),
    val compartmentStudentIds: MutableList<String> = mutableListOf()
)
