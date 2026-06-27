package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

@Serializable
data class CcfStudent(
    val name: String,
    val college: String,
    val degree: String,
    val department: String,
    val batch: Int,
    val year: Int,
    val advisor: String,
    val hostel: String,
    val room: Int,
    val email: String,
    val phoneNo: Long,
    val ccfId: String,
    val img: String
)
