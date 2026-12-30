package app.olauncher

import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.espresso.matcher.RootMatchers.isDialog
import app.olauncher.data.FolderApp
import app.olauncher.data.Prefs
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FolderTest {
    private lateinit var prefs: Prefs

    @Before fun prepare() {
        check(BuildConfig.APPLICATION_ID.endsWith(".foldertest")) { "Use -PisolatedTest" }
        prefs = Prefs(ApplicationProvider.getApplicationContext())
        prefs.firstOpen = false
        prefs.autoShowKeyboard = false
        prefs.saveSlot(1)
    }

    @Test fun everySlotClearsStaleShortcutAndPreservesFolderData() {
        val shortcut = FolderApp("Mail", "example", null, "UserHandle{0}", true, "new")
        for (slot in 1..8) {
            prefs.saveSlot(slot, app = shortcut)
            assertTrue(prefs.getIsShortcut(slot))
            prefs.saveSlot(slot, folder = listOf(shortcut), name = "Inbox")
            assertFalse(prefs.getIsShortcut(slot))
            assertEquals("", prefs.getShortcutId(slot))
            assertEquals("", prefs.getAppPackage(slot))
            assertEquals(listOf(shortcut), prefs.getFolderApps(slot))
            assertEquals("Inbox", prefs.getAppName(slot))
            prefs.saveSlot(slot)
            assertFalse(prefs.getIsFolder(slot))
            assertEquals("", prefs.getAppName(slot))
        }
    }

    @Test fun editingKeepsUnavailableAppsAndTheFolderName() {
        val missing = FolderApp("Offline", "example.offline", "Main", "UserHandle{12}", false, "")
        prefs.saveSlot(1, folder = listOf(missing), name = "Work")
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.homeApp1)).perform(longClick())
            onView(withId(R.id.tvFolder)).inRoot(isDialog()).perform(click())
            onView(withId(R.id.tvFolderDone)).perform(click())
            assertEquals(listOf(missing), prefs.getFolderApps(1))
            onView(withId(R.id.homeApp1)).check(matches(withText("Work"))).perform(click())
            onView(withText("Offline")).inRoot(isDialog()).perform(click())
            assertEquals(listOf(missing), prefs.getFolderApps(1))
        }
    }

    @Test fun createRecreateRenameAndRemoveFolder() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.homeApp1)).perform(longClick())
            onView(withId(R.id.tvFolder)).inRoot(isDialog()).perform(click())
            scenario.onActivity {
                val list = it.findViewById<RecyclerView>(R.id.recyclerView)
                for (position in 0..1) {
                    val row = requireNotNull(list.findViewHolderForAdapterPosition(position))
                    row.itemView.findViewById<TextView>(R.id.appTitle).performClick()
                }
            }
            scenario.recreate()
            onView(withId(R.id.tvFolderDone)).perform(click())
            assertEquals(2, prefs.getFolderApps(1).size)
            onView(withId(R.id.homeApp1)).perform(longClick())
            onView(withId(R.id.tvRename)).inRoot(isDialog()).perform(click())
            onView(withId(R.id.etRename)).inRoot(isDialog()).perform(replaceText("Focus"), closeSoftKeyboard())
            onView(withId(R.id.tvSaveRename)).inRoot(isDialog()).perform(click())
            onView(withId(R.id.homeApp1)).check(matches(withText("Focus"))).perform(click())
            onView(withId(R.id.tvFolderName)).inRoot(isDialog()).check(matches(withText("Focus")))
            val entries = prefs.getFolderApps(1)
            for (entry in entries) onView(withText(entry.appLabel)).inRoot(isDialog()).perform(longClick())
            assertFalse(prefs.getIsFolder(1))
        }
    }
}
