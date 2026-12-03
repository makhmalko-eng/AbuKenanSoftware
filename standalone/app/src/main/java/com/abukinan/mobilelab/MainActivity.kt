package com.abukinan.mobilelab

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.hardware.Sensor
import android.hardware.SensorManager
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Ink = Color(0xFF0F172A)
private val Panel = Color(0xFF1E293B)
private val Cyan = Color(0xFF06B6D4)
private val White = Color(0xFFF8FAFC)
private val Soft = Color(0xFFCBD5E1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(15, 23, 42)
        window.navigationBarColor = android.graphics.Color.rgb(15, 23, 42)
        setContent { LabApp() }
    }
}

private data class Entry(val name: String, val value: String)
private data class Code(val maker: String, val name: String, val value: String, val note: String)

@Composable
private fun LabApp() {
    var page by remember { mutableStateOf("الرئيسية") }
    val pages = listOf("الرئيسية", "معلومات الهاتف", "البطارية", "التخزين", "المعالج", "الشبكة", "الحساسات", "الحماية", "الشركات", "الأكواد", "ADB", "تقارير وسجل")
    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Ink, surface = Panel, onPrimary = Ink, onBackground = White, onSurface = White)) {
        Column(Modifier.fillMaxSize().background(Ink).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("أبوكنان", color = White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Text("للبرمجيات وخدمات الجوال", color = Cyan, fontSize = 14.sp)
                    Text("ABU KENAN • MOBILE LAB 2.0", color = Soft, fontSize = 10.sp)
                }
                Text("⌁", color = Cyan, fontSize = 42.sp)
            }
            Spacer(Modifier.height(12.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(pages) { p ->
                    FilterChip(selected = page == p, onClick = { page = p }, label = { Text(p) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Cyan, selectedLabelColor = Ink, labelColor = White))
                }
            }
            Spacer(Modifier.height(10.dp))
            when (page) {
                "الرئيسية" -> Home { page = it }
                "معلومات الهاتف" -> DeviceScreen()
                "البطارية" -> BatteryScreen()
                "التخزين" -> StorageScreen()
                "المعالج" -> CpuScreen()
                "الشبكة" -> NetworkScreen()
                "الحساسات" -> SensorsScreen()
                "الحماية" -> SecurityScreen()
                "الشركات" -> BrandsScreen()
                "الأكواد" -> CodesScreen()
                "ADB" -> AdbScreen()
                else -> RecordsScreen()
            }
        }
    }
}

