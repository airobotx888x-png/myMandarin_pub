package com.example.mymandarin

/** Ordered back-navigation decisions for transient UI and the main destinations. */
internal enum class BackAction {
    DISMISS_FAVORITE_PICKER,
    CLOSE_MAP,
    DISMISS_DIALOG,
    CLOSE_SUBSCREEN,
    RETURN_TO_TRANSLATE,
    NONE
}

/**
 * Resolves Android Back in the same order as the visible UI layers:
 * favorite picker, map, confirmation dialog, full-screen subpage, then main tab.
 * Kept free of Android dependencies so the priority can be unit-tested.
 */
internal fun resolveBackAction(
    favoritePickerVisible: Boolean,
    mapVisible: Boolean,
    dialogVisible: Boolean,
    subScreenVisible: Boolean,
    mainTabIsTranslate: Boolean
): BackAction = when {
    favoritePickerVisible -> BackAction.DISMISS_FAVORITE_PICKER
    mapVisible -> BackAction.CLOSE_MAP
    dialogVisible -> BackAction.DISMISS_DIALOG
    subScreenVisible -> BackAction.CLOSE_SUBSCREEN
    !mainTabIsTranslate -> BackAction.RETURN_TO_TRANSLATE
    else -> BackAction.NONE
}


/** Snapshot of navigation layers that must not leak between main destinations. */
internal data class MainNavigationSnapshot(
    val tab: MainTab,
    val subScreenVisible: Boolean = false,
    val dialogVisible: Boolean = false,
    val mapVisible: Boolean = false,
    val favoritePickerVisible: Boolean = false
)

/**
 * A deliberate main-tab selection starts a clean destination. This avoids returning
 * to a tab with a stale dialog, map, full-screen page, or favorite picker still open.
 */
internal fun selectMainTab(
    current: MainNavigationSnapshot,
    destination: MainTab
): MainNavigationSnapshot = current.copy(
    tab = destination,
    subScreenVisible = false,
    dialogVisible = false,
    mapVisible = false,
    favoritePickerVisible = false
)
