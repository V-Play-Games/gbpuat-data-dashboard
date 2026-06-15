package net.vplaygames.gbpuat.data

data class ConsolidatedStudent(
    // IFMS details
    val studentId: Int,
    val name: String,
    val batch: String,
    val course: String,
    val lastSem: String,

    // Flattened Student (Person) details
    val exams: MutableList<String> = mutableListOf(),
    val compartmentExams: MutableList<String> = mutableListOf(),

    // Flattened CCF details (all nullable/optional)
    val ccfId: String? = null,
    val college: String? = null,
    val advisor: String? = null,
    val email: String? = null,
    val phoneNo: Long? = null,
    val img: String? = null
) : Resource(studentId.toString()) {
    companion object {
        fun from(
            ifmsStudent: IfmsStudent,
            student: Student,
            ccfStudent: CcfStudent? = null
        ): ConsolidatedStudent {
            return ConsolidatedStudent(
                studentId = ifmsStudent.studentId,
                name = ifmsStudent.name,
                batch = ifmsStudent.batch,
                course = ifmsStudent.course,
                lastSem = ifmsStudent.lastSem,
                exams = student.exams,
                compartmentExams = student.compartmentExams,
                ccfId = ccfStudent?.ccfId,
                advisor = ccfStudent?.advisor,
                email = ccfStudent?.email,
                phoneNo = ccfStudent?.phoneNo,
                img = ccfStudent?.img
            )
        }
    }
}