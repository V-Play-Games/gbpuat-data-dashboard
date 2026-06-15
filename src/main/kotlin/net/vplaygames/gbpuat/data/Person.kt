package net.vplaygames.gbpuat.data

sealed class Person(override val id: String, open val exams: MutableList<String>) : Resource(id)

data class Student(
    override val id: String,
    override val exams: MutableList<String> = mutableListOf(),
    val compartmentExams: MutableList<String> = mutableListOf()
) : Person(id, exams)

data class Faculty(
    override val id: String,
    val name: String,
    var departmentId: String? = null,
    override val exams: MutableList<String> = mutableListOf()
) : Person(id, exams)
