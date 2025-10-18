package com.example.wellnest4.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.wellnest4.data.WellnessPrefs
import com.example.wellnest4.databinding.FragmentSettingsBinding
import com.google.android.material.snackbar.Snackbar

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: WellnessPrefs

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        prefs = WellnessPrefs(requireContext())

        // Populate current values
        binding.inputUserName.setText(prefs.userName ?: "")
        binding.switchNotifications.isChecked = prefs.notificationsEnabled
        binding.switchDarkTheme.isChecked = prefs.darkTheme

        // Listeners
        binding.btnSaveSettings.setOnClickListener { saveGeneralSettings() }
        binding.btnExport.setOnClickListener { exportData() }
        binding.btnImport.setOnClickListener { importData() }
        binding.btnClearAll.setOnClickListener { confirmClearAll() }

        // Optional: apply theme immediately when toggled
        binding.switchDarkTheme.setOnCheckedChangeListener { _, isChecked ->
            prefs.darkTheme = isChecked
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun saveGeneralSettings() {
        val name = binding.inputUserName.text?.toString()?.trim().orEmpty()
        prefs.userName = name.ifBlank { null }
        prefs.notificationsEnabled = binding.switchNotifications.isChecked
        // dark theme is already handled in the toggle listener above; keep it in sync:
        prefs.darkTheme = binding.switchDarkTheme.isChecked

        Snackbar.make(binding.root, "Settings saved", Snackbar.LENGTH_SHORT).show()
    }

    private fun exportData() {
        // Placeholder: implement if/when you add file export
        Snackbar.make(binding.root, "Export not implemented yet", Snackbar.LENGTH_SHORT).show()
    }

    private fun importData() {
        // Placeholder: implement if/when you add file import
        Snackbar.make(binding.root, "Import not implemented yet", Snackbar.LENGTH_SHORT).show()
    }

    private fun confirmClearAll() {
        AlertDialog.Builder(requireContext())
            .setTitle("Clear all data?")
            .setMessage("This will delete your habits, moods, water logs, and settings. This action cannot be undone.")
            .setPositiveButton("Delete") { d, _ ->
                doClearAll()
                d.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun doClearAll() {
        prefs.clearAll()

        // Reset UI to defaults
        binding.inputUserName.setText("")
        binding.switchNotifications.isChecked = true
        binding.switchDarkTheme.isChecked = false

        // Apply light theme after wipe (optional)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        Snackbar.make(binding.root, "All data cleared", Snackbar.LENGTH_LONG).show()
    }
}
