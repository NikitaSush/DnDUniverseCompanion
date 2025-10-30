package com.aiden3630.dduniversecompanion.ui.main

import android.app.AlertDialog
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.preference.PreferenceManager
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.databinding.ActivityMainBinding
import com.aiden3630.dduniversecompanion.databinding.DialogDiceRollerBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        val accentColorKey = sharedPreferences.getString("accent_color_preference", "BASE")
        setTheme(getAccentTheme(accentColorKey))
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- Настройка ActionBar и Навигации ---
        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)

        // --- Загружаем фон при старте Activity ---
        loadAndSetBackground()
    }
    private fun getAccentTheme(key: String?): Int {
        return when (key) {
            "FOREST" -> R.style.Theme_DDUniverseCompanion_Forest
            "OCEAN" -> R.style.Theme_DDUniverseCompanion_Ocean
            "SUNSET" -> R.style.Theme_DDUniverseCompanion_Sunset
            "ROSE" -> R.style.Theme_DDUniverseCompanion_Rose
            else -> R.style.Theme_DDUniverseCompanion_Base // "BASE" и любое другое значение
        }
    }

    /**
     * Эта функция будет публично доступна, чтобы SettingsFragment мог "попросить"
     * MainActivity обновить свой фон после выбора нового изображения.
     */
    fun updateBackground() {
        loadAndSetBackground()
    }

    // 👇 ДОБАВЬТЕ ЭТУ ФУНКЦИЮ 👇
    fun updateBackgroundAlpha(alphaPercent: Int) {
        // Конвертируем проценты (0-100) в значение alpha (0-255)
        val alphaValue = (alphaPercent / 100.0 * 255).toInt()
        binding.backgroundImageView.imageAlpha = alphaValue
    }

    /**
     * Загружает URI изображения из SharedPreferences и устанавливает его
     * в качестве фона для backgroundImageView.
     */
    private fun loadAndSetBackground() {
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        val backgroundUriString = sharedPreferences.getString("background_uri", null)

        if (backgroundUriString != null) {
            try {
                val imageUri = Uri.parse(backgroundUriString)
                // Получаем поток данных из URI изображения
                val inputStream = contentResolver.openInputStream(imageUri)
                // Создаем Drawable из потока
                val drawable = BitmapDrawable(resources, inputStream)
                // Устанавливаем фон для нашего специального ImageView
                binding.backgroundImageView.setImageDrawable(drawable)

            } catch (e: Exception) {
                // Если что-то пошло не так (файл удален, доступ потерян), сбрасываем фон
                binding.backgroundImageView.setImageDrawable(null)
                // И очищаем сохраненную настройку, чтобы не пытаться загрузить ее снова
                sharedPreferences.edit().remove("background_uri").apply()
            }
        } else {
            // Если URI не сохранен, просто убираем фон
            binding.backgroundImageView.setImageDrawable(null)
        }
    }

    // --- Обработка навигации и меню ---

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
                navController.navigate(R.id.settingsFragment)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // --- Логика Dice Roller'а ---

    private fun showDiceRollerDialog() {
        val dialogBinding = DialogDiceRollerBinding.inflate(layoutInflater)

        fun rollDice(sides: Int) {
            val modifierText = dialogBinding.modifierEditText.text.toString()
            val modifier = modifierText.toIntOrNull() ?: 0
            val roll = Random.nextInt(1, sides + 1)
            val total = roll + modifier
            dialogBinding.resultTextView.text = total.toString()
        }

        dialogBinding.d4Button.setOnClickListener { rollDice(4) }
        dialogBinding.d6Button.setOnClickListener { rollDice(6) }
        dialogBinding.d8Button.setOnClickListener { rollDice(8) }
        dialogBinding.d10Button.setOnClickListener { rollDice(10) }
        dialogBinding.d12Button.setOnClickListener { rollDice(12) }
        dialogBinding.d20Button.setOnClickListener { rollDice(20) }
        dialogBinding.d100Button.setOnClickListener { rollDice(100) }

        AlertDialog.Builder(this)
            .setTitle("Бросок костей")
            .setView(dialogBinding.root)
            .setPositiveButton("Закрыть", null)
            .show()
    }
}