package com.abukinan.androidcenter;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final int brown = Color.rgb(48, 34, 27);
    private final int brown2 = Color.rgb(83, 57, 43);
    private final int beige = Color.rgb(244, 232, 211);
    private final int gold = Color.rgb(202, 163, 92);
    private final int ink = Color.rgb(55, 43, 35);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(brown);
        getWindow().setNavigationBarColor(brown);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        buildHome();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setTextDirection(View.TEXT_DIRECTION_RTL);
        return t;
    }

    private void buildHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(beige);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(20, 22, 20, 28);
        scroll.addView(page);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(22, 24, 22, 24);
        hero.setBackground(shape(brown, 28));
        TextView brand = text("أبو كنان", 30, beige, true);
        brand.setGravity(Gravity.CENTER);
        TextView subtitle = text("مركز أدوات وفحص أندرويد", 16, gold, true);
        subtitle.setGravity(Gravity.CENTER);
        TextView tagline = text("تشخيص • تحليل • إدارة • تقارير", 13, beige, false);
        tagline.setGravity(Gravity.CENTER);
        hero.addView(brand);
        hero.addView(subtitle);
        hero.addView(tagline);
        page.addView(hero);

        TextView intro = text("أهلاً بك — أدوات جهازك في مكان واحد", 18, ink, true);
        intro.setPadding(2, 22, 2, 12);
        page.addView(intro);

        addCard(page, "معلومات الجهاز", "الموديل • النظام • الذاكرة • التخزين", "device");
        addCard(page, "فحص البطارية", "مستوى الشحن • الحرارة • الحالة المتاحة", "battery");
        addCard(page, "تحليل التطبيقات", "الصلاحيات • معلومات الحزمة • مؤشرات تقنية", "apps");
        addCard(page, "إدارة التطبيقات", "عرض التطبيقات والبحث والتصنيف", "manage");
        addCard(page, "فحص الأمان", "مراجعة الصلاحيات ومؤشرات المخاطر", "security");
        addCard(page, "تشخيص الشبكة", "الاتصال • الشريحة • معلومات الشبكة المتاحة", "network");
        addCard(page, "فحص الإشعارات", "مراجعة بعض أسباب تأخر الإشعارات", "notifications");
        addCard(page, "التقارير", "تجهيز تقارير قابلة للحفظ والمشاركة", "reports");

        TextView note = text("الإصدار التمهيدي 0.1.0  •  بعض الأدوات المتقدمة ستحتاج إلى Shizuku أو صلاحيات ADB.", 12, brown2, false);
        note.setPadding(4, 18, 4, 6);
        page.addView(note);
        setContentView(scroll);
    }

    private void addCard(LinearLayout parent, String title, String desc, String key) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 14, 18, 14);
        card.setBackground(shape(Color.WHITE, 20));
        card.setElevation(2f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 7, 0, 7);
        card.setLayoutParams(lp);

        TextView heading = text("◈  " + title, 17, brown, true);
        TextView detail = text(desc, 12, Color.rgb(115, 101, 89), false);
        detail.setPadding(0, 5, 0, 0);
        card.addView(heading);
        card.addView(detail);
        card.setOnClickListener(v -> Toast.makeText(this,
            "قسم " + title + " — سيتم تفعيل الفحص الفعلي في المرحلة التالية.", Toast.LENGTH_SHORT).show());
        parent.addView(card);
    }
}
