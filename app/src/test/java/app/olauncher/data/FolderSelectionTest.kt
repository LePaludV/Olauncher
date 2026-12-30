package app.olauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class FolderSelectionTest {
    private val app = FolderApp("Work", "org.example", "Main", "user1", false, "")
    private val shortcut = app.copy(activityClassName = null, isShortcut = true, shortcutId = "compose")

    @Test fun shortcutsAreScopedByPackageAndProfile() {
        assertNotEquals(shortcut.selectionKey(), shortcut.copy(appPackage = "other").selectionKey())
        assertNotEquals(shortcut.selectionKey(), shortcut.copy(userString = "user2").selectionKey())
    }

    @Test fun activitiesAreDistinctAndLabelsCanChange() {
        assertNotEquals(app.selectionKey(), app.copy(activityClassName = "Other").selectionKey())
        assertEquals(app.selectionKey(), app.copy(appLabel = "Updated").selectionKey())
    }

    @Test fun missingEntriesStaySelectedAndAvailableLabelsRefresh() {
        val renamed = app.copy(appLabel = "Updated")
        val result = mergeFolderSelection(
            listOf(shortcut, app), listOf(renamed), linkedSetOf(shortcut.selectionKey(), app.selectionKey())
        )
        assertEquals(listOf(shortcut, renamed), result)
    }

    @Test fun explicitDeselectionRemovesAllEntries() {
        assertEquals(emptyList<FolderApp>(), mergeFolderSelection(listOf(app), listOf(app), emptySet()))
    }
}
