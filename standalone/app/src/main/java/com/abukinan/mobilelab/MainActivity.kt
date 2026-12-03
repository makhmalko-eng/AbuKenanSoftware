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
import android.app.ActivityManager
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

private val Ink = Color(0xFF172033)
private val Panel = Color(0xFFFFFEFA)
private val Panel2 = Color(0xFFFFE9D6)
private val Cyan = Color(0xFFF07824)
private val White = Color(0xFF172033)
private val Muted = Color(0xFF687386)
private const val CONTACT = "+967775181877"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(255, 246, 236)
        window.navigationBarColor = android.graphics.Color.rgb(255, 250, 244)
        setContent { AbuKenanApp() }
    }
}

private data class Tool(val title: String, val subtitle: String, val symbol: String, val page: String)
private data class Info(val label: String, val value: String)

@Composable
private fun AbuKenanApp() {
    var page by remember { mutableStateOf("الرئيسية") }
    var showExit by remember { mutableStateOf(false) }
    val context = LocalContext.current
    BackHandler(enabled = true) {
        if (page != "الرئيسية") page = "الرئيسية" else showExit = true
    }
    if (showExit) {
        AlertDialog(
            onDismissRequest = { showExit = false },
            containerColor = Panel,
            title = { Text("الخروج من التطبيق", color = White, fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد إغلاق مختبر أبوكنان؟", color = Muted) },
            confirmButton = { TextButton(onClick = { (context as? ComponentActivity)?.finish() }) { Text("خروج", color = Cyan) } },
            dismissButton = { TextButton(onClick = { showExit = false }) { Text("إلغاء", color = White) } }
        )
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Cyan, background = Ink, surface = Panel, onPrimary = Ink, onBackground = White, onSurface = White)) {
        Scaffold(
            containerColor = Color(0xFFFFF8F0),
            bottomBar = {
                NavigationBar(containerColor = Color(0xFFFFFEFA), contentColor = Ink) {
                    NavigationBarItem(selected = page == "الرئيسية", onClick = { page = "الرئيسية" }, icon = { Text("⌂", fontSize = 22.sp) }, label = { Text("البداية") })
                    NavigationBarItem(selected = page == "معلومات الهاتف", onClick = { page = "معلومات الهاتف" }, icon = { Text("▣") }, label = { Text("الجهاز") })
                    NavigationBarItem(selected = page == "الشركات", onClick = { page = "الشركات" }, icon = { Text("◈") }, label = { Text("الشركات") })
                    NavigationBarItem(selected = page == "الأدوات", onClick = { page = "الأدوات" }, icon = { Text("⚙") }, label = { Text("الأدوات") })
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF8F0), Color(0xFFFFE9D6), Color(0xFFFFFDF9)))).padding(padding)) {
                if (page == "الرئيسية") HomeScreen(onOpen = { page = it })
                else if (page == "الشركات") BrandScreen(onOpen = { page = it })
                else if (page == "الأدوات") ToolsScreen(onOpen = { page = it })
                else ScreenRouter(page, onBack = { page = "الرئيسية" })
            }
        }
    }
}

@Composable
private fun AndroidMascot(modifier: Modifier = Modifier) {
    Canvas(modifier.size(82.dp)) {
        val green = Color(0xFF3DDC84)
        val cx = size.width / 2f
        drawLine(green, Offset(cx - 18f, 13f), Offset(cx - 26f, 2f), 4f)
        drawLine(green, Offset(cx + 18f, 13f), Offset(cx + 26f, 2f), 4f)
        drawRoundRect(green, Offset(cx - 29f, 17f), Size(58f, 39f), androidx.compose.ui.geometry.CornerRadius(20f,20f))
        drawRoundRect(green, Offset(cx - 37f, 24f), Size(7f, 28f), androidx.compose.ui.geometry.CornerRadius(5f,5f))
        drawRoundRect(green, Offset(cx + 30f, 24f), Size(7f, 28f), androidx.compose.ui.geometry.CornerRadius(5f,5f))
        drawRoundRect(green, Offset(cx - 23f, 55f), Size(10f, 21f), androidx.compose.ui.geometry.CornerRadius(5f,5f))
        drawRoundRect(green, Offset(cx + 13f, 55f), Size(10f, 21f), androidx.compose.ui.geometry.CornerRadius(5f,5f))
        drawCircle(Ink, 3f, Offset(cx - 12f, 32f))
        drawCircle(Ink, 3f, Offset(cx + 12f, 32f))
    }
}

