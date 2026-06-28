package net.vplaygames.gbpuat.server.data

import kotlinx.serialization.json.Json
import net.vplaygames.gbpuat.model.College
import net.vplaygames.gbpuat.model.ConsolidatedStudent
import net.vplaygames.gbpuat.model.Course
import net.vplaygames.gbpuat.model.Department
import net.vplaygames.gbpuat.model.Exam
import net.vplaygames.gbpuat.model.Faculty
import net.vplaygames.gbpuat.model.Room
import java.io.File

object DataStore {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    lateinit var colleges: List<College>
        private set
    lateinit var departments: List<Department>
        private set
    lateinit var faculties: List<Faculty>
        private set
    lateinit var courses: List<Course>
        private set
    lateinit var rooms: List<Room>
        private set
    lateinit var exams: List<Exam>
        private set
    lateinit var students: List<ConsolidatedStudent>
        private set

    fun load(dataDirPath: String = ".data") {
        val dataDir = findDataDirectory(dataDirPath)
        println("Loading data from: ${dataDir.absolutePath}")

        colleges = decodeFile(File(dataDir, "colleges.json"))
        departments = decodeFile(File(dataDir, "departments.json"))
        faculties = decodeFile(File(dataDir, "faculties.json"))
        courses = decodeFile(File(dataDir, "courses.json"))
        rooms = decodeFile(File(dataDir, "rooms.json"))
        exams = decodeFile(File(dataDir, "exams.json"))
        students = decodeFile(File(dataDir, "consolidated_students.json"))

        println("=== Data Loading Complete ===")
        println("Colleges loaded: ${colleges.size}")
        println("Departments loaded: ${departments.size}")
        println("Faculties loaded: ${faculties.size}")
        println("Courses loaded: ${courses.size}")
        println("Rooms loaded: ${rooms.size}")
        println("Exams loaded: ${exams.size}")
        println("Students loaded: ${students.size}")
    }

    private inline fun <reified T> decodeFile(file: File): List<T> {
        if (!file.exists()) {
            println("Warning: File ${file.name} not found.")
            return emptyList()
        }
        return try {
            json.decodeFromString<List<T>>(file.readText())
        } catch (e: Exception) {
            println("Error parsing file ${file.name}: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    private fun findDataDirectory(path: String): File {
        var dir = File(path)
        if (dir.exists() && dir.isDirectory) return dir
        dir = File("../$path")
        if (dir.exists() && dir.isDirectory) return dir
        dir = File("server/$path")
        if (dir.exists() && dir.isDirectory) return dir
        // Fallback to absolute paths or throw
        throw IllegalArgumentException("Data directory '$path' not found. Current path: ${File(".").absolutePath}")
    }
}
