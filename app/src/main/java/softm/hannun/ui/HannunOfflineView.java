package softm.hannun.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

/** Branded, data-safe fallback shown when the main WebView document cannot load. */
public final class HannunOfflineView extends FrameLayout {
    private final int accentColor;
    private final boolean compact;
    private TextView noticeTitle;
    private TextView noticeMessage;
    private Button retryButton;

    public HannunOfflineView(
        Context context,
        String serviceName,
        int iconResource,
        int accentColor,
        int backgroundColor,
        Runnable retryAction
    ) {
        super(context);
        this.accentColor = accentColor;
        this.compact = context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE
            || context.getResources().getConfiguration().screenHeightDp < 500;
        setBackgroundColor(backgroundColor);
        setClickable(true);
        setFocusable(true);
        setContentDescription(serviceName + " 오프라인 안내");

        addView(createSkeleton(context, serviceName, iconResource), matchParent());
        addView(createNoticeCard(context, serviceName, iconResource, retryAction), centeredCard(context));
    }

    public static HannunOfflineView replace(
        View placeholder,
        String serviceName,
        int iconResource,
        int accentColor,
        int backgroundColor,
        Runnable retryAction
    ) {
        ViewGroup parent = (ViewGroup) placeholder.getParent();
        int index = parent.indexOfChild(placeholder);
        ViewGroup.LayoutParams layoutParams = placeholder.getLayoutParams();
        int visibility = placeholder.getVisibility();
        parent.removeViewAt(index);
        HannunOfflineView replacement = new HannunOfflineView(
            placeholder.getContext(), serviceName, iconResource, accentColor, backgroundColor, retryAction
        );
        replacement.setVisibility(visibility);
        parent.addView(replacement, index, layoutParams);
        return replacement;
    }

    public void setNotice(String title, String message, String actionLabel, OnClickListener action) {
        noticeTitle.setText(title);
        noticeMessage.setText(message);
        retryButton.setText(actionLabel);
        retryButton.setOnClickListener(action);
    }

    public static boolean hasValidatedNetwork(Context context) {
        ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) return false;
        Network active = manager.getActiveNetwork();
        NetworkCapabilities capabilities = active == null ? null : manager.getNetworkCapabilities(active);
        return capabilities != null
            && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    private View createSkeleton(Context context, String serviceName, int iconResource) {
        LinearLayout shell = new LinearLayout(context);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setPadding(dp(20), dp(16), dp(20), dp(20));
        shell.setAlpha(0.24f);
        shell.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = icon(context, iconResource);
        header.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
        TextView name = text(context, serviceName, 22, accentColor, Typeface.BOLD);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT);
        nameParams.leftMargin = dp(12);
        header.addView(name, nameParams);
        shell.addView(header, new LinearLayout.LayoutParams(MATCH_PARENT, dp(56)));

        View search = skeletonBar(context, 18);
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(MATCH_PARENT, dp(54));
        searchParams.topMargin = dp(20);
        shell.addView(search, searchParams);

        for (int index = 0; index < 3; index++) {
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(18), dp(18), dp(18), dp(18));
            card.setBackground(roundRect(Color.WHITE, 18));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(MATCH_PARENT, dp(104));
            cardParams.topMargin = dp(14);
            shell.addView(card, cardParams);

            View title = skeletonBar(context, 10);
            card.addView(title, new LinearLayout.LayoutParams(index == 1 ? dp(210) : dp(160), dp(18)));
            View line = skeletonBar(context, 10);
            LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(MATCH_PARENT, dp(14));
            lineParams.topMargin = dp(15);
            card.addView(line, lineParams);
        }
        return shell;
    }

    private View createNoticeCard(Context context, String serviceName, int iconResource, Runnable retryAction) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int horizontalPadding = compact ? 22 : 28;
        int verticalPadding = compact ? 14 : 26;
        card.setPadding(dp(horizontalPadding), dp(verticalPadding), dp(horizontalPadding), dp(verticalPadding));
        GradientDrawable cardBackground = roundRect(Color.WHITE, 24);
        cardBackground.setStroke(dp(1), withAlpha(accentColor, 36));
        card.setBackground(cardBackground);
        card.setElevation(dp(10));

        ImageView icon = icon(context, iconResource);
        int iconSize = compact ? 48 : 64;
        card.addView(icon, new LinearLayout.LayoutParams(dp(iconSize), dp(iconSize)));

        TextView service = text(context, serviceName, compact ? 16 : 18, accentColor, Typeface.BOLD);
        service.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams serviceParams = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        serviceParams.topMargin = dp(compact ? 6 : 12);
        card.addView(service, serviceParams);

        noticeTitle = text(context, "인터넷 연결이 필요해요", compact ? 20 : 22, 0xff17231f, Typeface.BOLD);
        noticeTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        titleParams.topMargin = dp(compact ? 10 : 18);
        card.addView(noticeTitle, titleParams);

        noticeMessage = text(
            context,
            "네트워크 상태를 확인한 뒤 다시 시도해 주세요.\n저장된 앱 정보와 설정은 그대로 유지됩니다.",
            compact ? 14 : 16,
            0xff52615c,
            Typeface.NORMAL
        );
        noticeMessage.setGravity(Gravity.CENTER);
        noticeMessage.setLineSpacing(0, compact ? 1.05f : 1.2f);
        LinearLayout.LayoutParams messageParams = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        messageParams.topMargin = dp(compact ? 6 : 10);
        card.addView(noticeMessage, messageParams);

        retryButton = new Button(context);
        retryButton.setText("다시 시도");
        retryButton.setTextSize(16);
        retryButton.setTextColor(Color.WHITE);
        retryButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        retryButton.setAllCaps(false);
        int retryHeight = compact ? 48 : 52;
        retryButton.setMinHeight(dp(retryHeight));
        retryButton.setBackground(new RippleDrawable(
            ColorStateList.valueOf(withAlpha(Color.WHITE, 42)),
            roundRect(accentColor, 14),
            null
        ));
        retryButton.setOnClickListener(view -> retryAction.run());
        LinearLayout.LayoutParams retryParams = new LinearLayout.LayoutParams(MATCH_PARENT, dp(retryHeight));
        retryParams.topMargin = dp(compact ? 12 : 22);
        card.addView(retryButton, retryParams);
        return card;
    }

    private ImageView icon(Context context, int iconResource) {
        ImageView icon = new ImageView(context);
        Drawable drawable = iconResource != 0
            ? context.getDrawable(iconResource)
            : context.getApplicationInfo().loadIcon(context.getPackageManager());
        icon.setImageDrawable(drawable);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setContentDescription(null);
        return icon;
    }

    private TextView text(Context context, String value, int sizeSp, int color, int style) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextSize(sizeSp);
        text.setTextColor(color);
        text.setTypeface(Typeface.DEFAULT, style);
        return text;
    }

    private View skeletonBar(Context context, int radiusDp) {
        View bar = new View(context);
        bar.setBackground(roundRect(withAlpha(accentColor, 94), radiusDp));
        return bar;
    }

    private LayoutParams centeredCard(Context context) {
        int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(40), dp(440));
        LayoutParams params = new LayoutParams(Math.max(width, dp(280)), WRAP_CONTENT, Gravity.CENTER);
        params.setMargins(dp(20), dp(20), dp(20), dp(20));
        return params;
    }

    private LayoutParams matchParent() {
        return new LayoutParams(MATCH_PARENT, MATCH_PARENT);
    }

    private GradientDrawable roundRect(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
