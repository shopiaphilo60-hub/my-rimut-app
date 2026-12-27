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
    fun catalogEntriesUseOnlyVerifiedArchiveOrgHttpsUrlsAndHonestStatus() {
        val entries = BahtsulLegalCatalogSeeder.verifiedEntries
        assertTrue("Catalog should contain substantial verified entries", entries.size >= 50)

        entries.forEach { e ->
            assertTrue("titleLatin blank for $e", e.titleLatin.trim().length >= 2)
            assertTrue("authorName blank for ${e.titleLatin}", e.authorName.trim().isNotEmpty())
            assertTrue("Invalid fanIlmu ${e.fanIlmu} for ${e.titleLatin}", e.fanIlmu in BahtsulFanIlmu.all)
            assertTrue("Invalid mazhab ${e.mazhab} for ${e.titleLatin}", e.mazhab in allowedMazhab)
            assertTrue(
                "URL must be https://archive.org/details/... for ${e.titleLatin}: ${e.sourceUrl}",
                e.sourceUrl.startsWith("https://archive.org/details/")
            )
            assertEquals(
                "Status must honestly be SOURCE_LINKED for ${e.titleLatin}",
                KitabSourceStatus.SOURCE_LINKED.code,
                e.sourceStatus
            )
            assertEquals("Unindexed catalog entry must have 0 chunks for ${e.titleLatin}", 0, e.chunkCount)
        }
    }

    @Test
    fun catalogHasNoDuplicateChecksumsOrDocIdsOrUrls() {
        val entries = BahtsulLegalCatalogSeeder.verifiedEntries
        val checksums = entries.map { BahtsulLegalCatalogSeeder.deterministicChecksum(it) }
        val docIds = entries.map { BahtsulLegalCatalogSeeder.deterministicDocId(it) }
        val urls = entries.map { it.sourceUrl }

        assertEquals("Duplicate checksums detected in catalog", entries.size, checksums.toSet().size)
        assertEquals("Duplicate docIds detected in catalog", entries.size, docIds.toSet().size)
        assertEquals("Duplicate sourceUrls detected in catalog", entries.size, urls.toSet().size)
    }

    @Test
    fun catalogCoversAllFourMazhab() {
        val mazhabs = BahtsulLegalCatalogSeeder.verifiedEntries.map { it.mazhab }.toSet()
        assertTrue("SYAFIYYAH missing", "SYAFIYYAH" in mazhabs)
        assertTrue("HANAFIYAH missing", "HANAFIYAH" in mazhabs)
        assertTrue("MALIKIYAH missing", "MALIKIYAH" in mazhabs)
        assertTrue("HANABILAH missing", "HANABILAH" in mazhabs)
    }
}
