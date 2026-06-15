package net.vplaygames.gbpuat.data

data class Course(
    override val id: String,
    var name: String? = null,
    var facultyId: String? = null,
    var collegeId: String? = null,
    var studentCount: Int = 0,
    val exams: MutableList<String> = mutableListOf()
) : Resource(id)