package com.example.storagewidget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.os.Environment;
import android.os.StatFs;
import android.widget.RemoteViews;
import java.io.File;
import java.util.Locale;

public class StorageWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());

        long blockSize = stat.getBlockSizeLong();
        long totalBytes = stat.getBlockCountLong() * blockSize;
        long freeBytes = stat.getAvailableBytes();
        long usedBytes = Math.max(0, totalBytes - freeBytes);

        double freeGb = freeBytes / (1000.0 * 1000.0 * 1000.0);
        double totalGb = totalBytes / (1000.0 * 1000.0 * 1000.0);
        int usedPercent = totalBytes > 0 ? (int) ((usedBytes * 100.0) / totalBytes) : 0;

        for (int appWidgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_storage);
            views.setTextViewText(R.id.tv_free, String.format(Locale.US, "%.1f GB FREE", freeGb));
            views.setProgressBar(R.id.pb_storage, 100, usedPercent, false);
            views.setTextViewText(
                    R.id.tv_detail,
                    String.format(Locale.US, "%d%% used of %.0f GB", usedPercent, totalGb)
            );
            appWidgetManager.updateAppWidget(appWidgetId, views);
        }
    }
}
