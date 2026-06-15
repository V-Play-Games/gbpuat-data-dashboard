package net.vplaygames.gbpuat.data

data class ScheduleDatabase(
    val colleges: ResourceMap<College> = ResourceMap(),
    val courses: ResourceMap<Course> = ResourceMap(),
    val exams: ResourceMap<Exam> = ResourceMap(),
    val students: ResourceMap<Student> = ResourceMap(),
    val faculties: ResourceMap<Faculty> = ResourceMap(),
    val rooms: ResourceMap<Room> = ResourceMap(),
    val departments: ResourceMap<Department> = ResourceMap()
)
