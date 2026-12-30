package com.healthmonitor.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.healthmonitor.MainActivity
import com.healthmonitor.R
import com.healthmonitor.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Locale

class HealthSummaryWidgetProvider : AppWidgetProvider() {

    // Add companion refresh helper
    companion object {
        fun refreshAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = android.content.ComponentName(appContext, HealthSummaryWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                val intent = Intent(appContext, HealthSummaryWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                appContext.sendBroadcast(intent)
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val lastBp = db.bloodPressureDao().getAllMeasurements().firstOrNull()?.firstOrNull()
                val lastSugar = db.bloodSugarDao().getAllMeasurements().firstOrNull()?.firstOrNull()
                val lastWeight = db.weightMeasurementDao().getAllMeasurements().firstOrNull()?.firstOrNull()

                val bpText = if (lastBp != null) "${lastBp.systolic}/${lastBp.diastolic}" else "—"
                val sugarText = if (lastSugar != null) String.format(Locale.US, "%.1f", lastSugar.glucoseLevel) else "—"
                val weightText = if (lastWeight != null) "${String.format(Locale.US, "%.1f", lastWeight.weightKg)} kg" else "—"

                val lastUpdatedMs = listOfNotNull(lastBp?.timestamp, lastSugar?.timestamp, lastWeight?.timestamp).maxOrNull()
                val lastUpdatedText = if (lastUpdatedMs != null) {
                    val sdf = java.text.SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())
                    sdf.format(java.util.Date(lastUpdatedMs))
                } else {
                    "—"
                }

                for (widgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_health_summary)
                    views.setTextViewText(R.id.widget_bp_value, bpText)
                    views.setTextViewText(R.id.widget_sugar_value, sugarText)
                    views.setTextViewText(R.id.widget_weight_value, weightText)
                    views.setTextViewText(R.id.widget_last_updated, lastUpdatedText)

                    views.setOnClickPendingIntent(
                        R.id.widget_root,
                        launchIntent(context, null, widgetId)
                    )
                    views.setOnClickPendingIntent(
                        R.id.widget_add_bp_btn,
                        launchIntent(context, "add_blood_pressure", widgetId + 1000)
                    )
                    views.setOnClickPendingIntent(
                        R.id.widget_add_sugar_btn,
                        launchIntent(context, "add_blood_sugar", widgetId + 2000)
                    )

                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun launchIntent(context: Context, route: String?, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (route != null) {
                putExtra("start_route", route)
            }
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
