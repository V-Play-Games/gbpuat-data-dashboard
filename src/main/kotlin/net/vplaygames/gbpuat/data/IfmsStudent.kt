package net.vplaygames.gbpuat.data

import com.fasterxml.jackson.annotation.JsonProperty

data class IfmsStudent(
    @param:JsonProperty("id")
    val studentId: Int,
    val name: String,
    val batch: String,
    val course: String,
    val lastSem: String
) : Resource(studentId.toString())
