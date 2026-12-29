package com.example.bahtsul

import com.example.bahtsul.data.BahtsulFanIlmu
import com.example.bahtsul.data.BahtsulLegalCatalogSeeder
import com.example.bahtsul.data.KitabSourceStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BahtsulLegalCatalogTest {

    private val allowedMazhab = setOf(
        "SYAFIYYAH",
        "HANAFIYAH",
        "MALIKIYAH",
        "HANABILAH",
        "LINTAS_MAZHAB",
        "UMUM"
    )

    @Test
    fun fullCatalogExceeds300BooksAcrossAll12FanIlmuWithHonestStatuses() {
        val entries = BahtsulLegalCatalogSeeder.allCatalogEntries
        assertTrue("Full catalog must contain at least 300 books, got ${entries.size}", entries.size >= 300)
        assertEquals("Exact 12 fan ilmu required", 12, BahtsulFanIlmu.twelveFan.size)

        entries.forEach { e ->
            assertTrue("titleLatin blank for $e", e.titleLatin.trim().length >= 2)
            assertTrue("authorName blank for ${e.titleLatin}", e.authorName.trim().isNotEmpty())
            assertTrue("Invalid fanIlmu ${e.fanIlmu} for ${e.titleLatin}", e.fanIlmu in BahtsulFanIlmu.all)
            assertTrue("Invalid mazhab ${e.mazhab} for ${e.titleLatin}", e.mazhab in allowedMazhab)
            assertEquals("Unindexed catalog entry must have 0 chunks for ${e.titleLatin}", 0, e.chunkCount)

            when (e.sourceStatus) {
                KitabSourceStatus.SOURCE_LINKED.code -> assertTrue(
                    "SOURCE_LINKED must use verified https://archive.org/details/... URL for ${e.titleLatin}: ${e.sourceUrl}",
                    e.sourceUrl.startsWith("https://archive.org/details/")
                )
                KitabSourceStatus.METADATA_ONLY.code -> assertEquals(
                    "METADATA_ONLY must not have a fake sourceUrl for ${e.titleLatin}",
                    "",
                    e.sourceUrl
                )
                else -> throw AssertionError("Unexpected seed status ${e.sourceStatus} for ${e.titleLatin}")
            }
        }

        BahtsulFanIlmu.twelveFan.forEach { fan ->
            val count = entries.count { BahtsulFanIlmu.matchesFan(it.fanIlmu, fan) }
            assertTrue("Fan ilmu $fan has no books", count >= 4)
        }
    }

    @Test
    fun fullCatalogHasNoDuplicateChecksumsOrDocIdsOrNonEmptyUrls() {
        val entries = BahtsulLegalCatalogSeeder.allCatalogEntries
        val checksums = entries.map { BahtsulLegalCatalogSeeder.deterministicChecksum(it) }
        val docIds = entries.map { BahtsulLegalCatalogSeeder.deterministicDocId(it) }
        val urls = entries.map { it.sourceUrl }.filter { it.isNotBlank() }

        assertEquals("Duplicate checksums detected in catalog", entries.size, checksums.toSet().size)
        assertEquals("Duplicate docIds detected in catalog", entries.size, docIds.toSet().size)
        assertEquals("Duplicate non-empty sourceUrls detected in catalog", urls.size, urls.toSet().size)
    }

    @Test
    fun fullCatalogCoversAllFourMazhab() {
        val mazhabs = BahtsulLegalCatalogSeeder.allCatalogEntries.map { it.mazhab }.toSet()
        assertTrue("SYAFIYYAH missing", "SYAFIYYAH" in mazhabs)
        assertTrue("HANAFIYAH missing", "HANAFIYAH" in mazhabs)
        assertTrue("MALIKIYAH missing", "MALIKIYAH" in mazhabs)
        assertTrue("HANABILAH missing", "HANABILAH" in mazhabs)
    }
}
