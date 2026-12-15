package com.abukinan.chargerchecker

import android.content.*
import android.os.*
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlin.math.abs

private val Navy = Color(0xFF101B32)
private val Panel = Color(0xFF1A2A48)
private val Gold = Color(0xFFFFC857)
private val Cyan = Color(0xFF49C6D8)
private val Muted = Color(0xFFB8C5D9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Navy, surface = Panel)) { ChargerApp(this) } }
    }
}

data class BatteryReading(val percent:Int, val voltage:Double, val temp:Double, val currentMa:Int?, val charging:Boolean, val technology:String)

@Suppress("DEPRECATION")
private fun readBattery(context: Context): BatteryReading {
    val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val voltage = (i?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0) / 1000.0
    val temp = (i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0
    val status = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val cur = if (Build.VERSION.SDK_INT >= 21) bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) else 0
    val tech = i?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "غير معروف"
    return BatteryReading(if (level >= 0 && scale > 0) level * 100 / scale else 0, voltage, temp, if (cur != Int.MIN_VALUE && cur != 0) cur / 1000 else null, status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL, tech)
}

@Composable
private fun ChargerApp(context: Context) {
    var reading by remember { mutableStateOf(readBattery(context)) }
    var meterMode by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { while (true) { reading = readBattery(context); delay(1500) } }
    val current = reading.currentMa?.let { abs(it) }
    val estimatedW = if (current != null && reading.voltage > 0) current * reading.voltage / 1000.0 else null
    Surface(Modifier.fillMaxSize(), color = Navy) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bolt, null, tint = Gold, modifier = Modifier.size(38.dp))
                Column(Modifier.weight(1f)) {
                    Text("أبو كنان", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("فحص الشواحن وجودة الشحن", color = Muted, fontSize = 14.sp)
                }
                Text("1.0", color = Gold)
            }
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (reading.charging) "الهاتف يستقبل الشحن" else "الهاتف لا يشحن حالياً", color = if (reading.charging) Cyan else Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("${reading.percent}%", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                    Text("مستوى البطارية", color = Muted)
                }
            }
            Text("القراءات المباشرة من الهاتف", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metric("جهد البطارية", if (reading.voltage > 0) "${"%.2f".format(reading.voltage)} V" else "غير متاح", Modifier.weight(1f))
                Metric("حرارة البطارية", "${"%.1f".format(reading.temp)} °C", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metric("تيار البطارية", current?.let { "$it mA" } ?: "غير متاح", Modifier.weight(1f))
                Metric("قدرة تقديرية", estimatedW?.let { "${"%.2f".format(it)} W" } ?: "غير متاح", Modifier.weight(1f))
            }
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(16.dp)) {
                    Text("تقييم الشاحن", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("هذه القراءات تصف جهة البطارية، وليست قياساً مباشراً لخرج الشاحن. لا يمكن للهاتف وحده قياس فولت وأمبير منفذ USB بدقة أو إثبات أصالة الشاحن.", color = Color.White, lineHeight = 22.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(if (reading.charging) "الحالة: توجد عملية شحن. راقب ثبات القراءات والحرارة." else "الحالة: ابدأ توصيل الشاحن لمراقبة تغير القراءات.", color = Cyan)
                }
            }
            OutlinedButton(onClick = { meterMode = !meterMode }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Cable, null); Spacer(Modifier.width(8.dp)); Text(if (meterMode) "إخفاء فحص جهاز USB الخارجي" else "لدي جهاز قياس USB خارجي")
            }
            if (meterMode) Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(16.dp)) {
                    Text("إدخال قراءات جهاز القياس", color = Gold, fontWeight = FontWeight.Bold)
                    Text("استخدم جهاز USB-C/USB-A Power Meter مناسباً، ثم أدخل القيم التي تظهر عليه. لا توصل أجهزة القياس أو الكابلات التالفة.", color = Color.White)
                    Text("القياس الخارجي هو المرجع الأفضل لخرج الشاحن: V × A = W.", color = Cyan)
                }
            }
            TextButton(onClick = { showGuide = !showGuide }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Info, null); Spacer(Modifier.width(6.dp)); Text("ما الذي يستطيع التطبيق إثباته؟") }
            if (showGuide) Text("يمكن رصد حالة الشحن وبعض خصائص البطارية، وقد تختلف دقة التيار وتوفره حسب الهاتف. لا تكفي هذه البيانات لتصنيف الشاحن أصلياً أو مقلداً. يلزم فحص خرج USB ومقارنته بمواصفات الشاحن الرسمية، كما أن الشكل والكتابة وحدهما لا يثبتان الأصالة.", color = Muted, lineHeight = 22.sp)
            Text("أبو كنان للبرمجيات وخدمات الجوال", color = Muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 12.sp)
        }
    }
}

@Composable
private fun Metric(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(7.dp))
            Text(value, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
    }
}