@Composable
private fun HomeScreen(onOpen: (String) -> Unit) {
    val ctx = LocalContext.current
    val tools = listOf(
        Tool("المساعد الذكي", "إرشاد فني وتشخيص أولي بالعربية", "✦", "المساعد الذكي"),
        Tool("معلومات الهاتف", "هوية الجهاز ومواصفاته", "▣", "معلومات الهاتف"),
        Tool("فحص البطارية", "الشحن والحرارة والجهد", "▰", "البطارية"),
        Tool("المعالج والذاكرة", "SoC وRAM والأنوية", "◉", "المعالج"),
        Tool("التخزين", "المساحة المستخدمة والمتاحة", "▤", "التخزين"),
        Tool("فحص الشبكة", "نوع الاتصال وحالة الإنترنت", "⌁", "الشبكة"),
        Tool("الحساسات", "قائمة مستشعرات الجهاز", "⌖", "الحساسات"),
        Tool("مؤشرات الحماية", "معلومات النظام المتاحة", "⬡", "الحماية"),
        Tool("موسوعة الأكواد", "أكواد حسب الشركة", "⌘", "الأكواد"),
        Tool("أوامر ADB", "أوامر تشخيص وقراءة", ">_", "ADB"),
        Tool("التقارير والسجل", "مشاركة تقرير وملاحظات", "▧", "تقارير وسجل")
    )
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Panel).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("مرحباً بك في", color = Muted, fontSize = 12.sp)
                    Text("أبوكنان", color = White, fontSize = 29.sp, fontWeight = FontWeight.Black)
                    Text("للبرمجيات وخدمات الجوال", color = Cyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("ABU KENAN  •  MOBILE LAB", color = Muted, fontSize = 10.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("مختبرك المتكامل لفحص الهاتف وخدمات الصيانة", color = White, fontSize = 12.sp, lineHeight = 17.sp)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { onOpen("معلومات الهاتف") }, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink)) {
                        Text("ابدأ الآن  ←", fontWeight = FontWeight.Bold)
                    }
                }
                AndroidMascot()
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel2).padding(14.dp)) {
                Text("الدعم والتواصل", color = Cyan, fontWeight = FontWeight.Bold)
                Text(CONTACT, color = White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("اضغط للاتصال أو نسخ الرقم", color = Muted, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { openDial(ctx) }, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink)) { Text("اتصال") }
                    OutlinedButton(onClick = { copyText(ctx, CONTACT) }) { Text("نسخ الرقم", color = White) }
                }
            }
        }
        item { SectionTitle("الأدوات الرئيسية", "كل أداة تعمل في صفحة مستقلة") }
        items(tools.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { tool ->
                    ToolCard(tool, Modifier.weight(1f)) { onOpen(tool.page) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            SectionTitle("الشركات المصنّعة", "اختر الشركة لعرض الأدوات والاختصارات المتاحة")
            BrandStrip(onOpen)
        }
        item {
            Text("© أبوكنان للبرمجيات وخدمات الجوال", color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(12.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String, sub: String) {
    Column(Modifier.padding(top = 4.dp, bottom = 4.dp)) {
        Text(title, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(sub, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun ToolCard(tool: Tool, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Panel).clickable(onClick = onClick).padding(14.dp).heightIn(min = 104.dp)) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Cyan.copy(alpha = .16f)), contentAlignment = Alignment.Center) {
            Text(tool.symbol, color = Cyan, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(9.dp))
        Text(tool.title, color = White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(tool.subtitle, color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
    }
}

private data class Brand(val name: String, val mark: String, val color: Color)
private val brands = listOf(
    Brand("Samsung", "SAMSUNG", Color(0xFF1687D9)), Brand("Xiaomi", "mi", Color(0xFFFF6900)),
    Brand("Huawei", "HUAWEI", Color(0xFFE53935)), Brand("Motorola", "M", Color(0xFF1976D2)),
    Brand("Google Pixel", "G", Color(0xFF4285F4)), Brand("OnePlus", "1+", Color(0xFFEB0029)),
    Brand("OPPO", "OPPO", Color(0xFF1FAE65)), Brand("vivo", "vivo", Color(0xFF4169E1)),
    Brand("realme", "realme", Color(0xFFFFC400)), Brand("Sony", "SONY", Color(0xFF555B66)),
    Brand("TECNO", "TECNO", Color(0xFF00A7A7)), Brand("Infinix", "INFINIX", Color(0xFF1E8B78))
)

@Composable
private fun BrandLogo(brand: Brand, size: Int = 48) {
    Box(
        Modifier.size(size.dp).clip(RoundedCornerShape((size / 4).dp)).background(brand.color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            brand.mark,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = when {
                brand.mark.length >= 6 -> 7.sp
                brand.mark.length >= 4 -> 9.sp
                brand.mark.length > 1 -> 14.sp
                else -> 23.sp
            },
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BrandStrip(onOpen: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        brands.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { brand ->
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Panel).clickable { onOpen("شركة: ${brand.name}") }.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        BrandLogo(brand, 40)
                        Text(brand.name, color = White, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandScreen(onOpen: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("الشركات المصنّعة", "هوية بصرية مميزة لكل شركة • الأدوات تتغير حسب توافق الجهاز") }
        items(brands) { brand ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).clickable { onOpen("شركة: ${brand.name}") }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                BrandLogo(brand)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(brand.name, color = White, fontWeight = FontWeight.Bold)
                    Text("أدوات الشركة ومعلومات التوافق", color = Muted, fontSize = 11.sp)
                }
                Text("‹", color = Cyan, fontSize = 25.sp)
            }
        }
    }
}

@Composable
private fun ToolsScreen(onOpen: (String) -> Unit) {
    val list = listOf("الأكواد", "ADB", "الشبكة", "الحماية", "الحساسات", "تقارير وسجل")
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("مركز الأدوات", "كل وظيفة مستقلة ويمكن الرجوع منها إلى البداية") }
        items(list) { name ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).clickable { onOpen(name) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(name, color = White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("فتح  ›", color = Cyan)
            }
        }
    }
}

@Composable
private fun ScreenRouter(page: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹ البداية", color = Cyan, modifier = Modifier.clickable(onClick = onBack).padding(8.dp))
            Text(page, color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
        when {
            page == "المساعد الذكي" -> AssistantScreen()
            page == "معلومات الهاتف" -> DeviceScreen()
            page == "البطارية" -> BatteryScreen()
            page == "التخزين" -> StorageScreen()
            page == "المعالج" -> CpuScreen()
            page == "الشبكة" -> NetworkScreen()
            page == "الحساسات" -> SensorsScreen()
            page == "الحماية" -> SecurityScreen()
            page == "الأكواد" -> CodesScreen()
            page == "ADB" -> AdbScreen()
            page == "تقارير وسجل" -> RecordsScreen()
            page.startsWith("شركة:") -> BrandToolsScreen(page.removePrefix("شركة: ").trim())
            else -> InfoListScreen(listOf(Info("القسم", page), Info("الحالة", "سيتم إظهار الأدوات المتوافقة مع إمكانيات الجهاز")))
        }
    }
}

@Composable
private fun AssistantScreen() {
    data class ChatLine(val text: String, val fromUser: Boolean)
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(listOf(ChatLine("مرحباً بك في مساعد أبوكنان. أستطيع إرشادك إلى معلومات الهاتف، البطارية، الشبكة، إعدادات اللغة، وأدوات ADB. اكتب سؤالك باختصار.", false)))
    }
    fun answer(question: String): String {
        val q = question.lowercase()
        return when {
            listOf("معالج", "cpu", "soc", "رام", "ذاكرة").any { q.contains(it) } ->
                "افتح «معلومات الهاتف» ثم «المعالج والذاكرة». ستظهر بيانات SoC والأنوية وABI وRAM المتاحة. بعض تفاصيل GPU لا تكشفها واجهات Android العامة."
            listOf("بطارية", "شحن", "حرارة").any { q.contains(it) } ->
                "افتح «فحص البطارية» لقراءة نسبة الشحن والحرارة والجهد والتيار. القراءة لا تقيس صحة البطارية الفعلية أو سعتها المتبقية بدقة."
            listOf("شبكة", "تغطية", "انترنت", "إنترنت", "واي فاي", "wifi").any { q.contains(it) } ->
                "افتح «فحص الشبكة» لمعرفة نوع الاتصال وهل أعلن Android وجود إنترنت واتصال متحقق. هذا لا يثبت أن الهاتف مفتوح الشبكة أو أن التغطية ممتازة."
            listOf("عربي", "لغة", "تعريب").any { q.contains(it) } ->
                "يمكن فتح إعدادات اللغة الرسمية من صفحة الشركة أو إعدادات النظام. التطبيق العادي لا يستطيع فرض العربية على كل أجهزة Android دون دعم الشركة أو صلاحيات نظام خاصة."
            listOf("adb", "أوامر").any { q.contains(it) } ->
                "افتح «أوامر ADB» لنسخ أوامر قراءة وتشخيص آمنة. فعّل تصحيح USB فقط عندما تعرف الكمبيوتر الذي تثق به، ولا تشغّل أوامر مجهولة."
            listOf("knox", "frp", "mdm", "حماية", "قفل").any { q.contains(it) } ->
                "يمكن للتطبيق عرض مؤشرات محدودة فقط. لا يمكنه تأكيد حالة Knox أو FRP أو MDM أو قفل الشبكة من دون أدوات الشركة أو صلاحيات معتمدة، ولا يوفر تجاوزاً للحماية."
            else ->
                "أفهم سؤالك. جرّب كتابة اسم المشكلة أو القسم مثل: المعالج، البطارية، الشبكة، تعريب الهاتف، أو ADB. هذه نسخة إرشادية محلية؛ الإجابات السحابية المتقدمة تحتاج ربطاً آمناً بخدمة ذكاء اصطناعي."
        }
    }
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel2).padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("✦  ABU KENAN AI", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Black)
                    Text("المساعد الفني باللغة العربية", color = White, fontWeight = FontWeight.Bold)
                    Text("إرشاد محلي أولي • لا يحتاج اتصالاً بالإنترنت", color = Muted, fontSize = 11.sp)
                }
                TextButton(onClick = {
                    messages = listOf(ChatLine("بدأت محادثة جديدة. اكتب سؤالك أو اختر موضوعاً من الاقتراحات.", false))
                }) { Text("محادثة جديدة", color = Cyan, fontSize = 11.sp) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("فحص المعالج", "مشكلة الشبكة", "تعريب الهاتف").forEach { suggestion ->
                AssistChip(
                    onClick = {
                        messages = messages + ChatLine(suggestion, true) + ChatLine(answer(suggestion), false)
                    },
                    label = { Text(suggestion, fontSize = 10.sp) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = Panel, labelColor = White)
                )
            }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { line ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (line.fromUser) Arrangement.End else Arrangement.Start) {
                    Box(Modifier.fillMaxWidth(.88f).clip(RoundedCornerShape(16.dp)).background(if (line.fromUser) Cyan.copy(alpha = .18f) else Panel).padding(12.dp)) {
                        Text(line.text, color = White, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("اكتب سؤالك هنا") }, maxLines = 3)
            Button(onClick = {
                val q = input.trim()
                if (q.isNotEmpty()) {
                    messages = messages + ChatLine(q, true) + ChatLine(answer(q), false)
                    input = ""
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink)) { Text("إرسال", fontWeight = FontWeight.Bold) }
        }
        Text("تنبيه: هذا مساعد إرشادي محلي وليس نموذج ذكاء اصطناعي متصلاً.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun InfoListScreen(items: List<Info>) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items) { InfoCard(it.label, it.value) }
    }
}

@Composable
private fun InfoCard(title: String, value: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(14.dp)) {
        Text(title, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Text(value.ifBlank { "غير متاح" }, color = White, fontSize = 13.sp)
    }
}

private fun deviceInfo(context: Context): List<Info> {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mem = ActivityManager.MemoryInfo()
    am.getMemoryInfo(mem)
    val dm = context.resources.displayMetrics
    val density = dm.density
    val widthDp = (dm.widthPixels / density).toInt()
    val heightDp = (dm.heightPixels / density).toInt()
    return listOf(
        Info("الشركة", Build.MANUFACTURER), Info("العلامة", Build.BRAND), Info("الطراز", Build.MODEL),
        Info("اسم الجهاز", Build.DEVICE), Info("اللوحة", Build.BOARD), Info("المنتج", Build.PRODUCT),
        Info("المعالج SoC", if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL else Build.HARDWARE),
        Info("المنصة", Build.HARDWARE), Info("الأنوية المنطقية", Runtime.getRuntime().availableProcessors().toString()),
        Info("ABI", Build.SUPPORTED_ABIS.joinToString()), Info("RAM الإجمالي", "%.2f GB".format(Locale.US, mem.totalMem / 1073741824.0)),
        Info("RAM المتاح حالياً", "%.2f GB".format(Locale.US, mem.availMem / 1073741824.0)),
        Info("الشاشة", "${dm.widthPixels} × ${dm.heightPixels} px • ${widthDp} × ${heightDp} dp • كثافة ${dm.densityDpi} dpi"),
        Info("إصدار Android", Build.VERSION.RELEASE), Info("API", Build.VERSION.SDK_INT.toString()),
        Info("رقم البناء", Build.DISPLAY), Info("تصحيح الأمان", Build.VERSION.SECURITY_PATCH),
        Info("النواة", System.getProperty("os.version") ?: "غير متاح"), Info("Bootloader", Build.BOOTLOADER)
    )
}

@Composable
private fun DeviceScreen() {
    val ctx = LocalContext.current
    val values = remember { deviceInfo(ctx) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionTitle("معلومات الهاتف الكاملة", "المعلومات التي يسمح Android للتطبيق بقراءتها") }
        items(values) { InfoCard(it.label, it.value) }
    }
}

private fun batteryReport(context: Context): String {
    val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return "غير متاح"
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
    return "نسبة الشحن: ${if (level >= 0 && scale > 0) level * 100 / scale else "غير متاح"}%\nالحالة: $status\nالحرارة: ${if (temp >= 0) "${temp / 10.0} °C" else "غير متاح"}\nالجهد: ${if (voltage > 0) "$voltage mV" else "غير متاح"}\nالتيار: ${if (current != Int.MIN_VALUE) "$current µA" else "غير متاح"}"
}

@Composable
private fun BatteryScreen() {
    val ctx = LocalContext.current
    var report by remember { mutableStateOf(batteryReport(ctx)) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        InfoCard("قراءة البطارية", report)
        Spacer(Modifier.height(10.dp))
        ActionButton("تحديث القراءة") { report = batteryReport(ctx) }
    }
}

@Composable
private fun StorageScreen() {
    val s = remember { StatFs(Environment.getDataDirectory().path) }
    val total = s.totalBytes
    val free = s.availableBytes
    fun gb(v: Long) = String.format(Locale.US, "%.2f GB", v / 1073741824.0)
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoCard("التخزين الداخلي", "الإجمالي: ${gb(total)}\nالمستخدم: ${gb(total-free)}\nالمتاح: ${gb(free)}")
        LinearProgressIndicator(progress = { if (total > 0) (total-free).toFloat()/total else 0f }, color = Cyan, trackColor = Panel, modifier = Modifier.fillMaxWidth())
        InfoCard("ملاحظة", "المساحة تخص قسم بيانات المستخدم وقد تختلف عن السعة التسويقية.")
    }
}

@Composable
private fun CpuScreen() {
    val ctx = LocalContext.current
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    InfoListScreen(listOf(
        Info("اسم SoC", if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL else "غير مكشوف مباشرة في هذا الإصدار"),
        Info("المنصة", Build.HARDWARE), Info("عدد الأنوية المنطقية", Runtime.getRuntime().availableProcessors().toString()),
        Info("ABI", Build.SUPPORTED_ABIS.joinToString()),
        Info("RAM", "%.2f GB إجمالي".format(Locale.US, mem.totalMem / 1073741824.0)),
        Info("GPU", "غير متاح عبر واجهة Android عامة موحدة؛ لن يتم تخمينه.")
    ))
}

private fun networkReport(context: Context): String {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val n = cm.activeNetwork ?: return "لا يوجد اتصال نشط"
    val c = cm.getNetworkCapabilities(n) ?: return "تعذر قراءة خصائص الاتصال"
    val types = mutableListOf<String>()
    if (c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) types += "Wi-Fi"
    if (c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) types += "شبكة الهاتف"
    if (c.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) types += "Ethernet"
    if (c.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) types += "VPN"
    return "نوع الاتصال: ${types.joinToString().ifBlank { "غير محدد" }}\nإنترنت معلن: ${c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)}\nالاتصال متحقق: ${c.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)}\nاتصال محدود البيانات: ${cm.isActiveNetworkMetered}\nملاحظة: لا يمكن إثبات فتح قفل الشبكة من هذه القراءة."
}

@Composable
private fun NetworkScreen() {
    val ctx = LocalContext.current
    var value by remember { mutableStateOf(networkReport(ctx)) }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoCard("نتيجة فحص الشبكة", value)
        ActionButton("إعادة الفحص") { value = networkReport(ctx) }
        ActionButton("فتح إعدادات الشبكة") { ctx.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
    }
}

@Composable
private fun SensorsScreen() {
    val ctx = LocalContext.current
    val list = remember { ctx.getSystemService(SensorManager::class.java).getSensorList(Sensor.TYPE_ALL) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionTitle("الحساسات", "عدد المستشعرات: ${list.size}") }
        items(list) { InfoCard(it.name, "النوع: ${it.type}\nالشركة: ${it.vendor}\nالدقة: ${it.resolution}\nالطاقة: ${it.power} mA") }
    }
}

