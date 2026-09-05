package com.aiden3630.dduniversecompanion.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SeekBarPreference
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.ui.main.MainActivity

class SettingsFragment : PreferenceFragmentCompat() {

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                try {
                    releasePreviousBackgroundPermission(uri)
                    requireActivity().contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    preferenceManager.sharedPreferences?.edit {
                        putString(KEY_BACKGROUND_URI, uri.toString())
                    }

                    (activity as? MainActivity)?.updateBackground()
                    Toast.makeText(requireContext(), R.string.background_updated, Toast.LENGTH_SHORT).show()

                } catch (e: SecurityException) {
                    Toast.makeText(requireContext(), R.string.background_save_failed, Toast.LENGTH_SHORT).show()
                }
            }
        }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey)

        findPreference<Preference>(KEY_BACKGROUND_PICKER)?.setOnPreferenceClickListener {
            pickImageLauncher.launch(arrayOf("image/*"))
            true
        }

        findPreference<Preference>(KEY_BACKGROUND_RESET)?.setOnPreferenceClickListener {
            releasePreviousBackgroundPermission(null)
            preferenceManager.sharedPreferences?.edit {
                remove(KEY_BACKGROUND_URI)
            }

            (activity as? MainActivity)?.updateBackground()
            Toast.makeText(requireContext(), R.string.background_reset, Toast.LENGTH_SHORT).show()
            true
        }

        findPreference<SeekBarPreference>(KEY_BACKGROUND_ALPHA)?.setOnPreferenceChangeListener { _, newValue ->
            val alphaValue = newValue as? Int ?: DEFAULT_BACKGROUND_ALPHA
            (activity as? MainActivity)?.updateBackgroundAlpha(alphaValue)
            true
        }
    }

    private fun releasePreviousBackgroundPermission(replacement: Uri?) {
        val previous = preferenceManager.sharedPreferences
            ?.getString(KEY_BACKGROUND_URI, null)
            ?.toUri()
            ?: return
        if (previous != replacement) {
            try {
                requireActivity().contentResolver.releasePersistableUriPermission(
                    previous,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // The provider may already have revoked the grant.
            }
        }
    }

    private companion object {
        const val KEY_BACKGROUND_PICKER = "background_preference"
        const val KEY_BACKGROUND_RESET = "reset_background_preference"
        const val KEY_BACKGROUND_URI = "background_uri"
        const val KEY_BACKGROUND_ALPHA = "background_alpha_preference"
        const val DEFAULT_BACKGROUND_ALPHA = 25
    }
}
