package net.vplaygames.gbpuat.search

import kotlin.test.Test
import kotlin.test.assertEquals
import net.vplaygames.gbpuat.search.SearchResult
import net.vplaygames.gbpuat.search.SearchResultType
import net.vplaygames.gbpuat.search.SearchRequest

class SearchResultTest {
    @Test
    fun testSearchResultCreation() {
        val result = SearchResult(
            type = SearchResultType.STUDENT,
            id = "123",
            title = "John Doe",
            subtitle = "CS"
        )
        assertEquals(SearchResultType.STUDENT, result.type)
        assertEquals("123", result.id)
        assertEquals("John Doe", result.title)
        assertEquals("CS", result.subtitle)
    }

    @Test
    fun testSearchRequestCreation() {
        val request = SearchRequest(
            query = "John",
            types = setOf(SearchResultType.STUDENT),
            limit = 10,
            offset = 5
        )
        assertEquals("John", request.query)
        assertEquals(setOf(SearchResultType.STUDENT), request.types)
        assertEquals(10, request.limit)
        assertEquals(5, request.offset)
    }
}
