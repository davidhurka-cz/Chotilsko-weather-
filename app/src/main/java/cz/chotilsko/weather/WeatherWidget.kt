package cz.chotilsko.weather

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import android.app.PendingIntent
import android.content.Intent
import androidx.work.*
import org.json.JSONObject
import java.net.URL
import java.util.concurrent.TimeUnit

class WeatherWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { render(context, manager, it, "Načítám počasí…") }
        val request = PeriodicWorkRequestBuilder<WeatherWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "chotilsko_weather_refresh", ExistingPeriodicWorkPolicy.UPDATE, request)
        ids.forEach { WeatherWorker.fetchAndRender(context, manager, it) }
    }
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_STYLE) {
            val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                val prefs = context.getSharedPreferences("styles", Context.MODE_PRIVATE)
                val style = (prefs.getInt("style_$id", 0) + 1) % 4
                prefs.edit().putInt("style_$id", style).apply()
                WeatherWorker.fetchAndRender(context, AppWidgetManager.getInstance(context), id)
            }
        }
    }
    companion object {
        const val ACTION_STYLE = "cz.chotilsko.weather.STYLE"
        fun render(context: Context, manager: AppWidgetManager, id: Int, message: String) {
            val style = context.getSharedPreferences("styles", Context.MODE_PRIVATE).getInt("style_$id", 0)
            WeatherWorker.fetchAndRender(context, manager, id)
        }
    }
}

class WeatherWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val mgr = AppWidgetManager.getInstance(applicationContext)
        val ids = mgr.getAppWidgetIds(android.content.ComponentName(applicationContext, WeatherWidget::class.java))
        ids.forEach { fetchAndRender(applicationContext, mgr, it) }
        return Result.success()
    }
    companion object {
        fun fetchAndRender(context: Context, manager: AppWidgetManager, id: Int) {
            Thread {
                val text = try {
                    val u = URL("https://api.open-meteo.com/v1/forecast?latitude=49.75&longitude=14.35&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,wind_speed_10m&daily=temperature_2m_max,temperature_2m_min&timezone=Europe%2FPrague")
                    val j = JSONObject(u.readText())
                    val c = j.getJSONObject("current")
                    val code = c.getInt("weather_code")
                    val emoji = when(code) { 0 -> "☀️"; 1,2 -> "🌤️"; 3 -> "☁️"; 45,48 -> "🌫️"; in 51..67 -> "🌦️"; in 71..77 -> "❄️"; in 80..82 -> "🌧️"; in 95..99 -> "⛈️"; else -> "🌡️" }
                    "$emoji  Chotilsko\n${c.getDouble("temperature_2m").toInt()}°C  • pocitově ${c.getDouble("apparent_temperature").toInt()}°\n${c.getInt("relative_humidity_2m")}% vlhkost  • vítr ${c.getDouble("wind_speed_10m").toInt()} km/h"
                } catch (_: Exception) { "Chotilsko\nPočasí se nepodařilo načíst" }
                val style = context.getSharedPreferences("styles", Context.MODE_PRIVATE).getInt("style_$id", 0)
                val layout = when(style) { 0 -> R.layout.widget_compact; 1 -> R.layout.widget_glass; 2 -> R.layout.widget_photo; else -> R.layout.widget_detail }
                val rv = RemoteViews(context.packageName, layout)
                rv.setTextViewText(R.id.weather_text, text)
                rv.setTextViewText(R.id.style_label, listOf("MINIMAL","GLASS","SKY","DETAIL")[style])
                val intent = Intent(context, WeatherWidget::class.java).apply {
                    action = WeatherWidget.ACTION_STYLE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                }
                val pi = PendingIntent.getBroadcast(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                rv.setOnClickPendingIntent(R.id.widget_root, pi)
                manager.updateAppWidget(id, rv)
            }.start()
        }
    }
}
