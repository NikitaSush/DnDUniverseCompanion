package com.aiden3630.dduniversecompanion.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SeekBarPreference // <-- ДОБАВЛЕН ИМПОРТ
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.ui.main.MainActivity

class SettingsFragment : PreferenceFragmentCompat() {

    // Лаунчер для запроса разрешения на доступ к хранилищу
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                pickImage() // Если разрешение получено, запускаем галерею
            } else {
                Toast.makeText(requireContext(), "Доступ к галерее запрещен", Toast.LENGTH_SHORT).show()
            }
        }

    // Лаунчер для получения картинки из галереи
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                try {
                    // Получаем постоянное разрешение на доступ к файлу
                    requireActivity().contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    // Сохраняем URI в SharedPreferences
                    preferenceManager.sharedPreferences?.edit()
                        ?.putString("background_uri", uri.toString())
                        ?.apply()

                    // Просим MainActivity немедленно обновить фон
                    (activity as? MainActivity)?.updateBackground()
                    Toast.makeText(requireContext(), "Фон обновлен", Toast.LENGTH_SHORT).show()

                } catch (e: SecurityException) {
                    Toast.makeText(requireContext(), "Не удалось сохранить выбор фона", Toast.LENGTH_SHORT).show()
                }
            }
        }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey)

        // --- Обработчик для кнопки "Выбрать фон" (существующий код) ---
        findPreference<Preference>("background_preference")?.setOnPreferenceClickListener {
            checkPermissionAndPickImage()
            true
        }

        // ====================================================== //
        //                 👇 НОВЫЙ КОД ЗДЕСЬ 👇                 //
        // ====================================================== //

        // --- Обработчик для кнопки "Сбросить фон" ---
        findPreference<Preference>("reset_background_preference")?.setOnPreferenceClickListener {
            // Удаляем сохраненный URI из SharedPreferences
            preferenceManager.sharedPreferences?.edit()
                ?.remove("background_uri")
                ?.apply()

            // Просим MainActivity обновить (убрать) фон
            (activity as? MainActivity)?.updateBackground()
            Toast.makeText(requireContext(), "Фон сброшен", Toast.LENGTH_SHORT).show()
            true // Сообщаем, что клик обработан
        }

        // --- Обработчик для ползунка "Прозрачность фона" ---
        findPreference<SeekBarPreference>("background_alpha_preference")?.setOnPreferenceChangeListener { _, newValue ->
            // newValue приходит как Any?, поэтому его нужно безопасно привести к Int
            val alphaValue = newValue as? Int ?: 25 // 25 - значение по умолчанию

            // Просим MainActivity обновить прозрачность фона в реальном времени
            (activity as? MainActivity)?.updateBackgroundAlpha(alphaValue)

            true // Возвращаем true, чтобы система сохранила новое значение ползунка
        }
    }

    /**
     * Главная функция-диспетчер для выбора изображения.
     */
    private fun checkPermissionAndPickImage() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        when {
            ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED -> {
                pickImage() // Если разрешение уже есть, запускаем галерею
            }
            shouldShowRequestPermissionRationale(permission) -> {
                // TODO: Показать диалог с объяснением, зачем нужно разрешение
                requestPermissionLauncher.launch(permission)
            }
            else -> {
                requestPermissionLauncher.launch(permission) // Запрашиваем разрешение
            }
        }
    }

    /**
     * Вспомогательная функция, которая непосредственно запускает галерею.
     */
    private fun pickImage() {
        pickImageLauncher.launch("image/*")
    }
}