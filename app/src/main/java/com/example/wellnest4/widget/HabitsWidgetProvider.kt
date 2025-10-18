package com.example.wellnest4.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.wellnest4.MainActivity
import com.example.wellnest4.R
import com.example.wellnest4.data.WellnessPrefs

class HabitsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val prefs = WellnessPrefs(context)
        val habits = prefs.getHabits()
        val percent = if (habits.isEmpty()) 0 else (habits.count { it.isCompletedToday } * 100) / habits.size

        val views = RemoteViews(context.packageName, R.layout.widget_habits)
        views.setTextViewText(R.id.widgetText, "Today's Habits: ${percent}%")

        val intent = Intent(context, MainActivity::class.java)
        val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        views.setOnClickPendingIntent(R.id.widgetRoot, pending)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}