@Composable
private fun CardBlock(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 9.dp).background(Panel, RoundedCornerShape(15.dp)).padding(14.dp)) {
        Text(title, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.height(5.dp))
        Text(body, color = White, fontSize = 13.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun Home(open: (String) -> Unit) {
    LazyColumn {
        item { CardBlock("مختبر مستقل جديد", "هذا إصدار مستقل عن التطبيق السابق، بمعرّف تثبيت منفصل وملفات بناء وقاعدة بيانات خاصة. يعمل دون اتصال للميزات المحلية.") }
        items(listOf(
            "معلومات الهاتف" to "هوية الجهاز وإصدار النظام وتصحيح الأمان",
            "البطارية" to "الشحن والحرارة والجهد والتيار المتاح",
            "التخزين" to "مساحة قسم بيانات المستخدم",
            "المعالج" to "SoC وABI والأنوية المتاحة",
            "الشبكة" to "نوع الاتصال والتحقق من الإنترنت",
            "الحساسات" to "قائمة مستشعرات الجهاز",
            "الحماية" to "مؤشرات النظام القابلة للقراءة فقط",
            "الشركات" to "اختصارات إعدادات الشركات",
            "الأكواد" to "أكواد تشخيص مع ملاحظات توافق",
            "ADB" to "مرجع أوامر تشخيص آمنة للقراءة",
            "تقارير وسجل" to "تصدير التقرير وحفظ ملاحظات محلية"
        )) { (title, sub) ->
            Row(Modifier.fillMaxWidth().padding(bottom = 7.dp).background(Panel, RoundedCornerShape(13.dp)).clickable { open(title) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(title, color = White, fontWeight = FontWeight.Bold); Text(sub, color = Soft, fontSize = 11.sp) }
                Text("‹", color = Cyan, fontSize = 26.sp)
            }
        }
    }
}

private fun deviceEntries(): List<Entry> = listOf(
    Entry("الشركة المصنّعة", Build.MANUFACTURER), Entry("العلامة", Build.BRAND),
    Entry("الطراز", Build.MODEL), Entry("اسم الجهاز", Build.DEVICE),
    Entry("اللوحة", Build.BOARD), Entry("المنتج", Build.PRODUCT),
    Entry("الشريحة SoC", if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL.ifBlank { "غير متاح" } else "غير مكشوف في هذا الإصدار"),
    Entry("العتاد", Build.HARDWARE), Entry("إصدار Android", Build.VERSION.RELEASE),
    Entry("API", Build.VERSION.SDK_INT.toString()), Entry("البناء", Build.DISPLAY),
    Entry("تصحيح الأمان", Build.VERSION.SECURITY_PATCH), Entry("النواة", System.getProperty("os.version") ?: "غير متاح"),
    Entry("Bootloader", Build.BOOTLOADER), Entry("ABI", Build.SUPPORTED_ABIS.joinToString())
)

@Composable
private fun DeviceScreen() {
    LazyColumn {
        item { CardBlock("بيانات الجهاز", "قراءة من واجهات Android الرسمية. قد تخفي الشركة بعض البيانات أو تعرض قيماً عامة.") }
        items(deviceEntries()) { CardBlock(it.name, it.value.ifBlank { "غير متاح" }) }
    }
}

private fun batteryReport(context: Context): String {
    val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return "بيانات البطارية غير متاحة"
    val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    val temp = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
    val voltage = i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
    val bm = context.getSystemService(BatteryManager::class.java)
    val current = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
    val status = when (i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
        BatteryManager.BATTERY_STATUS_CHARGING -> "قيد الشحن"
        BatteryManager.BATTERY_STATUS_FULL -> "ممتلئة"
        BatteryManager.BATTERY_STATUS_DISCHARGING -> "تفريغ"
        else -> "غير معروف"
    }
    return "الشحن: ${if (level >= 0 && scale > 0) level * 100 / scale else "غير متاح"}%\nالحالة: $status\nالحرارة: ${if (temp >= 0) "${temp / 10.0} °C" else "غير متاح"}\nالجهد: ${if (voltage > 0) "$voltage mV" else "غير متاح"}\nالتيار: ${if (current != Int.MIN_VALUE) "$current µA" else "غير متاح"}\nصحة البطارية ودورات الشحن قد لا تكون متاحة للتطبيق."
}

@Composable
private fun BatteryScreen() {
    val ctx = LocalContext.current
    var report by remember { mutableStateOf(batteryReport(ctx)) }
    Column {
        CardBlock("قراءة البطارية", report)
        ActionButton("تحديث القراءة") { report = batteryReport(ctx) }
    }
}

@Composable
private fun StorageScreen() {
    val s = remember { StatFs(Environment.getDataDirectory().path) }
    val total = s.totalBytes
    val free = s.availableBytes
    fun gb(v: Long) = String.format(Locale.US, "%.2f GB", v / 1073741824.0)
    Column {
        CardBlock("التخزين الداخلي", "الإجمالي: ${gb(total)}\nالمستخدم: ${gb(total-free)}\nالمتاح: ${gb(free)}")
        LinearProgressIndicator(progress = { if (total > 0) (total-free).toFloat()/total else 0f }, color = Cyan, trackColor = Panel, modifier = Modifier.fillMaxWidth())
        CardBlock("ملاحظة", "هذه مساحة قسم بيانات المستخدم وليست بالضرورة السعة التسويقية الكاملة.")
    }
}

@Composable
private fun CpuScreen() {
    val soc = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL.ifBlank { "غير متاح" } else "غير متاح"
    CardBlock("معلومات المعالج", "SoC: $soc\nالمنصة: ${Build.HARDWARE}\nالمعالجات المنطقية المتاحة: ${Runtime.getRuntime().availableProcessors()}\nABI: ${Build.SUPPORTED_ABIS.joinToString()}\nقد لا يسمح Android بقراءة اسم GPU أو تردد كل نواة دون صلاحيات خاصة؛ لن نخمنها.")
}

private fun networkReport(context: Context): String {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val n = cm.activeNetwork ?: return "لا يوجد اتصال نشط حالياً."
    val c = cm.getNetworkCapabilities(n) ?: return "تعذر قراءة خصائص الاتصال."
    val types = mutableListOf<String>()
    if (c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) types += "Wi-Fi"
    if (c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) types += "شبكة الهاتف"
    if (c.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) types += "Ethernet"
    if (c.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) types += "VPN"
    return "النوع: ${types.joinToString(" + ").ifBlank { "غير محدد" }}\nإنترنت معلن: ${c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)}\nالوصول متحقق: ${c.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)}\nاتصال محسوب البيانات: ${cm.isActiveNetworkMetered}\nقوة إشارة الشريحة وفتح قفل الشبكة لا يمكن إثباتهما من هذه القراءة."
}

@Composable
private fun NetworkScreen() {
    val ctx = LocalContext.current
    var value by remember { mutableStateOf(networkReport(ctx)) }
    Column {
        CardBlock("فحص الشبكة", value)
        ActionButton("إعادة الفحص") { value = networkReport(ctx) }
        ActionButton("فتح إعدادات الشبكة") { ctx.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
    }
}

@Composable
private fun SensorsScreen() {
    val ctx = LocalContext.current
    val list = remember { ctx.getSystemService(SensorManager::class.java).getSensorList(Sensor.TYPE_ALL) }
    LazyColumn {
        item { CardBlock("الحساسات", "عدد الحساسات: ${list.size}. تُعرض بيانات التعريف فقط.") }
        items(list) { CardBlock(it.name, "النوع: ${it.type}\nالشركة: ${it.vendor}\nالدقة: ${it.resolution}\nالطاقة: ${it.power} mA") }
    }
}

@Composable
private fun SecurityScreen() {
    val verifiedBoot = Build.TAGS?.contains("test-keys", true) == true
    CardBlock("مؤشرات قابلة للقراءة", "إصدار النظام: ${Build.VERSION.RELEASE}\nتصحيح الأمان: ${Build.VERSION.SECURITY_PATCH}\nوسوم البناء تشير إلى test-keys: $verifiedBoot\n\nهذه ليست نتيجة فحص Knox أو FRP أو MDM أو قفل الشبكة أو سلامة Play Integrity. يلزم فحص متخصص أو واجهات الشركة الرسمية. التطبيق لا يزيل ولا يتجاوز أي حماية.")
}

private val makers = listOf("Samsung", "Xiaomi / Redmi / POCO", "Huawei", "Motorola", "Google Pixel", "OnePlus", "OPPO", "vivo", "realme", "Sony", "TECNO", "Infinix")
@Composable
private fun BrandsScreen() {
    val ctx = LocalContext.current
    LazyColumn {
        item { CardBlock("أدوات الشركات", "اختصارات عامة إلى صفحات Android. لا توجد قائمة سرية موحدة، والتوفر يعتمد على الطراز والبرنامج الثابت.") }
        items(makers) { m ->
            Column(Modifier.fillMaxWidth().padding(bottom = 7.dp).background(Panel, RoundedCornerShape(12.dp)).padding(12.dp)) {
                Text(m, color = White, fontWeight = FontWeight.Bold)
                Text("فتح معلومات الجهاز", color = Cyan, modifier = Modifier.clickable {
                    try { ctx.startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)) } catch (_: Exception) { }
                }.padding(top = 8.dp))
            }
        }
    }
}

private val codeList = listOf(
    Code("عام", "معلومات IMEI", "*#06#", "يعرض معرفات الجهاز. لا تشاركها علناً ولا تحفظها في سجل التطبيق."),
    Code("Samsung", "قائمة اختبار العتاد", "*#0*#", "قد تعمل على بعض البرامج الثابتة فقط؛ قد تحجبها شركات الاتصالات."),
    Code("Xiaomi", "قائمة CIT", "*#*#6484#*#*", "قد تعمل على بعض الطرازات والإصدارات فقط.")
)
@Composable
private fun CodesScreen() {
    var query by remember { mutableStateOf("") }
    val ctx = LocalContext.current
    Column {
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("بحث") }, modifier = Modifier.fillMaxWidth())
        LazyColumn {
            items(codeList.filter { it.name.contains(query, true) || it.maker.contains(query, true) || it.value.contains(query, true) }) { c ->
                CardBlock("${c.maker} • ${c.name}", "${c.value}\n${c.note}")
                ActionButton("نسخ الكود") {
                    (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("code", c.value))
                }
            }
        }
    }
}

