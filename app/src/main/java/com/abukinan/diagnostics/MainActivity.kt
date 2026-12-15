package com.abukinan.diagnostics

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.telephony.TelephonyManager
import android.provider.Settings
import android.content.Context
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

private val Brown = Color(0xFF3B281D)
private val Brown2 = Color(0xFF563D2B)
private val Beige = Color(0xFFF0DFC4)
private val Gold = Color(0xFFC69B68)
private val Muted = Color(0xFFCBB99F)
private val Card = Color(0xFF493323)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(59,40,29)
        window.navigationBarColor = android.graphics.Color.rgb(59,40,29)
        setContent { AbuKenanApp() }
    }
}

private data class Tool(val title: String, val detail: String, val action: (() -> Unit)? = null)

@Composable
private fun AbuKenanApp() {
    var page by remember { mutableStateOf("الرئيسية") }
    val pages = listOf("الرئيسية", "معلومات الهاتف", "البطارية", "التخزين", "المعالج", "الشبكة", "الحساسات", "الشركات", "الأكواد", "أدوات")
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Brown, surface = Card, onPrimary = Brown, onBackground = Beige, onSurface = Beige)) {
        Column(Modifier.fillMaxSize().background(Brown).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("أبوكنان", color = Beige, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    Text("للبرمجيات وخدمات الجوال", color = Gold, fontSize = 13.sp)
                    Text("ABU KENAN  •  MOBILE LAB", color = Muted, fontSize = 10.sp)
                }
                Text("⌁", color = Gold, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("مرحباً بك في مختبر أبوكنان", color = Beige, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("أدوات تشخيص ومعلومات الهاتف في مكان واحد", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                items(pages) { p ->
                    FilterChip(selected = page == p, onClick = { page = p }, label = { Text(p) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Brown, labelColor = Beige))
                }
            }
            Spacer(Modifier.height(12.dp))
            when (page) {
                "الرئيسية" -> HomePage { page = it }
                "معلومات الهاتف" -> DevicePage()
                "البطارية" -> BatteryPage()
                "التخزين" -> StoragePage()
                "المعالج" -> CpuPage()
                "الشبكة" -> NetworkPage()
                "الحساسات" -> SensorsPage()
                "الشركات" -> BrandsPage()
                "الأكواد" -> CodesPage()
                else -> UtilitiesPage()
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(bottom = 9.dp).background(Card, RoundedCornerShape(15.dp)).padding(14.dp)) {
        Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(5.dp))
        Text(value, color = Beige, fontSize = 13.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun HomePage(open: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            InfoCard("ابدأ من هنا", "افحص جهازك واعرف مواصفاته ومعلومات النظام والبطارية والمعالج. النتائج تعتمد على المعلومات التي يسمح Android بقراءتها.")
        }
        items(listOf(
            "معلومات الهاتف" to "الشركة والطراز وإصدار Android والبناء الأمني",
            "البطارية" to "مستوى الشحن والحرارة والجهد والتيار عند توفرها",
            "التخزين" to "المساحة الكلية والمتاحة والمستخدمة",
            "المعالج" to "المعمارية والأنوية والترددات وبيانات الرسوميات",
            "الشبكة" to "نوع الاتصال والإنترنت وخصائص الشبكة المتاحة",
            "الحساسات" to "قائمة الحساسات الموجودة في الجهاز",
            "الشركات" to "أدوات واختصارات رسمية حسب الشركة",
            "الأكواد" to "موسوعة أكواد موثقة مع شرح وتوافق",
            "أدوات" to "إعدادات النظام والتواصل مع أبوكنان"
        )) { (name, desc) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(Card, RoundedCornerShape(14.dp))
                .clickable { open(name) }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(name, color = Beige, fontWeight = FontWeight.Bold)
                    Text(desc, color = Muted, fontSize = 11.sp)
                }
                Text("‹", color = Gold, fontSize = 27.sp)
            }
        }
    }
}

private fun readSocModel(): String = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL.takeIf { it.isNotBlank() } ?: "غير متاح" else "غير متاح في هذا الإصدار من Android"

private fun deviceInfo(): List<Pair<String,String>> = listOf(
    "الشركة" to Build.MANUFACTURER,
    "العلامة التجارية" to Build.BRAND,
    "الطراز" to Build.MODEL,
    "اسم الجهاز" to Build.DEVICE,
    "اللوحة" to Build.BOARD,
    "المنتج" to Build.PRODUCT,
    "الشريحة / SoC" to readSocModel(),
    "إصدار Android" to Build.VERSION.RELEASE,
    "مستوى API" to Build.VERSION.SDK_INT.toString(),
    "إصدار البناء" to Build.DISPLAY,
    "مستوى تصحيح الأمان" to Build.VERSION.SECURITY_PATCH,
    "النواة" to System.getProperty("os.version", "غير متاح"),
    "معمارية النظام" to Build.SUPPORTED_ABIS.joinToString(),
    "Bootloader" to Build.BOOTLOADER
)

@Composable
private fun DevicePage() {
    LazyColumn {
        item { InfoCard("معلومات الجهاز", "تُقرأ مباشرة من واجهات Android الرسمية. بعض الحقول قد تكون فارغة أو عامة حسب الشركة.") }
        items(deviceInfo()) { (k,v) -> InfoCard(k,v) }
    }
}

private fun batteryText(context: Context): String {
    val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return "بيانات البطارية غير متاحة"
    val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    val temp = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
    val voltage = i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
    val status = when(i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
        BatteryManager.BATTERY_STATUS_CHARGING -> "قيد الشحن"
        BatteryManager.BATTERY_STATUS_FULL -> "ممتلئة"
        BatteryManager.BATTERY_STATUS_DISCHARGING -> "تفريغ"
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "لا تشحن حالياً"
        else -> "غير معروف"
    }
    val bm = context.getSystemService(BatteryManager::class.java)
    val current = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
    val capacity = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    return "نسبة الشحن: ${if(level >= 0 && scale > 0) level*100/scale else "غير متاح"}%\nالحالة: $status\nالحرارة: ${if(temp >= 0) String.format(Locale.US,"%.1f °C",temp/10.0) else "غير متاح"}\nالجهد: ${if(voltage > 0) "$voltage mV" else "غير متاح"}\nالتيار اللحظي: ${if(current != Int.MIN_VALUE) "$current µA" else "غير متاح"}\nالسعة المعروضة من النظام: ${if(capacity >= 0) "$capacity%" else "غير متاحة"}\n\nتنبيه: صحة البطارية وعدد دورات الشحن لا تكشفهما كل الأجهزة."
}

@Composable
private fun BatteryPage() {
    val ctx = LocalContext.current
    var value by remember { mutableStateOf(batteryText(ctx)) }
    Column {
        InfoCard("مختبر البطارية", value)
        Button(onClick = { value = batteryText(ctx) }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Brown)) { Text("تحديث القراءة") }
    }
}

