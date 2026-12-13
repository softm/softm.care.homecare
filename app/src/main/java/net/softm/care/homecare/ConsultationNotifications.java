package net.softm.care.homecare;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.webkit.JsPromptResult;
import org.json.JSONObject;

/** Foreground WebView inbox alerts. No applicant information reaches the lock screen. */
final class ConsultationNotifications {
    static final int PERMISSION_REQUEST = 622;
    static final String OPEN_INBOX = "open_consultation_inbox";
    private static final String CHANNEL = "institution_consultations";
    private static final int NOTIFICATION_ID = 622;
    private static long lastShown;
    private static String lastId = "";
    private static boolean allowed(Activity activity) {
        NotificationManager manager = activity.getSystemService(NotificationManager.class);
        if (!manager.areNotificationsEnabled()) return false;
        if (Build.VERSION.SDK_INT >= 33 && activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = manager.getNotificationChannel(CHANNEL);
            if (channel != null && channel.getImportance() == NotificationManager.IMPORTANCE_NONE) return false;
        }
        return true;
    }
    static void handle(Activity activity, String json, JsPromptResult result) {
        try {
            JSONObject data = new JSONObject(json);
            String action = data.optString("action");
            if ("request".equals(action)) {
                if (Build.VERSION.SDK_INT >= 33 && activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST);
                    result.confirm("requested");
                } else result.confirm(allowed(activity) ? "granted" : "denied");
                return;
            }
            if (!"show".equals(action) || !allowed(activity)) { result.confirm("denied"); return; }
            String id = data.optString("id");
            long time = android.os.SystemClock.elapsedRealtime();
            if (!id.matches("[0-9]{1,18}") || id.equals(lastId) || time - lastShown < 10000) { result.confirm("ignored"); return; }
            NotificationManager manager = activity.getSystemService(NotificationManager.class);
            if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(new NotificationChannel(CHANNEL, "기관 상담", NotificationManager.IMPORTANCE_DEFAULT));
            Intent intent = new Intent(activity, MainActivity.class).putExtra(OPEN_INBOX, true).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pending = PendingIntent.getActivity(activity, NOTIFICATION_ID, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(activity, CHANNEL) : new Notification.Builder(activity);
            builder.setSmallIcon(R.drawable.ic_consultation_notification).setContentTitle("새 상담이 도착했습니다").setContentText("기관 상담 수신함에서 확인해 주세요.").setContentIntent(pending).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE);
            manager.notify(NOTIFICATION_ID, builder.build());
            lastShown = time; lastId = id; result.confirm("shown");
        } catch (Exception failure) { result.confirm("unavailable"); }
    }
    private ConsultationNotifications() {}
}
