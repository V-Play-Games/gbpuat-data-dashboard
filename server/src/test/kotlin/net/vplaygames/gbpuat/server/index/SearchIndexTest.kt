package net.vplaygames.gbpuat.server.index

import kotlin.test.Test
import kotlin.test.assertEquals
import net.vplaygames.gbpuat.search.SearchResult
import net.vplaygames.gbpuat.search.SearchResultType
import net.vplaygames.gbpuat.server.index.SearchIndex
import net.vplaygames.gbpuat.server.index.PrefixTrie

class SearchIndexTest {
    @Test
    fun testPrefixTrieInsertAndSearch() {
        val trie = PrefixTrie()
        val result = SearchResult(
            type = SearchResultType.STUDENT,
            id = "1",
            title = "Test Student",
            subtitle = null
        )
        trie.insert("test", result)
        
        val found = trie.search("te", null)
        assertEquals(1, found.size)
        assertEquals("1", found[0].id)
    }

    @Test
    fun testSearchIndexInitialState() {
        // Just verify SearchIndex object is loaded and responds
        val results = SearchIndex.trie.search("test", null)
        assertEquals(0, results.size)
    }
}