@Composable
private fun StoragePage() {
    val s = remember { StatFs(Environment.getDataDirectory().path) }
    val total = s.totalBytes
    val free = s.availableBytes
    val used = total - free
    fun fmt(n: Long) = String.format(Locale.US, "%.2f GB", n / 1073741824.0)
    Column {
        InfoCard("التخزين الداخلي", "السعة الكلية: ${fmt(total)}\nالمستخدم: ${fmt(used)}\nالمتاح: ${fmt(free)}")
        LinearProgressIndicator(progress = { if(total > 0) used.toFloat()/total else 0f }, modifier = Modifier.fillMaxWidth().height(9.dp), color = Gold, trackColor = Card)
        Spacer(Modifier.height(12.dp))
        InfoCard("ملاحظة", "هذه قراءة لمساحة قسم بيانات المستخدم، وليست بالضرورة السعة التسويقية الكاملة للهاتف.")
    }
}

@Composable
private fun CpuPage() {
    val cores = Runtime.getRuntime().availableProcessors()
    val abi = Build.SUPPORTED_ABIS.joinToString()
    val soc = readSocModel()
    val cpu = Build.HARDWARE
    InfoCard("مختبر المعالج", "الشريحة (SoC): $soc\nمنصة العتاد: $cpu\nعدد وحدات المعالجة التي يعلنها النظام: $cores\nمعمارية ABI: $abi\n\nملاحظة: قد لا يكشف Android اسم GPU أو تردد كل نواة أو اسم المعالج التجاري بدقة دون صلاحيات خاصة. لن نخمن هذه البيانات.")
}


