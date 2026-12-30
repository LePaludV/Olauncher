package app.olauncher.data

/**
 * One app (or pinned shortcut) stored inside a home screen folder.
 * The user handle is kept as a String (like the per-slot appUserX prefs) so it can be
 * serialized directly and rebuilt with getUserHandleFromString when launching.
 */
data class FolderApp(
    val appLabel: String,
    val appPackage: String,
    val activityClassName: String?,
    val userString: String,
    val isShortcut: Boolean,
    val shortcutId: String,
)

/** Stable identity used to match a folder entry against the live app list (multi-select seeding). */
fun FolderApp.selectionKey(): String =
    if (isShortcut) shortcutIdentity(appPackage, shortcutId, userString)
    else "app|$appPackage|$activityClassName|$userString"

// Keep selected entries that Android temporarily omits, e.g. a paused work profile.
fun mergeFolderSelection(
    stored: List<FolderApp>,
    available: List<FolderApp>,
    selected: Set<String>,
): List<FolderApp> {
    val byKey = (stored + available).associateBy { it.selectionKey() }
    return selected.mapNotNull(byKey::get)
}