@Composable
private fun SecurityScreen() {
    val testKeys = Build.TAGS?.contains("test-keys", true) == true
    InfoListScreen(listOf(
        Info("إصدار النظام", Build.VERSION.RELEASE),
        Info("تصحيح الأمان", Build.VERSION.SECURITY_PATCH),
        Info("وسوم test-keys", testKeys.toString()),
        Info("حدود الفحص", "هذه مؤشرات أولية وليست فحص Knox أو FRP أو MDM أو Play Integrity أو قفل الشبكة. لا يمكن للتطبيق العادي إزالة أو تجاوز هذه الحمايات.")
    ))
}

private data class CodeEntry(val brand: String, val title: String, val code: String, val note: String)
private val codeEntries = listOf(
    CodeEntry("عام", "معرّف IMEI", "*#06#", "يعرض معرفات الجهاز؛ لا تشاركها علناً."),
    CodeEntry("Samsung", "قائمة اختبار العتاد", "*#0*#", "قد تعمل على بعض إصدارات البرامج الثابتة فقط."),
    CodeEntry("Xiaomi", "قائمة CIT", "*#*#6484#*#*", "قد لا تعمل على كل الطرازات والإصدارات.")
)

@Composable
private fun CodesScreen() {
    var query by remember { mutableStateOf("") }
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("ابحث باسم الشركة أو الوظيفة أو الكود") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
            items(codeEntries.filter { it.title.contains(query, true) || it.brand.contains(query, true) || it.code.contains(query) }) { c ->
                InfoCard("${c.brand} • ${c.title}", "${c.code}\n${c.note}")
                ActionButton("نسخ الكود") { copyText(ctx, c.code) }
            }
        }
    }
}

