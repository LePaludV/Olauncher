package app.olauncher.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import app.olauncher.R
import app.olauncher.data.Constants
import app.olauncher.data.Prefs
import app.olauncher.databinding.DialogSlotMenuBinding
import app.olauncher.helper.showKeyboard
import app.olauncher.helper.showToast

/** Long-press menu for a home slot: set a single app, create/edit a folder, rename, or remove. */
class SlotMenuDialogFragment : DialogFragment() {

    private lateinit var prefs: Prefs
    private var _binding: DialogSlotMenuBinding? = null
    private val binding get() = _binding!!

    private val location get() = arguments?.getInt(Constants.Key.LOCATION, 0) ?: 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = DialogSlotMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())

        val isFolder = prefs.getIsFolder(location)
        val hasApp = prefs.getAppPackage(location).isNotEmpty()

        binding.tvFolder.text = getString(if (isFolder) R.string.edit_folder else R.string.create_folder)
        binding.tvRename.isVisible = isFolder || hasApp
        binding.tvRename.text = getString(if (isFolder) R.string.rename_folder else R.string.rename)
        binding.tvRemove.isVisible = isFolder || hasApp
        binding.tvRemove.text = getString(if (isFolder) R.string.remove_folder else R.string.remove)

        binding.tvSetApp.setOnClickListener { sendAction(Constants.SlotAction.SET_APP) }
        binding.tvFolder.setOnClickListener { sendAction(Constants.SlotAction.EDIT_FOLDER) }
        binding.tvRemove.setOnClickListener { sendAction(Constants.SlotAction.REMOVE) }
        binding.tvRename.setOnClickListener { showRenameField() }

        binding.tvSaveRename.setOnClickListener { saveRename() }
        if (savedInstanceState?.getBoolean("renaming") == true) showRenameField()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("renaming", _binding?.renameContainer?.isVisible == true)
    }

    private fun showRenameField() {
        binding.tvSetApp.visibility = View.GONE
        binding.tvFolder.visibility = View.GONE
        binding.tvRename.visibility = View.GONE
        binding.tvRemove.visibility = View.GONE
        binding.renameContainer.visibility = View.VISIBLE
        binding.etRename.setText(prefs.getAppName(location))
        binding.etRename.setSelectAllOnFocus(true)
        binding.etRename.requestFocus()
        binding.etRename.showKeyboard()
    }

    private fun saveRename() {
        val name = binding.etRename.text.toString().trim()
        if (name.isEmpty()) {
            requireContext().showToast(getString(R.string.type_a_new_app_name_first))
            return
        }
        prefs.setAppName(location, name)
        sendAction(Constants.SlotAction.RENAME)
    }

    private fun sendAction(action: String) {
        parentFragmentManager.setFragmentResult(
            Constants.SLOT_ACTION_RESULT,
            bundleOf(Constants.Key.LOCATION to location, Constants.Key.ACTION to action)
        )
        dismiss()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                (resources.displayMetrics.widthPixels * 0.8).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(location: Int) = SlotMenuDialogFragment().apply {
            arguments = Bundle().apply { putInt(Constants.Key.LOCATION, location) }
        }
    }
}
