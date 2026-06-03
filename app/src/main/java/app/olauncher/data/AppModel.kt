package app.olauncher.data

import android.os.UserHandle
import java.text.CollationKey

sealed class AppModel : Comparable<AppModel> {
    abstract val appLabel: String
    abstract val key: CollationKey?
    abstract val appPackage: String
    abstract val user: UserHandle
    abstract val isNew: Boolean

    data class App(
        override val appLabel: String,
        override val key: CollationKey?,
        override val appPackage: String,
        val activityClassName: String?,
        override val isNew: Boolean = false,
        override val user: UserHandle,
    ) : AppModel()

    data class PinnedShortcut(
        override val appLabel: String,
        override val key: CollationKey?,
        override val appPackage: String,
        val shortcutId: String,
        override val isNew: Boolean = false,
        override val user: UserHandle,
    ) : AppModel()

    data class PrivateSpaceHeader(
        val isLocked: Boolean = true,
        override val user: UserHandle = android.os.Process.myUserHandle(),
    ) : AppModel() {
        override val appLabel: String = ""
        override val key: CollationKey? = null
        override val appPackage: String = ""
        override val isNew: Boolean = false
    }

    override fun compareTo(other: AppModel): Int = when {
        key != null && other.key != null -> key!!.compareTo(other.key)
        else -> appLabel.compareTo(other.appLabel, true)
    }
}

/** Stable identity for multi-select (must mirror FolderApp.selectionKey). Null for non-selectable items. */
fun AppModel.selectionKey(): String? = when (this) {
    is AppModel.App -> if (appPackage.isEmpty()) null else "app|$appPackage|$activityClassName|$user"
    is AppModel.PinnedShortcut -> "sc|$shortcutId|$user"
    is AppModel.PrivateSpaceHeader -> null
}

/** Convert a selected app into a serializable folder entry. Null for items that can't live in a folder. */
fun AppModel.toFolderApp(): FolderApp? = when (this) {
    is AppModel.App -> if (appPackage.isEmpty()) null
    else FolderApp(appLabel, appPackage, activityClassName, user.toString(), isShortcut = false, shortcutId = "")

    is AppModel.PinnedShortcut ->
        FolderApp(appLabel, appPackage, activityClassName = null, user.toString(), isShortcut = true, shortcutId = shortcutId)

    is AppModel.PrivateSpaceHeader -> null
}