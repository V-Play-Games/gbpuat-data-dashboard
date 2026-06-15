package net.vplaygames.gbpuat.data

import java.time.LocalDate

data class Exam(
    override val id: String,
    val courseId: String,
    var year: String? = null,
    var semester: String? = null,
    val date: LocalDate,
    val slot: ExamSlot,
    val allocations: MutableList<Allocation> = mutableListOf()
) : Resource(id)
