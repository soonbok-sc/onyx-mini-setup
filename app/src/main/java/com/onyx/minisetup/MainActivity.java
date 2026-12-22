package com.onyx.minisetup;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.lsposed.hiddenapibypass.HiddenApiBypass;

public class MainActivity extends Activity {
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String mainTitle = "Onyx Mini Setup ";
        String credit = "by soonbok";
        SpannableString title = new SpannableString(mainTitle + credit);
        int start = mainTitle.length();
        title.setSpan(new RelativeSizeSpan(0.75f), start, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        setTitle(title);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 80, 60, 80);

        statusText = new TextView(this);
        statusText.setTextSize(18);
        updateStatus("대기 중");

        Button btnGms = new Button(this);
        btnGms.setText("1. GMS 활성화 (gms_enable = true)");
        btnGms.setOnClickListener(v -> {
            boolean ok = enableOnyxGms();
            updateStatus(ok ? "GMS 활성화 성공 (재부팅 필요)" : "GMS 활성화 실패");
        });

        Button btnKorean = new Button(this);
        btnKorean.setText("2. 한국어 시스템 언어 적용 (ko-KR)");
        btnKorean.setOnClickListener(v -> {
            if (!Settings.System.canWrite(this)) {
                updateStatus("시스템 설정 수정 권한을 켜고 다시 눌러주세요.");
                Intent intent = new Intent(
                        Settings.ACTION_MANAGE_WRITE_SETTINGS,
                        Uri.parse("package:" + getPackageName())
                );
                startActivity(intent);
                return;
            }
            String applied = applyKoreanLocale();
            updateStatus(applied != null
                    ? "한국어 적용 완료 (" + applied + ") - 재부팅 권장"
                    : "한국어 적용 실패");
        });

        layout.addView(statusText);
        layout.addView(btnGms);
        layout.addView(btnKorean);
        setContentView(layout);
    }

    private void updateStatus(String msg) {
        String locales = Settings.System.getString(getContentResolver(), "system_locales");
        statusText.setText(
                "GMS 상태: " + (isGmsEnabled() ? "ON" : "OFF") + "\n" +
                "현재 언어: " + (locales != null ? locales : "확인 불가") + "\n\n" +
                msg
        );
    }

    public static boolean enableOnyxGms() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                HiddenApiBypass.addHiddenApiExemptions("");
            }
            Class<?> cls = Class.forName("android.onyx.optimization.BaseMMKV");
            Method saveValue = cls.getMethod("saveValue", String.class, boolean.class);
            saveValue.invoke(null, "gms_enable", true);
            return isGmsEnabled();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isGmsEnabled() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                HiddenApiBypass.addHiddenApiExemptions("");
            }
            Class<?> cls = Class.forName("android.onyx.optimization.BaseMMKV");
            Method getBool = cls.getMethod("getBool", String.class, boolean.class);
            Object res = getBool.invoke(null, "gms_enable", false);
            return Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            return false;
        }
    }

    private String applyKoreanLocale() {
        try {
            String current = Settings.System.getString(getContentResolver(), "system_locales");
            List<String> others = new ArrayList<>();
            if (current != null && !current.isEmpty()) {
                for (String part : current.split(",")) {
                    String trimmed = part.trim();
                    if (!trimmed.isEmpty() && !trimmed.toLowerCase(Locale.ROOT).startsWith("ko")) {
                        others.add(trimmed);
                    }
                }
            }
            if (others.isEmpty()) {
                others.add("en-US");
            }
            StringBuilder sb = new StringBuilder("ko-KR");
            for (String loc : others) {
                sb.append(",").append(loc);
            }
            String target = sb.toString();
            boolean ok = Settings.System.putString(getContentResolver(), "system_locales", target);
            return ok ? target : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
