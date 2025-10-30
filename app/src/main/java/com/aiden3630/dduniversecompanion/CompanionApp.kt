package com.aiden3630.dduniversecompanion

import android.app.Application
import android.util.Log
import kotlin.system.exitProcess

class CompanionApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Устанавливаем наш кастомный обработчик для всех потоков
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            // ЗАПИСЫВАЕМ ПРИЧИНУ В ЛОГ!
            Log.e("FATAL_CRASH", "Unhandled exception in thread ${thread.name}", throwable)

            // Здесь можно было бы отправить отчет об ошибке в интернет,
            // но нам пока достаточно просто увидеть ее.

            // Завершаем процесс, чтобы избежать зависания
            exitProcess(1)
        }
    }
}