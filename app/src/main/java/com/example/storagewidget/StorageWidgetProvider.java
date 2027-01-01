RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_storage);
        views.setTextViewText(R.id.tv_title, String.format(Locale.US, "STORAGE · %d%%", usedPercent));
        views.setTextViewText(R.id.tv_detail, String.format(Locale.US, "%.1f / %.1f GB", usedGb, totalGb));
        views.setTextViewText(R.id.tv_free, String.format(Locale.US, "%.1f GB free", freeGb));
        views.setProgressBar(R.id.pb_storage, 100, usedPercent, false);
