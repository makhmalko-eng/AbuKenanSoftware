package com.abukinan.androidcenter;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ActivityManager;
import android.os.Bundle;
import android.os.BatteryManager;
import android.os.Build;
import android.os.StatFs;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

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

        addCard(page, "معلومات الجهاز", "قراءة مباشرة لمواصفات الهاتف والذاكرة والتخزين", "device");
        addCard(page, "فحص البطارية", "قراءة مستوى الشحن والحرارة والجهد والحالة", "battery");
        addCard(page, "تحليل التطبيقات", "معلومات الحزم وإصداراتها وصلاحياتها", "apps");
        addCard(page, "إدارة التطبيقات", "قائمة التطبيقات — إجراءات الإدارة المتقدمة لاحقاً", "manage");
        addCard(page, "فحص الأمان", "مراجعة مؤشرات الأمان والصلاحيات", "security");
        addCard(page, "تشخيص الشبكة", "حالة الاتصال ومعلومات الشبكة المتاحة", "network");
        addCard(page, "فحص الإشعارات", "أدوات تشخيص قيود الإشعارات", "notifications");
        addCard(page, "التقارير", "تجهيز تقارير قابلة للحفظ والمشاركة", "reports");

        TextView note = text("الإصدار 0.2.0 • النتائج المعروضة من واجهات أندرويد الفعلية.", 12, brown2, false);
        note.setPadding(4, 18, 4, 6);
        page.addView(note);

        LinearLayout contactCard = new LinearLayout(this);
        contactCard.setOrientation(LinearLayout.VERTICAL);
        contactCard.setPadding(18, 16, 18, 16);
        contactCard.setBackground(shape(Color.WHITE, 20));
        LinearLayout.LayoutParams contactLp = new LinearLayout.LayoutParams(-1, -2);
        contactLp.setMargins(0, 12, 0, 8);
        contactCard.setLayoutParams(contactLp);

        TextView contactTitle = text("تواصل مع المطور", 17, brown, true);
        contactCard.addView(contactTitle);
        TextView developer = text("المطور: أبو كنان", 14, brown2, true);
        developer.setPadding(0, 8, 0, 4);
        contactCard.addView(developer);

        TextView phone = text("+967 775 181 877", 17, ink, true);
        phone.setTextDirection(View.TEXT_DIRECTION_LTR);
        phone.setGravity(Gravity.CENTER);
        phone.setPadding(4, 6, 4, 10);
        contactCard.addView(phone);

        LinearLayout contactActions = new LinearLayout(this);
        contactActions.setOrientation(LinearLayout.HORIZONTAL);
        contactActions.setGravity(Gravity.CENTER);
        contactActions.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        TextView whatsapp = text("◉  واتساب", 14, Color.WHITE, true);
        whatsapp.setGravity(Gravity.CENTER);
        whatsapp.setPadding(18, 11, 18, 11);
        whatsapp.setBackground(shape(Color.rgb(37, 170, 91), 14));
        LinearLayout.LayoutParams actionLp = new LinearLayout.LayoutParams(0, -2, 1f);
        actionLp.setMargins(4, 0, 4, 0);
        contactActions.addView(whatsapp, actionLp);
        whatsapp.setOnClickListener(v -> openWhatsApp());

        TextView call = text("☎  اتصال", 14, Color.WHITE, true);
        call.setGravity(Gravity.CENTER);
        call.setPadding(18, 11, 18, 11);
        call.setBackground(shape(brown2, 14));
        LinearLayout.LayoutParams callLp = new LinearLayout.LayoutParams(0, -2, 1f);
        callLp.setMargins(4, 0, 4, 0);
        contactActions.addView(call, callLp);
        call.setOnClickListener(v -> dialDeveloper());
        contactCard.addView(contactActions);
        page.addView(contactCard);

        TextView rights = text("© 2026 أبو كنان للبرمجيات وخدمات الجوال • حقوق الملكية", 12, brown2, true);
        rights.setGravity(Gravity.CENTER);
        rights.setPadding(4, 14, 4, 12);
        rights.setOnClickListener(v -> showResult("حقوق الملكية", copyrightNotice()));
        page.addView(rights);
        setContentView(scroll);
    }



    private void openWhatsApp() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                android.net.Uri.parse("https://wa.me/967775181877"));
            startActivity(intent);
        } catch (Exception e) {
            showResult("واتساب", "تعذر فتح رابط واتساب على هذا الجهاز.");
        }
    }

    private void dialDeveloper() {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL,
                android.net.Uri.parse("tel:+967775181877"));
            startActivity(intent);
        } catch (Exception e) {
            showResult("الاتصال", "تعذر فتح تطبيق الاتصال على هذا الجهاز.");
        }
    }

    private String copyrightNotice() {
        return "© 2026 أبو كنان للبرمجيات وخدمات الجوال\n"
            + "اسم التطبيق: أبو كنان – مركز أدوات وفحص أندرويد\n"
            + "المطور: أبو كنان\n"
            + "للتواصل: +967 775 181 877\n"
            + "الإصدار: 0.2.0\n\n"
            + "هذا التطبيق وعلامته وتصميم واجهته ومحتوياته الأصلية منسوبة إلى أبو كنان للبرمجيات وخدمات الجوال. جميع الحقوق محفوظة لصاحب المشروع، مع مراعاة تراخيص أي مكتبات أو مكونات خارجية تُستخدم مستقبلاً.\n\n"
            + "لا يعني هذا الإشعار امتلاك حقوق Android أو Samsung أو أسماء وعلامات الشركات الأخرى.";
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
        card.addView(text("◈  " + title, 17, brown, true));
        TextView detail = text(desc, 12, Color.rgb(115, 101, 89), false);
        detail.setPadding(0, 5, 0, 0);
        card.addView(detail);
        card.setOnClickListener(v -> openTool(key, title));
        parent.addView(card);
    }

    private void openTool(String key, String title) {
        if ("device".equals(key)) showResult(title, deviceReport());
        else if ("battery".equals(key)) showResult(title, batteryReport());
        else if ("network".equals(key)) showResult(title, networkReport());
        else {
            showResult(title, "هذه الوحدة لم تُفعّل بعد. لن يعرض التطبيق نتيجة تجريبية أو يدّعي تنفيذ فحص غير موجود. ستُضاف الوظيفة الفعلية مع بيان الصلاحيات المطلوبة وحدود إصدار أندرويد.");
        }
    }

    private void showResult(String title, String body) {
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(body)
            .setPositiveButton("إغلاق", (d, w) -> d.dismiss())
            .show();
    }

    private String deviceReport() {
        StringBuilder s = new StringBuilder();
        s.append("الشركة: ").append(Build.MANUFACTURER).append("\n");
        s.append("الطراز: ").append(Build.MODEL).append("\n");
        s.append("اسم الجهاز: ").append(Build.DEVICE).append("\n");
        s.append("إصدار أندرويد: ").append(Build.VERSION.RELEASE).append("\n");
        s.append("مستوى API: ").append(Build.VERSION.SDK_INT).append("\n");
        s.append("البصمة: ").append(Build.FINGERPRINT).append("\n");
        try {
            ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            s.append("\nالذاكرة RAM الكلية: ").append(formatBytes(mi.totalMem));
            s.append("\nالذاكرة RAM المتاحة: ").append(formatBytes(mi.availMem));
        } catch (Exception e) {
            s.append("\nتعذر قراءة الذاكرة: ").append(e.getClass().getSimpleName());
        }
        try {
            StatFs fs = new StatFs(android.os.Environment.getDataDirectory().getPath());
            long total = fs.getBlockCountLong() * fs.getBlockSizeLong();
            long free = fs.getAvailableBlocksLong() * fs.getBlockSizeLong();
            s.append("\n\nمساحة التخزين الداخلية: ").append(formatBytes(total));
            s.append("\nالمتاح: ").append(formatBytes(free));
            s.append("\nالمستخدم تقريباً: ").append(formatBytes(total - free));
        } catch (Exception e) {
            s.append("\nتعذر قراءة التخزين: ").append(e.getClass().getSimpleName());
        }
        return s.toString();
    }

    private String batteryReport() {
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery == null) return "تعذر الحصول على بيانات البطارية من النظام حالياً.";
        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        int pct = (level >= 0 && scale > 0) ? Math.round(level * 100f / scale) : -1;
        int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE);
        int voltage = battery.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
        int status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        int health = battery.getIntExtra(BatteryManager.EXTRA_HEALTH, -1);
        int plugged = battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
        StringBuilder s = new StringBuilder();
        s.append("مستوى الشحن: ").append(pct >= 0 ? pct + "%" : "غير متاح");
        s.append("\nدرجة الحرارة: ").append(temp != Integer.MIN_VALUE ? String.format(Locale.US, "%.1f °م", temp / 10f) : "غير متاحة");
        s.append("\nالجهد: ").append(voltage >= 0 ? voltage + " mV" : "غير متاح");
        s.append("\nالحالة: ").append(batteryStatus(status));
        s.append("\nالصحة المعلنة من النظام: ").append(batteryHealth(health));
        s.append("\nمصدر الطاقة: ").append(plugged == 0 ? "البطارية" : "موصول بمصدر طاقة");
        s.append("\n\nتنبيه: هذه قراءات النظام الحية، ولا تثبت وحدها السعة الفعلية أو أصالة البطارية.");
        return s.toString();
    }


    private String networkReport() {
        StringBuilder s = new StringBuilder();
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return "خدمة الاتصال غير متاحة على هذا الجهاز.";
        Network active = cm.getActiveNetwork();
        if (active == null) return "لا يوجد اتصال شبكة نشط حالياً.";
        NetworkCapabilities caps = cm.getNetworkCapabilities(active);
        if (caps == null) return "تعذر قراءة خصائص الاتصال النشط.";
        boolean internet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        boolean validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        s.append("نوع الاتصال: ");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) s.append("Wi-Fi");
        else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) s.append("بيانات الهاتف");
        else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) s.append("Ethernet");
        else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH)) s.append("Bluetooth");
        else s.append("نوع آخر أو غير محدد");
        s.append("\nتوفر الإنترنت: ").append(internet ? "الشبكة تعلن توفر الإنترنت" : "غير متاح/غير معلن");
        s.append("\nالتحقق من الوصول للإنترنت: ").append(validated ? "نجح تحقق أندرويد" : "لم ينجح تحقق أندرويد");
        s.append("\nالاتصال غير محدود البيانات: ").append(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) ? "نعم" : "لا أو غير معروف");
        s.append("\nحالة التجوال: ");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            s.append(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_ROAMING) ? "غير متجول حسب النظام" : "قد يكون متجولاً أو غير محدد");
        } else {
            s.append("غير متاحة في إصدار أندرويد هذا");
        }
        s.append("\n\nهذه قراءة لحالة اتصال أندرويد، ولا تكشف قفل شركة الاتصالات أو تضمن تفعيل VoLTE.");
        return s.toString();
    }

    private String batteryStatus(int v) {
        switch (v) {
            case BatteryManager.BATTERY_STATUS_CHARGING: return "قيد الشحن";
            case BatteryManager.BATTERY_STATUS_DISCHARGING: return "تفريغ";
            case BatteryManager.BATTERY_STATUS_FULL: return "ممتلئة";
            case BatteryManager.BATTERY_STATUS_NOT_CHARGING: return "لا تشحن حالياً";
            default: return "غير معروف";
        }
    }

    private String batteryHealth(int v) {
        switch (v) {
            case BatteryManager.BATTERY_HEALTH_GOOD: return "جيدة حسب النظام";
            case BatteryManager.BATTERY_HEALTH_OVERHEAT: return "حرارة مرتفعة";
            case BatteryManager.BATTERY_HEALTH_DEAD: return "ضعيفة جداً";
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE: return "جهد مرتفع";
            case BatteryManager.BATTERY_HEALTH_COLD: return "باردة";
            default: return "غير محددة من النظام";
        }
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double value = bytes;
        String[] units = {"KB", "MB", "GB", "TB"};
        int i = -1;
        do { value /= 1024.0; i++; } while (value >= 1024 && i < units.length - 1);
        return String.format(Locale.US, "%.2f %s", value, units[i]);
    }
}
