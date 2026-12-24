package com.example.mymandarin

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationBackTest {
    @Test
    fun favoritePickerHasHighestOverlayPriority() {
        assertEquals(
            BackAction.DISMISS_FAVORITE_PICKER,
            resolveBackAction(true, true, true, true, false)
        )
    }

    @Test
    fun mapClosesBeforeDialogAndSubscreen() {
        assertEquals(
            BackAction.CLOSE_MAP,
            resolveBackAction(false, true, true, true, false)
        )
    }

    @Test
    fun dialogClosesBeforeSubscreen() {
        assertEquals(
            BackAction.DISMISS_DIALOG,
            resolveBackAction(false, false, true, true, false)
        )
    }

    @Test
    fun subScreenClosesBeforeReturningToMainTranslateTab() {
        assertEquals(
            BackAction.CLOSE_SUBSCREEN,
            resolveBackAction(false, false, false, true, false)
        )
    }

    @Test
    fun nonHomeTabReturnsToTranslate() {
        assertEquals(
            BackAction.RETURN_TO_TRANSLATE,
            resolveBackAction(false, false, false, false, false)
        )
    }

    @Test
    fun translateTabLeavesSystemBackUnconsumed() {
        assertEquals(
            BackAction.NONE,
            resolveBackAction(false, false, false, false, true)
        )
    }

    @Test
    fun selectingAnotherTabClearsTransientNavigationLayers() {
        val selected = selectMainTab(
            MainNavigationSnapshot(
                tab = MainTab.TRANSLATE,
                subScreenVisible = true,
                dialogVisible = true,
                mapVisible = true,
                favoritePickerVisible = true
            ),
            MainTab.HISTORY
        )

        assertEquals(MainNavigationSnapshot(tab = MainTab.HISTORY), selected)
    }

    @Test
    fun reselectingCurrentTabAlsoDismissesStaleOverlays() {
        val selected = selectMainTab(
            MainNavigationSnapshot(
                tab = MainTab.CATEGORY,
                mapVisible = true,
                favoritePickerVisible = true
            ),
            MainTab.CATEGORY
        )

        assertEquals(MainNavigationSnapshot(tab = MainTab.CATEGORY), selected)
    }

    @Test
    fun eachTransientLayerCanBeDismissedIndependently() {
        assertEquals(BackAction.DISMISS_FAVORITE_PICKER, resolveBackAction(true, false, false, false, true))
        assertEquals(BackAction.CLOSE_MAP, resolveBackAction(false, true, false, false, true))
        assertEquals(BackAction.DISMISS_DIALOG, resolveBackAction(false, false, true, false, true))
        assertEquals(BackAction.CLOSE_SUBSCREEN, resolveBackAction(false, false, false, true, true))
    }

    @Test
    fun dismissingLastTransientLayerReturnsToTranslateWithoutConsumingBack() {
        val afterPickerDismissed = resolveBackAction(false, false, false, false, true)
        assertEquals(BackAction.NONE, afterPickerDismissed)
    }

    @Test
    fun selectingTranslateAlsoClearsEveryTransientLayer() {
        val selected = selectMainTab(
            MainNavigationSnapshot(
                tab = MainTab.MENU,
                subScreenVisible = true,
                dialogVisible = true,
                mapVisible = true,
                favoritePickerVisible = true
            ),
            MainTab.TRANSLATE
        )
        assertEquals(MainNavigationSnapshot(tab = MainTab.TRANSLATE), selected)
    }

}
