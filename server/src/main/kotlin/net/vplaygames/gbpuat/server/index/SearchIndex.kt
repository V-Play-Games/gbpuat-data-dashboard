package net.vplaygames.gbpuat.server.index

import net.vplaygames.gbpuat.api.ExamAllocationDetail
import net.vplaygames.gbpuat.api.InvigilationDuty
import net.vplaygames.gbpuat.api.RoomSlot
import net.vplaygames.gbpuat.model.College
import net.vplaygames.gbpuat.model.ConsolidatedStudent
import net.vplaygames.gbpuat.model.Course
import net.vplaygames.gbpuat.model.Department
import net.vplaygames.gbpuat.model.Exam
import net.vplaygames.gbpuat.model.Faculty
import net.vplaygames.gbpuat.model.Room
import net.vplaygames.gbpuat.search.SearchResult
import net.vplaygames.gbpuat.search.SearchResultType
import net.vplaygames.gbpuat.server.data.DataStore
import java.util.TreeMap

class TrieNode {
    val children = HashMap<Char, TrieNode>()
    val results = mutableListOf<SearchResult>()
}

class PrefixTrie {
    val root = TrieNode()

    fun insert(key: String, result: SearchResult) {
        val normalized = key.lowercase().trim()
        if (normalized.isEmpty()) return
        var current = root
        for (char in normalized) {
            current = current.children.getOrPut(char) { TrieNode() }
        }
        // Deduplicate
        if (current.results.none { it.id == result.id && it.type == result.type }) {
            current.results.add(result)
        }
    }

    fun search(prefix: String, types: Set<SearchResultType>?): List<SearchResult> {
        val normalized = prefix.lowercase().trim()
        var current = root
        for (char in normalized) {
            current = current.children[char] ?: return emptyList()
        }

        val collected = mutableSetOf<SearchResult>()
        collectAll(current, collected)

        return if (types == null) {
            collected.toList()
        } else {
            collected.filter { it.type in types }
        }
    }

    private fun collectAll(node: TrieNode, out: MutableSet<SearchResult>) {
        out.addAll(node.results)
        for (child in node.children.values) {
            collectAll(child, out)
        }
    }
}

object SearchIndex {
    val trie = PrefixTrie()

    // Fast O(1) lookups
    val studentsMap = HashMap<String, ConsolidatedStudent>()
    val examsMap = HashMap<String, Exam>()
    val facultyMap = HashMap<String, Faculty>()
    val roomsMap = HashMap<String, Room>()
    val coursesMap = HashMap<String, Course>()
    val departmentsMap = HashMap<String, Department>()
    val collegesMap = HashMap<String, College>()

    // Inverted Indexes for token name searches
    val studentNameInvertedIndex =
        HashMap<String, MutableList<String>>() // token -> list of student IDs
    val facultyNameInvertedIndex =
        HashMap<String, MutableList<String>>() // token -> list of faculty IDs

    // Pre-computed derived lookups
    val studentExamsIndex =
        HashMap<String, MutableList<ExamAllocationDetail>>() // studentId -> list of details
    val facultyDutiesIndex =
        HashMap<String, MutableList<InvigilationDuty>>() // facultyId -> list of duties
    val roomScheduleIndex = HashMap<String, MutableList<RoomSlot>>() // roomId -> list of slots
    val courseExamsIndex = HashMap<String, MutableList<Exam>>() // courseId -> list of exams
    val dateExamsIndex = TreeMap<String, MutableList<Exam>>() // date -> list of exams

