package com.abukinan.diagnostics

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.util.Locale

private val Navy = Color(0xFF0F172A)
private val Panel = Color(0xFF1E293B)
private val Cyan = Color(0xFF06B6D4)
private val White = Color(0xFFF8FAFC)
private val Muted = Color(0xFF94A3B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(15, 23, 42)
        window.navigationBarColor = android.graphics.Color.rgb(15, 23, 42)
        setContent { AbuKenanApp() }
    }
}

@Composable
private fun AbuKenanApp() {
    var page by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Navy, surface = Panel, onBackground = White, onSurface = White)) {
        Column(Modifier.fillMaxSize().background(Navy).padding(16.dp)) {
            Text("أبو كنان", color = Cyan, fontWeight = FontWeight.Bold)
            Text("للبرمجيات وخدمات الجوال", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("مختبر تشخيص أندرويد", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("الفحص", "الحساسات", "الحزم", "الأوامر").forEachIndexed { i, s ->
                    FilterChip(selected = page == i, onClick = { page = i }, label = { Text(s) })
                }
            }
            Spacer(Modifier.height(10.dp))
            when (page) { 0 -> DevicePage(); 1 -> SensorsPage(); 2 -> PackagesPage(); else -> CommandsPage() }
        }
    }
}

@Composable
private fun CardInfo(title: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(bottom = 8.dp).background(Panel, RoundedCornerShape(13.dp)).padding(13.dp)) {
        Text(title, color = Cyan, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(value, color = White, fontSize = 13.sp)
    }
}

private fun batteryInfo(a: Activity): String {
    val i = a.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return "غير متاح"
    fun extra(k: String) = i.getIntExtra(k, Int.MIN_VALUE)
    val level = extra(BatteryManager.EXTRA_LEVEL)
    val scale = extra(BatteryManager.EXTRA_SCALE)
    val percent = if (level >= 0 && scale > 0) "${level * 100 / scale}%" else "غير متاح"
    val temp = extra(BatteryManager.EXTRA_TEMPERATURE)
    val volt = extra(BatteryManager.EXTRA_VOLTAGE)
    val bm = a.getSystemService(BatteryManager::class.java)
    val current = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
    val counter = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
    val status = when (extra(BatteryManager.EXTRA_STATUS)) {
        BatteryManager.BATTERY_STATUS_CHARGING -> "يشحن"
        BatteryManager.BATTERY_STATUS_FULL -> "ممتلئة"
        BatteryManager.BATTERY_STATUS_DISCHARGING -> "تفريغ"
        else -> "غير معروف"
    }
    return "الشحن: $percent\nالحالة: $status\nالحرارة: ${if (temp >= 0) "${temp / 10.0} °C" else "غير متاح"}\nالجهد: ${if (volt > 0) "$volt mV" else "غير متاح"}\nالتيار اللحظي: ${if (current != Int.MIN_VALUE) "$current µA" else "غير متاح"}\nعداد الشحنة: ${if (counter > 0) "$counter µAh" else "غير متاح"}"
}

private fun fullReport(a: Activity): String {
    val s = StatFs(Environment.getDataDirectory().path)
    fun gb(n: Long) = String.format(Locale.US, "%.2f GB", n / 1073741824.0)
    return "أبو كنان للبرمجيات وخدمات الجوال\nالشركة: ${Build.MANUFACTURER}\nالطراز: ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\nالتصحيح الأمني: ${Build.VERSION.SECURITY_PATCH}\nBootloader: ${Build.BOOTLOADER}\nالتخزين المستخدم: ${gb(s.totalBytes-s.availableBytes)} من ${gb(s.totalBytes)}\n\nالبطارية:\n${batteryInfo(a)}"
}

private fun saveTxt(a: Activity, filename: String, text: String) {
    try {
        val v = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, filename)
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = a.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v)
        if (uri != null) a.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(text) }
        android.widget.Toast.makeText(a, if (uri != null) "حُفظ في Downloads" else "تعذر الحفظ", android.widget.Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        android.widget.Toast.makeText(a, "فشل الحفظ: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun DevicePage() {
    val a = LocalContext.current as Activity
    var report by remember { mutableStateOf(fullReport(a)) }
    Column {
        CardInfo("معلومات الجهاز والبطارية", report, Modifier.weight(1f, fill = false))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { report = fullReport(a) }) { Text("تحديث") }
            OutlinedButton(onClick = {
                (a.getSystemService(Activity.CLIPBOARD_SERVICE) as android.content.ClipboardManager)
                    .setPrimaryClip(android.content.ClipData.newPlainText("تقرير الجهاز", report))
            }) { Text("نسخ") }
            OutlinedButton(onClick = { saveTxt(a, "AbuKenan-Report.txt", report) }) { Text("حفظ TXT") }
        }
    }
}

