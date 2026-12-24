package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Test

class AppThemeLabelTest {
    @Test
    fun themeLabelsUseConsistentTitleCaseAndSpacing() {
        assertEquals("China Red", AppTheme.CHINA_FLAG.label)
        assertEquals("Black", AppTheme.BLACK.label)
        assertEquals("Green", AppTheme.EMERALD.label)
        assertEquals("Blue", AppTheme.PETROL.label)
    }
}
