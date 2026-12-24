package com.example.mymandarin.nllb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NllbModelCatalogTest {
    @Test fun modelFilesArePinnedAndHaveSha256Digests() {
        assertEquals(6, NllbModelCatalog.FILES.size)
        assertTrue(NllbModelCatalog.FILES.all { it.sha256.matches(Regex("[0-9a-f]{64}")) })
        assertTrue(NllbModelCatalog.TOTAL_BYTES in 650_000_000L..700_000_000L)
        assertEquals("CC-BY-NC-4.0", NllbModelCatalog.LICENSE_NAME)
    }
}