@Composable
private fun SensorsPage() {
    val ctx = LocalContext.current
    val sm = remember { ctx.getSystemService(SensorManager::class.java) }
    val accelerometer = remember { sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val light = remember { sm.getDefaultSensor(Sensor.TYPE_LIGHT) }
    var acc by remember { mutableStateOf("غير متاح") }
    var lux by remember { mutableStateOf("غير متاح") }
    val all = remember { sm.getSensorList(Sensor.TYPE_ALL) }
    DisposableEffect(sm) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                val value = e.values.joinToString(" ، ") { String.format(Locale.US, "%.2f", it) }
                if (e.sensor.type == Sensor.TYPE_ACCELEROMETER) acc = "$value m/s²"
                if (e.sensor.type == Sensor.TYPE_LIGHT) lux = "$value lux"
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accelerometer?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
        light?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
        onDispose { sm.unregisterListener(listener) }
    }
    LazyColumn {
        item { CardInfo("التسارع", acc) }
        item { CardInfo("الإضاءة", lux) }
        item { Text("قائمة الحساسات (${all.size})", color = Cyan, fontWeight = FontWeight.Bold) }
        items(all) { CardInfo(it.name, "النوع: ${it.type}\nالشركة: ${it.vendor}\nالإصدار: ${it.version}") }
    }
}

private data class AppRow(val title: String, val pkg: String, val system: Boolean, val apk: String)

@Composable
private fun PackagesPage() {
    val ctx = LocalContext.current
    val pm = ctx.packageManager
    var search by remember { mutableStateOf("") }
    var system by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    val apps = remember {
        @Suppress("DEPRECATION")
        pm.getInstalledApplications(PackageManager.GET_META_DATA).map {
            AppRow(pm.getApplicationLabel(it).toString(), it.packageName,
                (it.flags and ApplicationInfo.FLAG_SYSTEM) != 0, it.sourceDir ?: "")
        }.sortedBy { it.title.lowercase(Locale.getDefault()) }
    }
    Column {
        BasicTextField(search, { search = it }, Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(9.dp)).padding(12.dp),
            singleLine = true, textStyle = TextStyle(color = White), decorationBox = { inner ->
                if (search.isEmpty()) Text("بحث باسم التطبيق أو الحزمة", color = Muted)
                inner()
            })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(system, { system = it })
            Text("إظهار تطبيقات النظام", color = White)
        }
        if (notice.isNotBlank()) Text(notice, color = Cyan, fontSize = 12.sp)
        LazyColumn {
            items(apps.filter { (system || !it.system) && (it.title.contains(search, true) || it.pkg.contains(search, true)) }) { app ->
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(Panel, RoundedCornerShape(10.dp)).padding(12.dp)) {
                    Text(app.title, color = White, fontWeight = FontWeight.Bold)
                    Text(app.pkg, color = Muted, fontSize = 11.sp)
                    Text("استخراج APK إلى Downloads", color = Cyan, modifier = Modifier.clickable {
                        try {
                            val values = ContentValues().apply {
                                put(MediaStore.Downloads.DISPLAY_NAME, "${app.pkg}.apk")
                                put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                            }
                            val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                            if (uri != null) {
                                ctx.contentResolver.openOutputStream(uri)?.use { out -> File(app.apk).inputStream().use { it.copyTo(out) } }
                                notice = "تم استخراج التطبيق إلى Downloads"
                            } else notice = "تعذر إنشاء الملف"
                        } catch (e: Exception) { notice = "فشل الاستخراج: ${e.message}" }
                    }.padding(top = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun CommandsPage() {
    val ctx = LocalContext.current
    val safeCommands = listOf(
        "معلومات النواة" to "uname -a",
        "إصدار أندرويد" to "getprop ro.build.version.release",
        "مستوى API" to "getprop ro.build.version.sdk",
        "الشركة والطراز" to "getprop ro.product.manufacturer && getprop ro.product.model",
        "مساحة /data" to "df -h /data",
        "مدة التشغيل" to "uptime"
    )
    var output by remember { mutableStateOf("اختر استعلاماً من القائمة. الأوامر للقراءة فقط ومحددة مسبقاً.") }
    Column {
        Text("منفذ استعلامات النظام", color = Cyan, fontWeight = FontWeight.Bold)
        Text("لا يسمح بتنفيذ أوامر حرة أو تغيير إعدادات النظام.", color = Muted, fontSize = 11.sp)
        LazyColumn(Modifier.weight(1f)) {
            items(safeCommands) { (label, command) ->
                CardInfo(label, "اضغط للتنفيذ", Modifier.clickable {
                    output = try {
                        val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
                        val result = p.inputStream.bufferedReader().use { it.readText() }
                        p.waitFor()
                        result.ifBlank { "لا توجد مخرجات" }.take(5000)
                    } catch (e: Exception) { "تعذر التنفيذ: ${e.message}" }
                })
            }
        }
        CardInfo("المخرجات", output)
        OutlinedButton(onClick = {
            (ctx.getSystemService(Activity.CLIPBOARD_SERVICE) as android.content.ClipboardManager)
                .setPrimaryClip(android.content.ClipData.newPlainText("Output", output))
        }) { Text("نسخ المخرجات") }
    }
}
