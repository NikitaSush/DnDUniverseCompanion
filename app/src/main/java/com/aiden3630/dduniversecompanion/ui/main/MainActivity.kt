package com.aiden3630.dduniversecompanion.ui.main

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.core.view.doOnLayout
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.preference.PreferenceManager
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.databinding.ActivityMainBinding
import com.aiden3630.dduniversecompanion.databinding.DialogDiceRollerBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        val accentColorKey = sharedPreferences.getString(KEY_ACCENT_COLOR, ACCENT_BASE)
        setTheme(getAccentTheme(accentColorKey))
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)

        binding.backgroundImageView.doOnLayout { loadAndSetBackground() }
    }
    private fun getAccentTheme(key: String?): Int {
        return when (key) {
            "FOREST" -> R.style.Theme_DDUniverseCompanion_Forest
            "OCEAN" -> R.style.Theme_DDUniverseCompanion_Ocean
            "SUNSET" -> R.style.Theme_DDUniverseCompanion_Sunset
            "ROSE" -> R.style.Theme_DDUniverseCompanion_Rose
            else -> R.style.Theme_DDUniverseCompanion_Base
        }
    }

    fun updateBackground() {
        loadAndSetBackground()
    }

    fun updateBackgroundAlpha(alphaPercent: Int) {
        val alphaValue = (alphaPercent.coerceIn(0, 100) / 100f * 255).toInt()
        binding.backgroundImageView.imageAlpha = alphaValue
    }

    private fun loadAndSetBackground() {
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        updateBackgroundAlpha(
            sharedPreferences.getInt(KEY_BACKGROUND_ALPHA, DEFAULT_BACKGROUND_ALPHA)
        )
        val backgroundUriString = sharedPreferences.getString(KEY_BACKGROUND_URI, null)

        if (backgroundUriString != null) {
            try {
                val imageUri = backgroundUriString.toUri()
                val targetWidth = binding.backgroundImageView.width
                    .takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
                val targetHeight = binding.backgroundImageView.height
                    .takeIf { it > 0 } ?: resources.displayMetrics.heightPixels
                val bitmap = decodeSampledBitmap(imageUri, targetWidth, targetHeight)
                    ?: error("Unable to decode background image")
                binding.backgroundImageView.setImageBitmap(bitmap)
            } catch (_: Exception) {
                binding.backgroundImageView.setImageDrawable(null)
                sharedPreferences.edit { remove(KEY_BACKGROUND_URI) }
            }
        } else {
            binding.backgroundImageView.setImageDrawable(null)
        }
    }

    private fun decodeSampledBitmap(uri: Uri, targetWidth: Int, targetHeight: Int): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null

        options.inSampleSize = calculateSampleSize(options, targetWidth, targetHeight)
        options.inJustDecodeBounds = false
        return contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }
    }

    private fun calculateSampleSize(
        options: BitmapFactory.Options,
        targetWidth: Int,
        targetHeight: Int
    ): Int {
        var sampleSize = 1
        var width = options.outWidth
        var height = options.outHeight
        while (width / 2 >= targetWidth && height / 2 >= targetHeight) {
            width /= 2
            height /= 2
            sampleSize *= 2
        }
        return sampleSize
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_dice_roller -> {
                showDiceRollerDialog()
                true
            }
            R.id.action_settings -> {
                if (navController.currentDestination?.id != R.id.settingsFragment) {
                    navController.navigate(R.id.settingsFragment)
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDiceRollerDialog() {
        val dialogBinding = DialogDiceRollerBinding.inflate(layoutInflater)

        fun rollDice(sides: Int) {
            val modifierText = dialogBinding.modifierEditText.text.toString()
            val modifier = modifierText.toIntOrNull() ?: 0
            val roll = Random.nextInt(1, sides + 1)
            val total = roll + modifier
            dialogBinding.resultTextView.text = getString(
                R.string.dice_roll_result,
                total,
                roll,
                modifier
            )
        }

        dialogBinding.d4Button.setOnClickListener { rollDice(4) }
        dialogBinding.d6Button.setOnClickListener { rollDice(6) }
        dialogBinding.d8Button.setOnClickListener { rollDice(8) }
        dialogBinding.d10Button.setOnClickListener { rollDice(10) }
        dialogBinding.d12Button.setOnClickListener { rollDice(12) }
        dialogBinding.d20Button.setOnClickListener { rollDice(20) }
        dialogBinding.d100Button.setOnClickListener { rollDice(100) }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dice_roller_title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.close, null)
            .show()
    }

    private companion object {
        const val KEY_ACCENT_COLOR = "accent_color_preference"
        const val ACCENT_BASE = "BASE"
        const val KEY_BACKGROUND_URI = "background_uri"
        const val KEY_BACKGROUND_ALPHA = "background_alpha_preference"
        const val DEFAULT_BACKGROUND_ALPHA = 25
    }
}
