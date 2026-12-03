package com.abokenan.phoneassistant;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.Intent;
import android.provider.Settings;
import android.net.Uri;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LinearLayout content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(24));
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        page.setBackgroundColor(0xFFF5F7FA);
        scroll.addView(page);

        TextView title = new TextView(this);
        title.setText("أبوكنان | مساعد الهاتف");
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(0xFF142B4A);
        title.setGravity(Gravity.CENTER);
        page.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("معلومات الجهاز واختصارات إعدادات الشبكة");
        subtitle.setTextSize(15);
        subtitle.setTextColor(0xFF526174);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(8), 0, dp(18));
        page.addView(subtitle, matchWrap());

        addSection(page, "معلومات الهاتف");
        addInfo(page, "الشركة المصنعة", Build.MANUFACTURER);
        addInfo(page, "طراز الجهاز", Build.MODEL);
        addInfo(page, "إصدار أندرويد", Build.VERSION.RELEASE);
        addInfo(page, "مستوى API", String.valueOf(Build.VERSION.SDK_INT));
        addInfo(page, "رقم البناء", Build.DISPLAY);

        addSection(page, "إعدادات الشبكة");
        addButton(page, "فتح إعدادات نقاط الوصول APN", () ->
                openSettings(Settings.ACTION_APN_SETTINGS));
        addButton(page, "فتح إعدادات شبكة الهاتف", () ->
                openSettings(Settings.ACTION_NETWORK_OPERATOR_SETTINGS));
        addButton(page, "فتح إعدادات الشبكة والإنترنت", () ->
                openSettings(Settings.ACTION_WIRELESS_SETTINGS));
        addButton(page, "قائمة اختبار أندرويد (إن كان الجهاز يدعمها)", this::openTestingMenu);

        TextView note = new TextView(this);
        note.setText("ملاحظة: ظهور خيارات VoLTE والقوائم المخفية يعتمد على طراز الهاتف وإصدار النظام وشركة الاتصالات. التطبيق يفتح صفحات النظام المتاحة ولا يغيّر إعدادات محمية ولا يفرض تفعيل VoLTE.");
        note.setTextSize(13);
        note.setTextColor(0xFF7A4B00);
        note.setPadding(dp(14), dp(14), dp(14), dp(14));
        note.setBackgroundColor(0xFFFFF1D6);
        LinearLayout.LayoutParams noteParams = matchWrap();
        noteParams.topMargin = dp(16);
        page.addView(note, noteParams);

        setContentView(scroll);
    }

    private void addSection(LinearLayout parent, String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(18);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        label.setTextColor(0xFF142B4A);
        label.setPadding(0, dp(20), 0, dp(8));
        parent.addView(label, matchWrap());
    }

    private void addInfo(LinearLayout parent, String label, String value) {
        TextView row = new TextView(this);
        row.setText(label + ":  " + (value == null || value.isEmpty() ? "غير متاح" : value));
        row.setTextSize(15);
        row.setTextColor(0xFF263445);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackgroundColor(0xFFFFFFFF);
        LinearLayout.LayoutParams params = matchWrap();
        params.bottomMargin = dp(6);
        parent.addView(row, params);
    }

    private void addButton(LinearLayout parent, String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(6);
        parent.addView(button, params);
    }

    private void openSettings(String action) {
        try {
            startActivity(new Intent(action));
        } catch (Exception e) {
            Toast.makeText(this, "هذه الصفحة غير متاحة على هذا الجهاز", Toast.LENGTH_LONG).show();
        }
    }

    private void openTestingMenu() {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:%2A%23%2A%234636%23%2A%23%2A"));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "قائمة الاختبار غير مدعومة أو محجوبة من الشركة المصنعة", Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
