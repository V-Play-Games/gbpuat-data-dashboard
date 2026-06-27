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

@Serializable
data class SearchRequest(
    val query: String,
    val types: Set<SearchResultType>? = null,  // null = search all
    val limit: Int = 20,
    val offset: Int = 0,
)
