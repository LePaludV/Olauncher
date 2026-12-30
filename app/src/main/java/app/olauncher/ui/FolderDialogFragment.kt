package app.olauncher.ui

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
import app.olauncher.data.selectionKey
import app.olauncher.databinding.DialogFolderBinding
import app.olauncher.databinding.DialogFolderItemBinding
import app.olauncher.helper.getUserHandleFromString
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
        if (stored.isEmpty()) {
            dismiss()
            return
        }

        for (app in stored) {
            val itemBinding = DialogFolderItemBinding.inflate(layoutInflater, binding.folderAppsContainer, false)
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
        if (user.toString() != app.userString) {
            requireContext().showToast(R.string.app_not_found)
            return
        }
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
        val updated = prefs.getFolderApps(location).filterNot { it.selectionKey() == app.selectionKey() }
        viewModel.saveFolderApps(location, updated)
        if (updated.isEmpty()) dismiss() else buildRows()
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
