package net.vplaygames.gbpuat.model

import kotlinx.serialization.Serializable

/**
 * Consolidated student details merging raw academic (IFMS),
 * exam schedule (Student), and profile (CCF) information.
 */
@Serializable
data class ConsolidatedStudent(
    // IFMS details
    val id: String,
    val name: String,
    val batch: String,
    val course: String,
    val lastSem: String,

    // Flattened Student details
    val exams: List<String> = emptyList(),
    val compartmentExams: List<String> = emptyList(),

    // Flattened CCF details
    val ccfId: String? = null,
    val college: String? = null,
    val advisor: String? = null,
    val email: String? = null,
    val phoneNo: Long? = null
) {
    companion object {
        fun from(
            ifmsStudent: IfmsStudent,
            student: Student,
            ccfStudent: CcfStudent? = null
        ): ConsolidatedStudent {
            return ConsolidatedStudent(
                id = ifmsStudent.studentId.toString(),
                name = ifmsStudent.name,
                batch = ifmsStudent.batch,
                course = ifmsStudent.course,
                lastSem = ifmsStudent.lastSem,
                exams = student.exams,
                compartmentExams = student.compartmentExams,
                ccfId = ccfStudent?.ccfId,
                college = ccfStudent?.college,
                advisor = ccfStudent?.advisor,
                email = ccfStudent?.email,
                phoneNo = ccfStudent?.phoneNo
            )
        }
    }
}
