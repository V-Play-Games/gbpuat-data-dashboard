package net.vplaygames.gbpuat.search

import kotlinx.serialization.Serializable

enum class SearchResultType {
    STUDENT, EXAM, FACULTY, ROOM, COURSE, DEPARTMENT, COLLEGE
}

@Serializable
data class SearchResult(
    val type: SearchResultType,
    val id: String,
    val title: String,      // display name / primary label
    val subtitle: String?,  // secondary info (e.g. department, building)
)
