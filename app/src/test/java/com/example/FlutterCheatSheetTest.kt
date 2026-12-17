package com.example

import com.example.data.curriculum.CheatSheetCategory
import com.example.data.curriculum.CurriculumSearchEngine
import com.example.data.curriculum.CurriculumSearchResult
import com.example.data.curriculum.FlutterCheatSheetCatalog
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.SearchResultType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FlutterCheatSheetTest {

    @Test
    fun catalogHas24UniqueItemsCoveringAllCategoriesAndValidFlutterLessons() {
        val items = FlutterCheatSheetCatalog.allItems
        assertEquals(24, items.size)
        assertEquals(items.size, items.map { it.id }.toSet().size)

        CheatSheetCategory.entries.forEach { category ->
            assertTrue(
                "Missing cheat sheet items for category ${category.name}",
                items.any { it.category == category }
            )
        }

        val validFlutterLessonIds = FlutterCurriculum.allLessons.map { it.id }.toSet()

        items.forEach { item ->
            assertTrue(item.name.isNotBlank())
            assertTrue(item.summaryAr.isNotBlank())
            assertTrue(item.whenToUseAr.isNotBlank())
            assertTrue(item.proTipAr.isNotBlank())
            assertTrue(item.keyProperties.isNotEmpty())
            assertTrue(item.codeSnippet.isNotBlank())
            item.linkedLessonId?.let { linkedId ->
                assertTrue(
                    "Cheat sheet item ${item.id} references unknown Flutter lesson '$linkedId'",
                    linkedId in validFlutterLessonIds
                )
            }
        }
    }

    @Test
    fun catalogFilterSupportsCategoryBookmarksAndArabicEnglishQueries() {
        val sliverItems = FlutterCheatSheetCatalog.filter(query = "Sliver")
        assertTrue(sliverItems.any { it.id == "wcs_5" })

        val propMatch = FlutterCheatSheetCatalog.filter(query = "mainAxisAlignment")
        assertTrue(propMatch.any { it.id == "wcs_1" })

        val arabicNormalized = FlutterCheatSheetCatalog.filter(query = "التخطيط")
        assertTrue(arabicNormalized.isNotEmpty())

        val layoutOnly = FlutterCheatSheetCatalog.filter(
            query = "",
            category = CheatSheetCategory.LAYOUT
        )
        assertEquals(5, layoutOnly.size)
        assertTrue(layoutOnly.all { it.category == CheatSheetCategory.LAYOUT })

        val bookmarked = FlutterCheatSheetCatalog.filter(
            query = "",
            onlyBookmarked = true,
            bookmarkedIds = setOf("wcs_5", "wcs_17")
        )
        assertEquals(setOf("wcs_5", "wcs_17"), bookmarked.map { it.id }.toSet())

        assertNotNull(FlutterCheatSheetCatalog.findById("wcs_23"))
    }

    @Test
    fun globalSearchIncludesCheatSheetMatches() {
        val goRouterResults = CurriculumSearchEngine.search(
            query = "GoRouter",
            filterType = SearchResultType.CHEAT_SHEET
        )
        assertTrue(goRouterResults.isNotEmpty())
        assertTrue(goRouterResults.all { it is CurriculumSearchResult.CheatSheetMatch })
        assertTrue(goRouterResults.any { (it as CurriculumSearchResult.CheatSheetMatch).item.id == "wcs_21" })

        val combinedRepaint = CurriculumSearchEngine.search("RepaintBoundary")
        assertTrue(combinedRepaint.any { it.type == SearchResultType.CHEAT_SHEET })
    }
}