    fun init() {
        println("Building search indexes...")

        // 1. Populate basic maps and Trie for quick direct search
        DataStore.colleges.forEach { college ->
            collegesMap[college.id] = college
            trie.insert(
                college.id,
                SearchResult(SearchResultType.COLLEGE, college.id, college.name, null)
            )
            tokenizeAndInsert(
                college.name,
                SearchResult(SearchResultType.COLLEGE, college.id, college.name, null)
            )
        }

        DataStore.departments.forEach { dept ->
            departmentsMap[dept.id] = dept
            trie.insert(
                dept.id,
                SearchResult(SearchResultType.DEPARTMENT, dept.id, dept.name, null)
            )
            tokenizeAndInsert(
                dept.name,
                SearchResult(SearchResultType.DEPARTMENT, dept.id, dept.name, null)
            )
        }

        DataStore.faculties.forEach { faculty ->
            facultyMap[faculty.id] = faculty
            val deptName = departmentsMap[faculty.departmentId]?.name ?: ""
            trie.insert(
                faculty.id,
                SearchResult(SearchResultType.FACULTY, faculty.id, faculty.name, deptName)
            )
            tokenizeAndInsert(
                faculty.name,
                SearchResult(SearchResultType.FACULTY, faculty.id, faculty.name, deptName)
            )

            // Inverted index for multi-word search
            tokenize(faculty.name).forEach { token ->
                facultyNameInvertedIndex.getOrPut(token) { mutableListOf() }.add(faculty.id)
            }
        }

        DataStore.courses.forEach { course ->
            coursesMap[course.id] = course
            val facultyName = facultyMap[course.facultyId]?.name ?: ""
            trie.insert(
                course.id,
                SearchResult(
                    SearchResultType.COURSE,
                    course.id,
                    course.name,
                    "Faculty: $facultyName"
                )
            )
            tokenizeAndInsert(
                course.name,
                SearchResult(
                    SearchResultType.COURSE,
                    course.id,
                    course.name,
                    "Faculty: $facultyName"
                )
            )
            // Also insert course code to trie
            trie.insert(
                course.id,
                SearchResult(
                    SearchResultType.COURSE,
                    course.id,
                    course.name,
                    "Faculty: $facultyName"
                )
            )
        }

        DataStore.rooms.forEach { room ->
            roomsMap[room.id] = room
            trie.insert(
                room.id,
                SearchResult(SearchResultType.ROOM, room.id, room.name, room.building)
            )
            tokenizeAndInsert(
                room.name,
                SearchResult(SearchResultType.ROOM, room.id, room.name, room.building)
            )
            tokenizeAndInsert(
                room.building,
                SearchResult(SearchResultType.ROOM, room.id, room.name, room.building)
            )
        }

        DataStore.students.forEach { student ->
            studentsMap[student.id] = student
            val subtitle = "${student.course} - Batch ${student.batch}"
            trie.insert(
                student.id,
                SearchResult(SearchResultType.STUDENT, student.id, student.name, subtitle)
            )
            tokenizeAndInsert(
                student.name,
                SearchResult(SearchResultType.STUDENT, student.id, student.name, subtitle)
            )

            // Inverted index for multi-word student search
            tokenize(student.name).forEach { token ->
                studentNameInvertedIndex.getOrPut(token) { mutableListOf() }.add(student.id)
            }
        }

        DataStore.exams.forEach { exam ->
            examsMap[exam.id] = exam
            val course = coursesMap[exam.courseId]
            val courseName = course?.name ?: ""
            val subtitle = "$courseName (${exam.semester})"
            trie.insert(
                exam.id,
                SearchResult(SearchResultType.EXAM, exam.id, exam.courseId, subtitle)
            )
            // Also insert by date
            trie.insert(
                exam.date,
                SearchResult(SearchResultType.EXAM, exam.id, exam.courseId, subtitle)
            )

            // Add to course exams index
            courseExamsIndex.getOrPut(exam.courseId) { mutableListOf() }.add(exam)
            // Add to date TreeMap
            dateExamsIndex.getOrPut(exam.date) { mutableListOf() }.add(exam)
        }

        // 2. Pre-compute derived reverse indexes by traversing exams and allocations
        DataStore.exams.forEach { exam ->
            val course = coursesMap[exam.courseId]
            val courseName = course?.name ?: ""

            exam.allocations.forEach { allocation ->
                val room = roomsMap[allocation.roomId]
                val roomName = room?.name ?: ""
                val building = room?.building ?: ""

                val invigilator = facultyMap[allocation.invigilator]
                val invigilatorName = invigilator?.name ?: ""

                val studentCount =
                    allocation.studentIds.size + allocation.compartmentStudentIds.size

                // 2a. Room slot schedule
                roomScheduleIndex.getOrPut(allocation.roomId) { mutableListOf() }.add(
                    RoomSlot(
                        date = exam.date,
                        slot = exam.slot,
                        courseId = exam.courseId,
                        courseName = courseName,
                        invigilatorId = allocation.invigilator,
                        invigilatorName = invigilatorName,
                        studentCount = studentCount
                    )
                )

                // 2b. Faculty duties
                facultyDutiesIndex.getOrPut(allocation.invigilator) { mutableListOf() }.add(
                    InvigilationDuty(
                        examId = exam.id,
                        courseId = exam.courseId,
                        courseName = courseName,
                        date = exam.date,
                        slot = exam.slot,
                        roomId = allocation.roomId,
                        roomName = roomName,
                        studentCount = studentCount
                    )
                )

                // 2c. Student exams allocation reverse mapping
                fun addStudentAllocation(studentId: String, isCompartment: Boolean) {
                    studentExamsIndex.getOrPut(studentId) { mutableListOf() }.add(
                        ExamAllocationDetail(
                            examId = exam.id,
                            courseId = exam.courseId,
                            courseName = courseName,
                            date = exam.date,
                            slot = exam.slot,
                            roomId = allocation.roomId,
                            roomName = roomName,
                            building = building,
                            invigilatorId = allocation.invigilator,
                            invigilatorName = invigilatorName,
                            isCompartment = isCompartment
                        )
                    )
                }

                allocation.studentIds.forEach { studentId ->
                    addStudentAllocation(studentId, isCompartment = false)
                }

                allocation.compartmentStudentIds.forEach { studentId ->
                    addStudentAllocation(studentId, isCompartment = true)
                }
            }
        }

        // Sort schedules chronologically by date and slot name/time
        roomScheduleIndex.values.forEach { schedule ->
            schedule.sortBy { "${it.date} ${it.slot.start}" }
        }
        facultyDutiesIndex.values.forEach { duties ->
            duties.sortBy { "${it.date} ${it.slot.start}" }
        }
        studentExamsIndex.values.forEach { allocations ->
            allocations.sortBy { "${it.date} ${it.slot.start}" }
        }

        println("=== Search Index Building Complete ===")
        println("Trie nodes root children: ${trie.root.children.size}")
        println("Pre-computed room schedules: ${roomScheduleIndex.size}")
        println("Pre-computed faculty duties: ${facultyDutiesIndex.size}")
        println("Pre-computed student schedules: ${studentExamsIndex.size}")
    }

    fun searchInvertedIndex(
        query: String,
        invertedIndex: Map<String, List<String>>
    ): Set<String> {
        if (query.isBlank()) return emptySet()
        val queryTokens = query.lowercase().split(Regex("[^a-zA-Z0-9]+")).filter { it.isNotEmpty() }
        var matchingIds: Set<String>? = null
        for (token in queryTokens) {
            val matchedTokenIds = invertedIndex.entries
                .filter { it.key.startsWith(token) }
                .flatMap { it.value }
                .toSet()

            matchingIds = if (matchingIds == null) {
                matchedTokenIds
            } else {
                matchingIds.intersect(matchedTokenIds)
            }
            if (matchingIds.isEmpty()) break
        }
        return matchingIds ?: emptySet()
    }

    private fun tokenize(text: String): List<String> {
        return text.lowercase()
            .split(Regex("[^a-zA-Z0-9]+"))
            .filter { it.length >= 2 }
    }

    private fun tokenizeAndInsert(text: String, result: SearchResult) {
        tokenize(text).forEach { token ->
            trie.insert(token, result)
        }
    }
}
