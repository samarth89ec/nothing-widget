package com.example.storagewidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.widget.RemoteViews;

import java.util.Locale;

public class StorageWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        StatFs statFs = new StatFs(Environment.getDataDirectory().getPath());
        long totalBytes = statFs.getTotalBytes();
        long freeBytes = statFs.getAvailableBytes();
        long usedBytes = Math.max(0L, totalBytes - freeBytes);

        int usedPercent = totalBytes > 0 ? (int) ((usedBytes * 100L) / totalBytes) : 0;
        int freePercent = Math.max(0, 100 - usedPercent);

        double usedGb = usedBytes / (1024.0 * 1024.0 * 1024.0);
        double totalGb = totalBytes / (1024.0 * 1024.0 * 1024.0);
        double freeGb = freeBytes / (1024.0 * 1024.0 * 1024.0);

        // Visual split inside usedPercent (purely UI weight, no extra permission)
        float redWeight = usedPercent * 0.45f;
        float orangeWeight = usedPercent * 0.30f;
        float yellowWeight = usedPercent * 0.10f;
        float grayWeight = Math.max(0f, usedPercent - (redWeight + orangeWeight + yellowWeight));

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_storage);
        views.setTextViewText(R.id.tv_title, String.format(Locale.US, "STORAGE · %d%%", usedPercent));
        views.setTextViewText(R.id.tv_detail, String.format(Locale.US, "%.1f / %.1f GB", usedGb, totalGb));
        views.setTextViewText(R.id.tv_free, String.format(Locale.US, "%.1f GB free", freeGb));

        views.setFloat(R.id.seg_red, "setLayoutWeight", redWeight);
        views.setFloat(R.id.seg_orange, "setLayoutWeight", orangeWeight);
        views.setFloat(R.id.seg_yellow, "setLayoutWeight", yellowWeight);
        views.setFloat(R.id.seg_gray, "setLayoutWeight", grayWeight);
        views.setFloat(R.id.seg_free, "setLayoutWeight", (float) freePercent);

        Intent intent = new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (intent.resolveActivity(context.getPackageManager()) == null) {
            intent = new Intent(Settings.ACTION_SETTINGS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);

        appWidgetManager.updateAppWidget(appWidgetId, views);
    }
}
