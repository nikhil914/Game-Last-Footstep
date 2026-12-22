package com.lastfootstep.android

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.lastfootstep.data.DailyStatus
import com.lastfootstep.data.initPlatform
import com.lastfootstep.data.storeGet
import com.lastfootstep.data.today
import com.lastfootstep.game.Daily
import com.lastfootstep.ui.nomBitmap
import java.util.Calendar

/** Home screen widget: Nom waits for today's daily plate, and the streak sits next to it. */
class DailyWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        initPlatform(context)
        val (y, m, d) = today()
        val status = DailyStatus.parse(storeGet("lf.daily"), Daily.dayNumber(y, m, d))
        val views = RemoteViews(context.packageName, R.layout.daily_widget).apply {
            setImageViewBitmap(R.id.widget_nom, nomBitmap(NOM_PX, status.done))
            setTextViewText(R.id.widget_title, context.getString(if (status.done) R.string.widget_done else R.string.widget_waiting))
            setTextViewText(
                R.id.widget_streak,
                if (status.streak > 0) context.getString(R.string.widget_streak, status.streak) else context.getString(R.string.widget_no_streak),
            )
            setOnClickPendingIntent(R.id.widget_root, openIntent(context, toDaily = !status.done))
        }
        ids.forEach { manager.updateAppWidget(it, views) }
        scheduleMidnight(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> refresh(context)
        }
    }

    override fun onDisabled(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(refreshIntent(context))
    }

    /** A new day means a new plate, so redraw just after midnight. Inexact on purpose: it never needs to be on the dot. */
    private fun scheduleMidnight(context: Context) {
        val next = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
        }
        context.getSystemService(AlarmManager::class.java)?.set(AlarmManager.RTC, next.timeInMillis, refreshIntent(context))
    }

    private fun refreshIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 1, Intent(context, DailyWidget::class.java).setAction(ACTION_REFRESH), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun openIntent(context: Context, toDaily: Boolean): PendingIntent {
        val open = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(MainActivity.EXTRA_DAILY, toDaily)
        return PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    companion object {
        private const val ACTION_REFRESH = "com.lastfootstep.android.REFRESH_WIDGET"
        private const val NOM_PX = 240

        /** Redraws every placed widget. Does nothing when there are none. */
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, DailyWidget::class.java))
            if (ids.isNotEmpty()) DailyWidget().onUpdate(context, manager, ids)
        }

        fun canPin(context: Context): Boolean =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && AppWidgetManager.getInstance(context)?.isRequestPinAppWidgetSupported == true

        fun pin(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                AppWidgetManager.getInstance(context)?.requestPinAppWidget(ComponentName(context, DailyWidget::class.java), null, null)
            }
        }
    }
}
