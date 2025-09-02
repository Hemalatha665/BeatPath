package com.example.beatpath

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Switch
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private lateinit var switchDarkMode: Switch
    private lateinit var switchSoundEffects: Switch
    private lateinit var btnResetData: Button
    private lateinit var btnLogout: Button
    private lateinit var sharedPreferences: SharedPreferences

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize UI elements
        switchDarkMode = view.findViewById(R.id.switch_dark_mode)
        switchSoundEffects = view.findViewById(R.id.switch_sound_effects)
        btnResetData = view.findViewById(R.id.btn_reset_data)
        btnLogout = view.findViewById(R.id.btn_logout)

        // Initialize SharedPreferences
        sharedPreferences = requireActivity().getSharedPreferences("AppSettings",
            Context.MODE_PRIVATE)

        // Load saved settings
        loadSettings()

        // Listeners for toggles and buttons
        switchDarkMode.setOnCheckedChangeListener { _, isChecked -> applyDarkMode(isChecked) }
        switchSoundEffects.setOnCheckedChangeListener { _, isChecked -> saveSettings("sound_effects",
            isChecked) }
        btnResetData.setOnClickListener { resetSettings() }
        btnLogout.setOnClickListener { logoutUser() }
    }

    /**
     * Applies Dark Mode without restarting the activity
     */
    private fun applyDarkMode(isEnabled: Boolean) {
        saveSettings("dark_mode", isEnabled)

        val nightMode = if (isEnabled) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    /**
     * Saves user settings in SharedPreferences
     */
    private fun saveSettings(key: String, value: Boolean) {
        sharedPreferences.edit().putBoolean(key, value).apply()
    }

    /**
     * Loads saved settings and applies them
     */
    private fun loadSettings() {
        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        val isSoundEnabled = sharedPreferences.getBoolean("sound_effects", true)

        switchDarkMode.isChecked = isDarkMode
        switchSoundEffects.isChecked = isSoundEnabled
    }

    /**
     * Resets all settings to default values
     */
    private fun resetSettings() {
        sharedPreferences.edit().clear().apply()
        switchDarkMode.isChecked = false
        switchSoundEffects.isChecked = true
        applyDarkMode(false)  // Ensure dark mode is turned off after reset
    }

    /**
     * Logs out the user and redirects to LoginSignUpActivity
     */
    private fun logoutUser() {
        // Clear user session data
        sharedPreferences.edit().clear().apply()

        // Navigate to LoginSignUpActivity and clear back stack
        val intent = Intent(requireContext(), LoginSignUpActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)

        requireActivity().finish()
    }
}