private fun readNetworkInfo(context: Context): String {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = manager.activeNetwork
        ?: return "حالة الاتصال: لا يوجد اتصال نشط حاليا\\nتحقق من Wi-Fi أو بيانات الهاتف."
    val caps = manager.getNetworkCapabilities(network)
        ?: return "تعذر قراءة خصائص الاتصال الحالي."
    val transports = mutableListOf<String>()
    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) transports += "Wi-Fi"
    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) transports += "شبكة الهاتف"
    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) transports += "Ethernet"
    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) transports += "VPN"
    if (transports.isEmpty()) transports += "غير محدد"
    val internet = if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) "متاح نظريا" else "غير معلن"
    val validated = if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "نعم" else "لا / لم يتم التحقق"
    val metered = if (manager.isActiveNetworkMetered) "نعم" else "لا"
    val vpn = if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) "مكتشف" else "غير مكتشف"
    return "نوع الاتصال: ${transports.joinToString(" + ")}\\nالإنترنت: $internet\\nتم التحقق من الوصول للإنترنت: $validated\\nالاتصال محسوب البيانات: $metered\\nVPN: $vpn\\n\\nملاحظة: Android لا يسمح للتطبيق العادي بقراءة كل تفاصيل الشبكة أو قوة إشارة الشريحة بدقة على جميع الأجهزة."
}

private fun simLockStatus(context: Context): String {
    val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    return when (tm.simState) {
        TelephonyManager.SIM_STATE_NETWORK_LOCKED ->
            "تم رصد حالة SIM_NETWORK_LOCKED. قد تكون الشريحة بحاجة إلى رمز فتح الشبكة."
        TelephonyManager.SIM_STATE_READY ->
            "الشريحة جاهزة للعمل. هذه النتيجة لا تثبت أن الهاتف مفتوح لجميع الشبكات."
        TelephonyManager.SIM_STATE_ABSENT -> "لا توجد شريحة SIM في الجهاز."
        TelephonyManager.SIM_STATE_PIN_REQUIRED -> "الشريحة تطلب رمز PIN؛ لا يمكن الحكم على قفل الشبكة الآن."
        TelephonyManager.SIM_STATE_PUK_REQUIRED -> "الشريحة تطلب رمز PUK؛ لا يمكن الحكم على قفل الشبكة الآن."
        TelephonyManager.SIM_STATE_NOT_READY -> "الشريحة غير جاهزة؛ أعد المحاولة بعد تسجيلها."
        TelephonyManager.SIM_STATE_PERM_DISABLED -> "الشريحة معطلة؛ تواصل مع مشغل الشبكة."
        else -> "حالة الشريحة غير معروفة على هذا الجهاز."
    }
}

@Composable
private fun NetworkPage() {
    val ctx = LocalContext.current
    var value by remember { mutableStateOf(readNetworkInfo(ctx)) }
    var simValue by remember { mutableStateOf(simLockStatus(ctx)) }
    Column {
        InfoCard("فحص الشبكة والاتصال", value)
        InfoCard("فحص مؤشرات قفل الشريحة", simValue)
        InfoCard(
            "هل الهاتف مفتوح الشبكة رسمياً؟",
            "لا يمكن تأكيد حالة Network Lock بشكل نهائي عبر واجهات Android العامة. إذا كانت الشريحة جاهزة فهذا مؤشر فقط، وليس شهادة فتح رسمي. للتأكد جرّب شريحة فعّالة من مشغل آخر، ثم اطلب تأكيد IMEI من شركة الاتصالات الأصلية أو جهة معتمدة."
        )
        InfoCard(
            "حدود الفحص",
            "هذا الفحص لا يفك قفل الشبكة ولا يتجاوز حماية المشغل. بعض الشركات لا تعرض حالة القفل للنظام، وقد تختلف النتيجة حسب الطراز وإصدار البرنامج."
        )
        Button(onClick = {
            value = readNetworkInfo(ctx)
            simValue = simLockStatus(ctx)
        }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Brown)) {
            Text("إعادة الفحص")
        }
        Spacer(Modifier.height(8.dp))
        UtilityButton("فتح إعدادات الشبكة", "إدارة Wi-Fi وبيانات الهاتف") {
            ctx.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
        }
    }
}

