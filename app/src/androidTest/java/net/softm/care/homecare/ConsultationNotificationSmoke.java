package net.softm.care.homecare;
import android.app.Activity;
import android.app.Instrumentation;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
/** Device-only smoke test: permission denied/allowed, trusted bridge, and inbox tap. */
public class ConsultationNotificationSmoke extends Instrumentation {
    private boolean denied;
    private boolean live;
    private boolean dial;
    @Override public void onCreate(Bundle args) { super.onCreate(args); dial = "true".equals(args.getString("dial")); denied = "true".equals(args.getString("denied")); live = "true".equals(args.getString("live")); start(); }
    private String script(WebView web, String js) throws Exception {
        CountDownLatch done = new CountDownLatch(1); AtomicReference<String> value = new AtomicReference<>("");
        runOnMainSync(() -> web.evaluateJavascript(js, result -> { value.set(result); done.countDown(); }));
        if (!done.await(8, TimeUnit.SECONDS)) throw new Exception("WebView callback timed out"); return value.get();
    }
    @Override public void onStart() {
        Bundle report = new Bundle(); Activity activity = null;
        try {
            Intent launch = new Intent(getTargetContext(), MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity = startActivitySync(launch);
            Field field = MainActivity.class.getDeclaredField("web"); field.setAccessible(true); WebView web = (WebView)field.get(activity);
            if (dial) {
                java.lang.reflect.Method route = MainActivity.class.getDeclaredMethod("route", android.net.Uri.class);
                route.setAccessible(true);
                Activity current = activity;
                AtomicReference<Throwable> failure = new AtomicReference<>();
                runOnMainSync(() -> {
                    try { route.invoke(current, android.net.Uri.parse("tel:%30%33%32-348-6321")); }
                    catch (Throwable error) { failure.set(error); }
                });
                if (failure.get() != null) throw new Exception(failure.get());
                Thread.sleep(1500);
                report.putString("result", "PASS: release route launched dialer; verify displayed 0323486321 via UI capture");
                finish(Activity.RESULT_OK, report); return;
            }
            if (live) {
                String[] paths = {"", "institution-inbox.html", "care-saved.html", ""};
                for (String path : paths) {
                    runOnMainSync(() -> web.loadUrl("https://dolbomhannun.kr/" + path));
                    boolean loaded = false;
                    for (int i=0; i<90; i++) {
                        Thread.sleep(500);
                        String page = script(web, "JSON.stringify({url:location.href,ready:document.readyState,text:document.body?document.body.innerText:''})");
                        if ((page.contains("dolbomhannun.kr/"+path) || (path.equals("care-saved.html") && page.contains("workspace=saved"))) && page.contains("complete") && page.contains(path.equals("institution-inbox.html") ? "수신함" : "돌봄")) { loaded=true; break; }
                    }
                    if (!loaded) throw new Exception("Production page failed: "+path+" "+script(web,"location.href"));
                }
                Activity current = activity;
                runOnMainSync(() -> { callActivityOnPause(current); callActivityOnResume(current); });
                if (!script(web,"navigator.userAgent").contains("AdMobNative/1")) throw new Exception("Missing native UA");
                report.putString("result", "PASS: production home, institution inbox, saved page, return home, pause/resume, native UA");
                finish(Activity.RESULT_OK, report); return;
            }
            NotificationManager manager = getTargetContext().getSystemService(NotificationManager.class); manager.cancelAll();
            runOnMainSync(() -> {
                web.stopLoading();
                android.webkit.WebViewClient real = web.getWebViewClient();
                web.setWebViewClient(new android.webkit.WebViewClient() {
                    @Override public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, android.webkit.WebResourceRequest request) {
                        return new android.webkit.WebResourceResponse("text/html", "UTF-8", new java.io.ByteArrayInputStream("<html><body><h1>상담 알림 검증</h1></body></html>".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                    }
                    @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) { real.onPageStarted(view,url,icon); }
                    @Override public void onPageFinished(WebView view, String url) { real.onPageFinished(view,url); }
                });
                web.loadUrl("https://dolbomhannun.kr/institution-inbox.html");
            });
            for (int i=0;i<30 && !"\"function\"".equals(script(web,"typeof window.hannunConsultationNotification"));i++) Thread.sleep(200);
            String result = script(web,"window.hannunConsultationNotification({action:'show',id:'"+System.currentTimeMillis()+"'})");
            if (denied) {
                if (!"\"denied\"".equals(result) || manager.getActiveNotifications().length != 0) throw new Exception("Denied result="+result+", notifications="+manager.getActiveNotifications().length+", url="+script(web,"location.href")+", bridge="+script(web,"typeof window.hannunConsultationNotification"));
                report.putString("result", "PASS: denied permission prevents notification");
            } else {
                if (!"\"shown\"".equals(result) || manager.getActiveNotifications().length != 1) throw new Exception("Notification was not posted: "+result);
                android.app.Notification n=manager.getActiveNotifications()[0].getNotification();
                if (!"새 상담이 도착했습니다".contentEquals(n.extras.getCharSequence(android.app.Notification.EXTRA_TITLE))) throw new Exception("Unexpected notification text");
                n.contentIntent.send(); Thread.sleep(300);
                if (!script(web,"location.href").contains("institution-inbox.html")) throw new Exception("Notification did not open inbox");
                manager.cancelAll();
                runOnMainSync(() -> web.loadUrl("https://untrusted.example/"));
                Thread.sleep(500);
                String rejected = script(web,"window.prompt('SOFTM_CONSULTATION_NOTIFICATION',JSON.stringify({action:'show',id:'999'}))");
                if (!"null".equals(rejected)) throw new Exception("Untrusted prompt was not rejected: "+rejected);
                if (manager.getActiveNotifications().length != 0) throw new Exception("Untrusted origin emitted notification");
                report.putString("result", "PASS: notification posted, tap opens inbox, untrusted origin rejected");
            }
            finish(Activity.RESULT_OK, report);
        } catch(Exception failure) {report.putString("error",failure.toString());finish(Activity.RESULT_CANCELED,report);}
        finally {if(activity!=null){Activity last=activity;runOnMainSync(last::finish);}}
    }
}
