package com.example.aiwidget;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.widget.Toast;

/**
 * Hands the typed text to Gemini / Claude / ChatGPT.
 * Order tried: the app's own "share text" screen -> the app opened by link
 * (with the text in the link where the service supports it) -> the app or website,
 * with the text already copied so you can paste it.
 */
public final class AiLauncher {
    public static final String GEMINI = "gemini";
    public static final String CLAUDE = "claude";
    public static final String CHATGPT = "chatgpt";

    private AiLauncher() {}

    static String packageOf(String target) {
        switch (target) {
            case GEMINI: return "com.google.android.apps.bard";
            case CLAUDE: return "com.anthropic.claude";
            default: return "com.openai.chatgpt";
        }
    }

    static String label(String target) {
        switch (target) {
            case GEMINI: return "Gemini";
            case CLAUDE: return "Claude";
            default: return "ChatGPT";
        }
    }

    static String webUrl(String target, String text) {
        String q = Uri.encode(text);
        switch (target) {
            case CLAUDE: return "https://claude.ai/new?q=" + q;
            case CHATGPT: return "https://chatgpt.com/?q=" + q;
            default: return "https://gemini.google.com/app";
        }
    }

    public static void launch(Context ctx, String target, String text) {
        copy(ctx, text);
        String pkg = packageOf(target);
        PackageManager pm = ctx.getPackageManager();

        // 1) The app's own share screen: text arrives in its message box.
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        send.setPackage(pkg);
        send.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (send.resolveActivity(pm) != null && start(ctx, send)) {
            return;
        }

        // 2) Link opened inside the app (Claude / ChatGPT accept the text in the link).
        Intent link = new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl(target, text)));
        link.setPackage(pkg);
        link.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (link.resolveActivity(pm) != null && start(ctx, link)) {
            return;
        }

        // 3) Just open the app; the text is on the clipboard.
        Intent app = pm.getLaunchIntentForPackage(pkg);
        if (app != null && start(ctx, app)) {
            toast(ctx, label(target) + " খোলা হলো — লেখা কপি করা আছে, বক্সে Paste করুন");
            return;
        }

        // 4) App not installed: open the website.
        Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl(target, text)));
        web.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (start(ctx, web)) {
            toast(ctx, label(target) + " অ্যাপ নেই, ওয়েবসাইট খোলা হলো");
        } else {
            toast(ctx, label(target) + " খোলা গেল না");
        }
    }

    private static boolean start(Context ctx, Intent i) {
        try {
            ctx.startActivity(i);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void copy(Context ctx, String text) {
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("prompt", text));
    }

    private static void toast(Context ctx, String msg) {
        Toast.makeText(ctx.getApplicationContext(), msg, Toast.LENGTH_LONG).show();
    }
}
