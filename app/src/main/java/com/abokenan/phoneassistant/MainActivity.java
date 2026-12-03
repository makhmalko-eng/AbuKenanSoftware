package com.abokenan.phoneassistant;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.*;
import android.net.*;
import android.os.*;
import android.provider.Settings;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import android.text.TextUtils;
import android.telephony.TelephonyManager;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.content.pm.PackageManager;
import java.io.File;
import java.io.InputStream;
import java.io.FileOutputStream;

public class MainActivity extends Activity {
    private LinearLayout page;
    private int white = 0xFFF3F6FC;
    private int muted = 0xFF9EABC0;
    private int panel = 0xFF20232A;
    private int accent = 0xFFFF8A00;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF101114);
        getWindow().setNavigationBarColor(0xFF101114);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFF101114);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(30));
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(page);

        TextView brand = text("ABO.KENAN", 13, accent, true);
        brand.setGravity(Gravity.CENTER);
        page.addView(brand, match());
        TextView arabicBrand = text("أبوكنان", 20, accent, true);
        arabicBrand.setGravity(Gravity.CENTER);
        page.addView(arabicBrand, match());
        TextView title = text("مختبر برمجة أندرويد", 26, white, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(7), 0, dp(4));
        page.addView(title, match());
        TextView subtitle = text("معلومات دقيقة • أدوات منظمة • وصول سريع", 13, muted, false);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, dp(20));
        page.addView(subtitle, match());

        addSection("مختبر ملفات APK", "تحليل معلومات التطبيقات من ملف APK تختاره بنفسك");
        addAction("تحليل ملف APK", "الحزمة • الإصدار • SDK • الصلاحيات المطلوبة", this::pickApkFile);

        addSection("لوحة الجهاز", "معلومات يقرأها التطبيق مباشرة من النظام");
        addInfoCard("الجهاز", Build.MANUFACTURER + " " + Build.MODEL,
                "أندرويد " + Build.VERSION.RELEASE + "  •  API " + Build.VERSION.SDK_INT);
        addInfoCard("البطارية", batteryInfo(), "حالة البطارية الحالية");
        addInfoCard("الذاكرة", memoryInfo(), "الذاكرة العشوائية");
        addInfoCard("التخزين", storageInfo(), "مساحة وحدة التخزين الداخلية");
        addInfoCard("الشاشة", displayInfo(), "دقة وكثافة الشاشة");

        addSection("مختبر الشبكات", "اختصارات آمنة إلى إعدادات أندرويد المتاحة");
        addAction("فحص الشبكة الشامل", "SIM • المشغل • نوع الشبكة • التجوال • التغطية", this::showCellularDiagnostics);
        addAction("حالة الاتصال", "فحص اتصال الإنترنت وWi-Fi وبيانات الهاتف", this::showNetwork);
        addAction("إعدادات نقاط الوصول APN", "إدارة أسماء نقاط الوصول", () -> openSettings(Settings.ACTION_APN_SETTINGS));
        addAction("شبكة الهاتف وSIM", "إعدادات شبكة الجوال", () -> openSettings(Settings.ACTION_NETWORK_OPERATOR_SETTINGS));
        addAction("الشبكة والإنترنت", "Wi-Fi والاتصالات", () -> openSettings(Settings.ACTION_WIRELESS_SETTINGS));

        addSection("اللغة والتعريب", "خيارات اللغة المتاحة حسب إصدار أندرويد");
        addAction("تغيير لغة هذا التطبيق إلى العربية", "على Android 13 فما فوق إذا كانت الميزة مدعومة", this::openAppLanguageSettings);
        addAction("إعدادات لغة الهاتف", "فتح إعدادات لغات النظام؛ يتطلب اختيار العربية يدوياً", () -> openSettings(Settings.ACTION_LOCALE_SETTINGS));

        addSection("أدوات النظام", "الوصول المباشر إلى صفحات الإعدادات");
        addAction("إعدادات البطارية", "إدارة استهلاك الطاقة", () -> openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS));
        addAction("معلومات التطبيقات", "إدارة التطبيقات المثبتة", () -> openSettings(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS));
        addAction("إعدادات الشاشة", "السطوع وحجم العرض", () -> openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        addAction("إعدادات الجهاز", "فتح إعدادات أندرويد العامة", () -> openSettings(Settings.ACTION_SETTINGS));

        TextView foot = text("ABO.KENAN  •  الإصدار 2.0\nبعض المعلومات والخيارات تعتمد على الشركة المصنعة وإصدار أندرويد.", 12, muted, false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(24), 0, 0);
        page.addView(foot, match());
        setContentView(scroll);
    }

    private void addSection(String heading, String detail) {
        TextView h = text(heading, 18, white, true);
        h.setPadding(0, dp(20), 0, dp(4));
        page.addView(h, match());
        TextView d = text(detail, 12, muted, false);
        d.setPadding(0, 0, 0, dp(10));
        page.addView(d, match());
    }

    private void addInfoCard(String heading, String value, String detail) {
        LinearLayout card = card();
        TextView h = text(heading, 13, accent, true);
        TextView v = text(value, 16, white, true);
        TextView d = text(detail, 12, muted, false);
        card.addView(h, match()); card.addView(v, match()); card.addView(d, match());
        addCardToPage(card);
    }

    private void addAction(String heading, String detail, Runnable action) {
        LinearLayout card = card();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        labels.addView(text(heading, 15, white, true), match());
        TextView d = text(detail, 12, muted, false);
        d.setPadding(0, dp(4), 0, 0);
        labels.addView(d, match());
        TextView arrow = text("‹", 27, accent, true);
        row.addView(labels); row.addView(arrow);
        card.addView(row, match());
        card.setFocusable(true);
        card.setClickable(true);
        card.setOnClickListener(v -> action.run());
        addCardToPage(card);
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        c.setBackgroundColor(panel);
        return c;
    }

    private void addCardToPage(LinearLayout c) {
        LinearLayout.LayoutParams p = match();
        p.bottomMargin = dp(9);
        page.addView(c, p);
    }

    private static final int APK_PICK_REQUEST = 510;

    private void pickApkFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/vnd.android.package-archive", "application/octet-stream"});
        try { startActivityForResult(intent, APK_PICK_REQUEST); }
        catch (Exception e) { Toast.makeText(this, "تعذر فتح مدير الملفات", Toast.LENGTH_LONG).show(); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != APK_PICK_REQUEST || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            File apk = new File(getCacheDir(), "selected-analysis.apk");
            try (InputStream in = getContentResolver().openInputStream(uri);
                 FileOutputStream out = new FileOutputStream(apk)) {
                if (in == null) throw new java.io.IOException("تعذر قراءة الملف");
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            }
            android.content.pm.PackageInfo info = getPackageManager().getPackageArchiveInfo(
                    apk.getAbsolutePath(), PackageManager.GET_PERMISSIONS);
            if (info == null || info.applicationInfo == null) {
                showDiagnostic("لم يتمكن أندرويد من قراءة الملف. تأكد أنه ملف APK صالح.");
                return;
            }
            String appName = info.applicationInfo.loadLabel(getPackageManager()).toString();
            String version = info.versionName == null ? "غير محدد" : info.versionName;
            long versionCode = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            StringBuilder report = new StringBuilder();
            report.append("اسم التطبيق: ").append(appName)
                    .append("\\nاسم الحزمة: ").append(info.packageName)
                    .append("\\nالإصدار: ").append(version)
                    .append("\\nرقم الإصدار: ").append(versionCode)
                    .append("\\nأقل إصدار أندرويد: ").append(info.applicationInfo.minSdkVersion)
                    .append("\\nالإصدار المستهدف: ").append(info.applicationInfo.targetSdkVersion)
                    .append("\\nحجم الملف: ").append(formatBytes(apk.length()))
                    .append("\\n\\nالصلاحيات المطلوبة:");
            if (info.requestedPermissions == null || info.requestedPermissions.length == 0) {
                report.append("\\nلا توجد صلاحيات معلنة.");
            } else {
                int limit = Math.min(info.requestedPermissions.length, 35);
                for (int i = 0; i < limit; i++) report.append("\\n• ").append(info.requestedPermissions[i]);
                if (info.requestedPermissions.length > limit) report.append("\\n... وصلاحيات أخرى");
            }
            report.append("\\n\\nهذا تحليل معلومات الملف فقط، وليس فحصاً أمنياً يضمن خلو التطبيق من الضرر.");
            new android.app.AlertDialog.Builder(this).setTitle("نتيجة تحليل APK")
                    .setMessage(report.toString()).setPositiveButton("حسناً", null).show();
        } catch (Exception e) {
            showDiagnostic("تعذر تحليل الملف المحدد. جرّب ملف APK آخر.");
        }
    }

    private void showNetwork() {
        ConnectivityManager cm = (ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        String result = "حالة الاتصال غير متاحة";
        if (cm != null && Build.VERSION.SDK_INT >= 23) {
            Network n = cm.getActiveNetwork();
            NetworkCapabilities caps = n == null ? null : cm.getNetworkCapabilities(n);
            if (caps == null) result = "لا يوجد اتصال نشط بالإنترنت";
            else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) result = "متصل عبر Wi-Fi";
            else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) result = "متصل عبر بيانات الهاتف";
            else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) result = "متصل عبر Ethernet";
            else result = "يوجد اتصال نشط";
            if (caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
                result += "\nتم التحقق من الوصول إلى الإنترنت";
            else if (caps != null) result += "\nالاتصال موجود لكن الوصول للإنترنت غير مؤكد";
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle("تشخيص الاتصال").setMessage(result)
                .setPositiveButton("حسناً", null).show();
    }


    private void showCellularDiagnostics() {
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission("android.permission.READ_PHONE_STATE") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.READ_PHONE_STATE"}, 410);
            return;
        }
        try {
            TelephonyManager tm = (TelephonyManager)getSystemService(TELEPHONY_SERVICE);
            if (tm == null) { showDiagnostic("تعذر قراءة معلومات الهاتف."); return; }
            String sim;
            switch (tm.getSimState()) {
                case TelephonyManager.SIM_STATE_READY: sim = "جاهزة"; break;
                case TelephonyManager.SIM_STATE_ABSENT: sim = "غير موجودة"; break;
                case TelephonyManager.SIM_STATE_PIN_REQUIRED: sim = "تحتاج PIN"; break;
                case TelephonyManager.SIM_STATE_PUK_REQUIRED: sim = "تحتاج PUK"; break;
                case TelephonyManager.SIM_STATE_NETWORK_LOCKED: sim = "مقفلة وتحتاج فتح الشبكة"; break;
                default: sim = "غير معروفة أو غير متاحة";
            }
            String operator = tm.getNetworkOperatorName();
            if (TextUtils.isEmpty(operator)) operator = "غير معروف";
            String network = networkType(tm.getDataNetworkType());
            String roaming = tm.isNetworkRoaming() ? "نعم" : "لا";
            String report = "حالة SIM: " + sim
                    + "\nمشغل الشبكة: " + operator
                    + "\nنوع بيانات الشبكة: " + network
                    + "\nالتجوال: " + roaming
                    + "\nحالة قفل SIM/الشبكة: لا توفر واجهة أندرويد العامة حكماً موثوقاً على فتح القفل الرسمي أو إعادة القفل (Relock)."
                    + "\nملاحظة: قد تختلف البيانات حسب الشريحة والشركة وإصدار النظام.";
            showDiagnostic(report);
            if (Build.VERSION.SDK_INT >= 29) {
                try {
                    tm.listen(new PhoneStateListener() {
                        @Override public void onSignalStrengthsChanged(SignalStrength s) {
                            tm.listen(this, PhoneStateListener.LISTEN_NONE);
                            String signal = "مستوى الإشارة: " + s.getLevel() + "/4";
                            
                            showDiagnostic(report + "\n" + signal);
                        }
                    }, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);
                } catch (SecurityException ignored) {}
            }
        } catch (SecurityException e) {
            showDiagnostic("لم يسمح النظام بقراءة معلومات الشريحة. تحقق من إذن الهاتف.");
        } catch (Exception e) {
            showDiagnostic("تعذر إكمال الفحص على هذا الجهاز.");
        }
    }

    private String networkType(int type) {
        switch (type) {
            case TelephonyManager.NETWORK_TYPE_GPRS:
            case TelephonyManager.NETWORK_TYPE_EDGE:
            case TelephonyManager.NETWORK_TYPE_GSM: return "2G";
            case TelephonyManager.NETWORK_TYPE_UMTS:
            case TelephonyManager.NETWORK_TYPE_HSPA:
            case TelephonyManager.NETWORK_TYPE_HSDPA:
            case TelephonyManager.NETWORK_TYPE_HSUPA:
            case TelephonyManager.NETWORK_TYPE_HSPAP:
            case TelephonyManager.NETWORK_TYPE_TD_SCDMA: return "3G";
            case TelephonyManager.NETWORK_TYPE_LTE: return "4G LTE";
            case TelephonyManager.NETWORK_TYPE_NR: return "5G";
            default: return "غير معروف / غير متصل";
        }
    }

    private void showDiagnostic(String message) {
        runOnUiThread(() -> new android.app.AlertDialog.Builder(this)
                .setTitle("تقرير فحص الشبكة")
                .setMessage(message)
                .setPositiveButton("حسناً", null)
                .show());
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 410) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) showCellularDiagnostics();
            else showDiagnostic("لم يتم منح إذن قراءة حالة الهاتف؛ لا يمكن عرض تفاصيل SIM والشبكة.");
        }
    }

    private String batteryInfo() {
        Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return "غير متاح";
        int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        if (level < 0 || scale <= 0) return "غير متاح";
        return (level * 100 / scale) + "%";
    }

    private String memoryInfo() {
        ActivityManager am = (ActivityManager)getSystemService(ACTIVITY_SERVICE);
        if (am == null) return "غير متاح";
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        return formatBytes(mi.totalMem) + " إجمالي";
    }

    private String storageInfo() {
        try {
            android.os.StatFs s = new android.os.StatFs(getFilesDir().getAbsolutePath());
            long total = s.getTotalBytes();
            long free = s.getAvailableBytes();
            return formatBytes(total - free) + " مستخدم من " + formatBytes(total);
        } catch (Exception e) { return "غير متاح"; }
    }

    private String displayInfo() {
        android.util.DisplayMetrics m = new android.util.DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(m);
        return m.widthPixels + " × " + m.heightPixels + "  •  " + m.densityDpi + " dpi";
    }

    private String formatBytes(long bytes) {
        if (bytes >= 1024L*1024*1024) return String.format(java.util.Locale.US, "%.1f GB", bytes/(1024.0*1024*1024));
        return String.format(java.util.Locale.US, "%.0f MB", bytes/(1024.0*1024));
    }


    private void openAppLanguageSettings() {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                Intent i = new Intent("android.settings.APP_LOCALE_SETTINGS");
                i.setData(Uri.parse("package:" + getPackageName()));
                startActivity(i);
                return;
            } catch (Exception ignored) {}
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle("لغة التطبيق")
                .setMessage("هذا الإصدار لا يوفر صفحة مستقلة لتغيير لغة التطبيق. واجهة ABO.KENAN مضبوطة بالعربية، ويمكنك فتح إعدادات لغة الهاتف لاختيار العربية إذا كان النظام يدعمها.")
                .setPositiveButton("إعدادات لغة الهاتف", (d, w) -> openSettings(Settings.ACTION_LOCALE_SETTINGS))
                .setNegativeButton("إغلاق", null)
                .show();
    }

    private void openSettings(String action) {
        try { startActivity(new Intent(action)); }
        catch (Exception e) {
            Toast.makeText(this, "هذا الخيار غير متاح على هذا الجهاز، افتح الإعدادات العامة.", Toast.LENGTH_LONG).show();
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); } catch (Exception ignored) {}
        }
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.RIGHT);
        t.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_RTL);
        return t;
    }

    private LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
}