@Composable
private fun SensorsPage() {
    val ctx = LocalContext.current
    val sm = remember { ctx.getSystemService(SensorManager::class.java) }
    val sensors = remember { sm.getSensorList(Sensor.TYPE_ALL) }
    LazyColumn {
        item { InfoCard("مختبر الحساسات", "عدد الحساسات المكتشفة: ${sensors.size}. القائمة للقراءة فقط.") }
        items(sensors) { s -> InfoCard(s.name, "الشركة: ${s.vendor}\nالنوع: ${s.type}\nالإصدار: ${s.version}\nالدقة: ${s.resolution}\nاستهلاك الطاقة المعلن: ${s.power} mA") }
    }
}

private val brands = listOf("Samsung", "Xiaomi / Redmi / POCO", "Huawei", "Motorola", "Google Pixel", "OnePlus", "OPPO", "vivo", "realme", "Sony", "TECNO", "Infinix")
@Composable
private fun BrandsPage() {
    val ctx = LocalContext.current
    LazyColumn {
        item { InfoCard("أدوات الشركات", "اختر الشركة لعرض الاختصارات العامة المتاحة. ظهور القائمة يعتمد على الطراز وإصدار النظام.") }
        items(brands) { brand ->
            Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Card, RoundedCornerShape(13.dp)).padding(14.dp)) {
                Text(brand, color = Beige, fontWeight = FontWeight.Bold)
                Text("اختصارات الإعدادات العامة", color = Muted, fontSize = 11.sp)
                Text("فتح معلومات الجهاز", color = Gold, modifier = Modifier.clickable {
                    try { ctx.startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                }.padding(top = 8.dp))
            }
        }
    }
}

private data class CodeInfo(val title:String, val code:String, val desc:String, val warning:String)
private val codes = listOf(
    CodeInfo("معلومات IMEI", "*#06#", "يعرض معرفات الجهاز التي يسمح النظام بعرضها. لا تشاركها علناً.", "معلومة حساسة؛ لا تحفظها أو ترسلها للآخرين."),
    CodeInfo("معلومات واختبار سامسونج", "*#0*#", "قائمة اختبار أجهزة Samsung التي تسمح البرامج الثابتة بفتحها.", "قد لا تعمل على كل الطرازات أو إصدارات شركة الاتصالات."),
    CodeInfo("قائمة معلومات Xiaomi", "*#*#6484#*#*", "قد تفتح قائمة CIT لاختبارات العتاد في بعض أجهزة Xiaomi.", "التوفر يختلف حسب الطراز والمنطقة وإصدار النظام.")
)
@Composable
private fun CodesPage() {
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    Column {
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("ابحث عن كود أو وظيفة") }, modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Beige, unfocusedTextColor = Beige, focusedBorderColor = Gold, unfocusedBorderColor = Muted))
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(codes.filter { it.title.contains(query,true) || it.code.contains(query,true) || it.desc.contains(query,true) }) { c ->
                InfoCard(c.title, "الكود: ${c.code}\nالشرح: ${c.desc}\nتنبيه: ${c.warning}")
                OutlinedButton(onClick = {
                    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("كود", c.code))
                }) { Text("نسخ الكود", color = Beige) }
            }
        }
    }
}

@Composable
private fun UtilitiesPage() {
    val ctx = LocalContext.current
    LazyColumn {
        item {
            InfoCard("اختصارات آمنة", "تفتح صفحات إعدادات Android الرسمية، وقد يختلف توفرها حسب الشركة.")
            UtilityButton("معلومات التطبيقات", "إدارة التطبيقات والأذونات") { ctx.startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS)) }
            UtilityButton("إعدادات الشبكة والإنترنت", "Wi-Fi وشبكة الهاتف") { ctx.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
            UtilityButton("إعدادات البطارية", "عرض استخدام الطاقة") { ctx.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) }
            UtilityButton("إعدادات اللغة", "اللغة والمنطقة") { ctx.startActivity(Intent(Settings.ACTION_LOCALE_SETTINGS)) }
            UtilityButton("التواصل عبر واتساب", "+967775181877") {
                val url = "https://wa.me/967775181877"
                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            Text("مساعد أبوكنان AI: سيُضاف بعد ربط خدمة ذكاء اصطناعي بمفتاح آمن على خادم وسيط. لا نضع مفاتيح API داخل APK.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 12.dp))
        }
    }
}

@Composable
private fun UtilityButton(title: String, subtitle: String, action: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Card, RoundedCornerShape(13.dp)).clickable { try { action() } catch (_: Exception) {} }.padding(14.dp)) {
        Text(title, color = Beige, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}