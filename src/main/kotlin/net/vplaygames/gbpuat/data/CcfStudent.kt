package net.vplaygames.gbpuat.data

data class CcfStudent(
    val ccfId: String,
    val name: String,
    val college: String,
    val degree: String,
    val department: String? = null,
    val batch: Int,
    val year: Int,
    val advisor: String,
    val hostel: String,
    val room: Long,
    val email: String,
    val phoneNo: Long,
    val img: String
) : Resource(ccfId)
