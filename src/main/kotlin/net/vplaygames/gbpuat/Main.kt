package net.vplaygames.gbpuat

import com.fasterxml.jackson.core.util.DefaultIndenter
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter
import com.fasterxml.jackson.core.util.Separators
import com.fasterxml.jackson.core.util.Separators.Spacing
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import net.vplaygames.gbpuat.data.*
import java.io.File

fun main() {
    println("=== Pantnagar Data Processor ===")

    val dataDir = File(".data")
    if (!dataDir.exists() || !dataDir.isDirectory) {
        println("Error: Directory .data not found at root.")
        return
    }

    val prettyPrinter = DefaultPrettyPrinter(
        Separators.createDefaultInstance().withObjectFieldValueSpacing(Spacing.AFTER)
    ).apply {
        indentArraysWith(DefaultIndenter.SYSTEM_LINEFEED_INSTANCE)
        indentObjectsWith(DefaultIndenter.SYSTEM_LINEFEED_INSTANCE)
    }

    val mapper: ObjectMapper = jacksonObjectMapper()
        .registerModule(JavaTimeModule())
        .setDefaultPrettyPrinter(prettyPrinter)
        .enable(SerializationFeature.INDENT_OUTPUT)
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

    // Load JSON files helper
    fun <T> loadJson(fileName: String, block: () -> T): T? {
        val file = File(dataDir, fileName)
        if (!file.exists()) {
            println("Warning: ${file.name} does not exist.")
            return null
        }
        return try {
            block()
        } catch (e: Exception) {
            println("Error parsing ${file.name}: ${e.message}")
            null
        }
    }

    println("\nLoading reference and schedule data...")
    val colleges: List<College> =
        loadJson("colleges.json") { mapper.readValue(File(dataDir, "colleges.json")) } ?: emptyList()
    val courses: List<Course> =
        loadJson("courses.json") { mapper.readValue(File(dataDir, "courses.json")) } ?: emptyList()
    val departments: List<Department> =
        loadJson("departments.json") { mapper.readValue(File(dataDir, "departments.json")) } ?: emptyList()
    val exams: List<Exam> = loadJson("exams.json") { mapper.readValue(File(dataDir, "exams.json")) } ?: emptyList()
    val faculties: List<Faculty> =
        loadJson("faculties.json") { mapper.readValue(File(dataDir, "faculties.json")) } ?: emptyList()
    val rooms: List<Room> = loadJson("rooms.json") { mapper.readValue(File(dataDir, "rooms.json")) } ?: emptyList()
    val students: List<Student> =
        loadJson("students.json") { mapper.readValue(File(dataDir, "students.json")) } ?: emptyList()

    println("Colleges: ${colleges.size}")
    println("Courses: ${courses.size}")
    println("Departments: ${departments.size}")
    println("Exams: ${exams.size}")
    println("Faculties: ${faculties.size}")
    println("Rooms: ${rooms.size}")
    println("Students (Schedule): ${students.size}")

    println("\nLoading IFMS and CCF data...")
    val ifmsStudents: List<IfmsStudent> =
        loadJson("ifms.json") { mapper.readValue(File(dataDir, "ifms.json")) } ?: emptyList()
    val ccfStudents: List<CcfStudent> =
        loadJson("ccf.json") { mapper.readValue(File(dataDir, "ccf.json")) } ?: emptyList()

    println("IFMS Students: ${ifmsStudents.size}")
    println("CCF Students: ${ccfStudents.size}")

    println("\nProcessing consolidation...")

    // Map existing schedule students by id
    val studentsMap = students.associateBy { it.id }

    // Map CCF students by their extracted numeric student ID
    val ccfMap = ccfStudents.associateBy { student ->
        student.ccfId
            .filter { it.isDigit() }
            .toInt()
    }

    var matchedCcfCount = 0
    var matchedScheduleCount = 0

    val consolidatedStudents = ifmsStudents.map { ifmsStudent ->
        val studentIdString = ifmsStudent.studentId.toString()

        // Find matching Student from Person/Student
        val student = studentsMap[studentIdString]
        if (student != null) {
            matchedScheduleCount++
        }
        val finalStudent = student ?: Student(id = studentIdString)

        // Find matching CcfStudent
        val ccfStudent = ccfMap[ifmsStudent.studentId]
        if (ccfStudent != null) {
            matchedCcfCount++
        }

        ConsolidatedStudent.from(ifmsStudent, finalStudent, ccfStudent)
    }

    println("Consolidation summary:")
    println("Total Consolidated Students: ${consolidatedStudents.size}")
    println(
        "Matched with CCF details: $matchedCcfCount (${
            String.format(
                "%.2f",
                matchedCcfCount.toFloat() / ifmsStudents.size * 100
            )
        }%)"
    )
    println(
        "Matched with Schedule details: $matchedScheduleCount (${
            String.format(
                "%.2f",
                matchedScheduleCount.toFloat() / ifmsStudents.size * 100
            )
        }%)"
    )

    // Write consolidated students to json
    val outputFile = File(dataDir, "consolidated_students.json")
    try {
        mapper.writeValue(outputFile, consolidatedStudents)
        println("Successfully saved consolidated students to ${outputFile.path} (${outputFile.length() / 1024} KB)")
    } catch (e: Exception) {
        println("Error writing output file: ${e.message}")
    }
}