private val adbEntries = listOf(
    "adb devices" to "عرض الأجهزة المتصلة وحالة التصريح.",
    "adb shell getprop ro.product.model" to "قراءة طراز الهاتف.",
    "adb shell getprop ro.build.version.release" to "قراءة إصدار Android.",
    "adb shell dumpsys battery" to "قراءة معلومات البطارية.",
    "adb shell df -h" to "عرض المساحات وأنظمة الملفات."
)

@Composable
private fun AdbScreen() {
    val ctx = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionTitle("مرجع ADB", "أوامر قراءة وتشخيص؛ لا ينفذ التطبيق أوامر على الهاتف") }
        items(adbEntries) { (cmd, desc) ->
            InfoCard(cmd, desc)
            ActionButton("نسخ الأمر") { copyText(ctx, cmd) }
        }
    }
}

@Composable
private fun RecordsScreen() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("abukenan_notes", Context.MODE_PRIVATE) }
    var note by remember { mutableStateOf(prefs.getString("notes", "") ?: "") }
    val report = remember { deviceInfo(ctx).joinToString("\n") { "${it.label}: ${it.value}" } }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoCard("تقرير الجهاز", "مشاركة مواصفات الهاتف دون تضمين IMEI أو الرقم التسلسلي.")
        ActionButton("مشاركة التقرير") {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "تقرير مختبر أبوكنان\n$report")
            ctx.startActivity(Intent.createChooser(send, "مشاركة التقرير"))
        }
        Text("ملاحظات الفني", color = Cyan, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth().weight(1f, fill = false), minLines = 4, label = { Text("اكتب ملاحظاتك هنا") })
        ActionButton("حفظ الملاحظات") { prefs.edit().putString("notes", note).apply() }
    }
}

@Composable
private fun BrandToolsScreen(name: String) {
    val ctx = LocalContext.current
    val brand = brands.firstOrNull { it.name.equals(name, true) }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            brand?.let { BrandLogo(it, 58) }
            Text(name, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp))
        }
        InfoCard("أدوات الشركة", "تختلف القوائم التشخيصية حسب طراز الهاتف والمنطقة وإصدار البرنامج الثابت. سيتم عرض الاختصارات الرسمية المتاحة فقط.")
        ActionButton("معلومات الجهاز") { ctx.startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)) }
        ActionButton("إعدادات التطبيقات") { ctx.startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS)) }
        ActionButton("إعدادات اللغة") { ctx.startActivity(Intent(Settings.ACTION_LOCALE_SETTINGS)) }
        ActionButton("إعدادات الشبكة") { ctx.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
    }
}

@Composable
private fun ActionButton(label: String, action: () -> Unit) {
    Button(onClick = { try { action() } catch (_: Exception) { } }, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink), modifier = Modifier.fillMaxWidth()) {
        Text(label, fontWeight = FontWeight.Bold)
    }
}

private fun copyText(context: Context, value: String) {
    (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("Abu Kenan", value))
}

private fun openDial(context: Context) {
    context.startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:$CONTACT")))
}
