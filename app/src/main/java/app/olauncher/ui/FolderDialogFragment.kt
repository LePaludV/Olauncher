package app.olauncher.ui

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import app.olauncher.MainViewModel
import app.olauncher.R
import app.olauncher.data.AppModel
import app.olauncher.data.Constants
import app.olauncher.data.FolderApp
import app.olauncher.data.Prefs
import app.olauncher.databinding.DialogFolderBinding
import app.olauncher.databinding.DialogFolderItemBinding
import app.olauncher.helper.getUserHandleFromString
import app.olauncher.helper.isPackageInstalled
import app.olauncher.helper.showToast

/** Minimal overlay panel listing the apps of a home screen folder. Tap launches, long press removes. */
class FolderDialogFragment : DialogFragment() {

    private lateinit var prefs: Prefs
    private val viewModel: MainViewModel by activityViewModels()
    private var _binding: DialogFolderBinding? = null
    private val binding get() = _binding!!

    private val location get() = arguments?.getInt(Constants.Key.LOCATION, 0) ?: 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = DialogFolderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())
        binding.tvFolderName.text = prefs.getAppName(location)
        binding.tvFolderName.gravity = prefs.homeAlignment
        buildRows()
    }

    private fun buildRows() {
        binding.folderAppsContainer.removeAllViews()

        val stored = prefs.getFolderApps(location)
        val installed = stored.filter { isFolderAppInstalled(it) }

        // Prune uninstalled entries so the home label/popup stay accurate.
        if (installed.size != stored.size) prefs.setFolderApps(location, installed)

        if (installed.isEmpty()) {
            requireContext().showToast(getString(R.string.folder_is_empty))
            viewModel.removeFolder(location)
            dismiss()
            return
        }

        val inflater = LayoutInflater.from(requireContext())
        for (app in installed) {
            val itemBinding = DialogFolderItemBinding.inflate(inflater, binding.folderAppsContainer, false)
            itemBinding.folderItemText.text = app.appLabel
            itemBinding.folderItemText.gravity = prefs.homeAlignment
            itemBinding.folderItemText.setOnClickListener {
                launch(app)
                dismiss()
            }
            itemBinding.folderItemText.setOnLongClickListener {
                removeApp(app)
                true
            }
            binding.folderAppsContainer.addView(itemBinding.root)
        }
    }

    private fun launch(app: FolderApp) {
        val user = getUserHandleFromString(requireContext(), app.userString)
        val model = if (app.isShortcut)
            AppModel.PinnedShortcut(
                appLabel = app.appLabel,
                key = null,
                appPackage = app.appPackage,
                shortcutId = app.shortcutId,
                isNew = false,
                user = user,
            )
        else
            AppModel.App(
                appLabel = app.appLabel,
                key = null,
                appPackage = app.appPackage,
                activityClassName = app.activityClassName,
                isNew = false,
                user = user,
            )
        viewModel.selectedApp(model, Constants.FLAG_LAUNCH_APP)
    }

    private fun removeApp(app: FolderApp) {
        val updated = prefs.getFolderApps(location).filterNot {
            it.appPackage == app.appPackage &&
                it.activityClassName == app.activityClassName &&
                it.shortcutId == app.shortcutId &&
                it.userString == app.userString
        }
        prefs.setFolderApps(location, updated)
        if (updated.isEmpty()) {
            viewModel.removeFolder(location)
            dismiss()
        } else {
            viewModel.refreshHome(false)
            buildRows()
        }
    }

    private fun isFolderAppInstalled(app: FolderApp): Boolean {
        if (!app.isShortcut)
            return isPackageInstalled(requireContext(), app.appPackage, app.userString)
        // Pinned shortcuts can only exist on API 25+, so they're never stored below it.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return false
        return try {
            val launcherApps = requireContext().getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
            val query = LauncherApps.ShortcutQuery().apply {
                setPackage(app.appPackage)
                setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED)
            }
            val user = getUserHandleFromString(requireContext(), app.userString)
            launcherApps.getShortcuts(query, user)?.any { it.id == app.shortcutId } == true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                (resources.displayMetrics.widthPixels * 0.85).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(location: Int) = FolderDialogFragment().apply {
            arguments = Bundle().apply { putInt(Constants.Key.LOCATION, location) }
        }
    }
}
