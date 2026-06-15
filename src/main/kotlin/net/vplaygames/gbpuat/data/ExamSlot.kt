package net.vplaygames.gbpuat.data

import java.time.LocalTime

data class ExamSlot(
    val name: String,
    val start: LocalTime,
    val end: LocalTime
)
