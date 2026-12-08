package com.example.aiwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

/** Home-screen widget with three "type boxes": Gemini, Claude, ChatGPT. */
public class AiWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_ai);
            views.setOnClickPendingIntent(R.id.box_gemini, open(context, AiLauncher.GEMINI, 1));
            views.setOnClickPendingIntent(R.id.box_claude, open(context, AiLauncher.CLAUDE, 2));
            views.setOnClickPendingIntent(R.id.box_chatgpt, open(context, AiLauncher.CHATGPT, 3));
            manager.updateAppWidget(id, views);
        }
    }

    private static PendingIntent open(Context context, String target, int requestCode) {
        Intent i = new Intent(context, PromptActivity.class);
        i.putExtra(PromptActivity.EXTRA_TARGET, target);
        // unique data so the three intents are never merged
        i.setData(Uri.parse("aiwidget://" + target));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return PendingIntent.getActivity(context, requestCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