private val adbCommands = listOf(
    "adb devices" to "عرض الأجهزة المتصلة وتصريحها.",
    "adb shell getprop ro.product.model" to "قراءة طراز الجهاز.",
    "adb shell getprop ro.build.version.release" to "قراءة إصدار Android.",
    "adb shell dumpsys battery" to "عرض بيانات البطارية التشخيصية.",
    "adb shell df -h" to "عرض أنظمة الملفات والمساحة."
)
@Composable
private fun AdbScreen() {
    val ctx = LocalContext.current
    LazyColumn {
        item { CardBlock("مرجع ADB آمن", "هذه أوامر قراءة وتشخيص. تحتاج تثبيت Android Platform Tools وتفعيل USB debugging وموافقة صاحب الجهاز. لا ينفذ التطبيق الأوامر بنفسه.") }
        items(adbCommands) { (cmd, desc) ->
            CardBlock(cmd, desc)
            ActionButton("نسخ الأمر") { (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("ADB", cmd)) }
        }
    }
}

@Composable
private fun RecordsScreen() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("lab_records", Context.MODE_PRIVATE) }
    var note by remember { mutableStateOf(prefs.getString("notes", "") ?: "") }
    val report = remember { deviceEntries().joinToString("\n") { "${it.name}: ${it.value}" } }
    Column {
        CardBlock("تصدير تقرير الجهاز", "يمكن مشاركة تقرير معلومات النظام. لا يتضمن IMEI أو الرقم التسلسلي أو بيانات شخصية.")
        ActionButton("مشاركة التقرير") {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "تقرير مختبر أبوكنان\n$report")
            ctx.startActivity(Intent.createChooser(send, "مشاركة التقرير"))
        }
        CardBlock("سجل الفني المحلي", "الملاحظات تحفظ على هذا الهاتف فقط.")
        BasicTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(12.dp), textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 14.sp))
        Spacer(Modifier.height(8.dp))
        ActionButton("حفظ الملاحظات") { prefs.edit().putString("notes", note).apply() }
        ActionButton("مسح الملاحظات") { note = ""; prefs.edit().remove("notes").apply() }
    }
}

@Composable
private fun ActionButton(label: String, action: () -> Unit) {
    Button(onClick = { try { action() } catch (_: Exception) { } }, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink), modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp)) {
        Text(label, fontWeight = FontWeight.Bold)
    }
}
