package com.abukinan.chargertest

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sqrt
import java.util.Locale

private val Brown = Color(0xFF56351F)
private val Brown2 = Color(0xFF795438)
private val Beige = Color(0xFFF3E7D4)
private val Cream = Color(0xFFFFFAF2)
private val Gold = Color(0xFFC69A62)
private val Ink = Color(0xFF33261D)
private val Muted = Color(0xFF806F5E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Brown, background = Beige, surface = Cream)) { ChargerHome(this) } }
    }
}

private data class Reading(val percent:Int, val voltage:Double, val temp:Double, val currentMa:Int?, val charging:Boolean, val plugged:Int, val health:Int, val technology:String, val chargeCounterMah:Int?, val capacity:Int?)

@Suppress("DEPRECATION")
private fun readNow(context: Context): Reading {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val voltage = (intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0) / 1000.0
    val temp = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
    val health = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, 0) ?: 0
    val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "غير متاح"
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val rawCurrent = if (Build.VERSION.SDK_INT >= 21) bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) else Int.MIN_VALUE
    val rawCharge = if (Build.VERSION.SDK_INT >= 21) bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) else Int.MIN_VALUE
    val rawCapacity = if (Build.VERSION.SDK_INT >= 21) bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) else Int.MIN_VALUE
    return Reading(
        if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0,100) else 0,
        voltage, temp, if (rawCurrent != Int.MIN_VALUE && rawCurrent != 0) rawCurrent / 1000 else null,
        status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL,
        plugged, health, tech, if (rawCharge > 0) rawCharge / 1000 else null,
        if (rawCapacity > 0) rawCapacity else null
    )
}

private data class Sample(val current:Double, val voltage:Double, val temp:Double, val percent:Int)

@Composable
private fun ChargerHome(context: Context) {
    var reading by remember { mutableStateOf(readNow(context)) }
    var samples by remember { mutableStateOf(listOf<Sample>()) }
    var testing by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    var report by remember { mutableStateOf("لم يبدأ الفحص بعد") }
    var showLimits by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { while (true) { reading = readNow(context); delay(1500) } }
    LaunchedEffect(testing) {
        if (testing) {
            samples = emptyList(); seconds = 0
            repeat(30) {
                val r = readNow(context)
                samples = samples + Sample(abs((r.currentMa ?: 0).toDouble()), r.voltage, r.temp, r.percent)
                seconds = (it + 1) * 2
                delay(2000)
            }
            val valid = samples.filter { it.current > 0 }
            val avg = if (valid.isNotEmpty()) valid.map { it.current }.average() else 0.0
            val sd = if (valid.size > 1) sqrt(valid.map { (it.current - avg) * (it.current - avg) }.average()) else 0.0
            val variation = if (avg > 0) sd / avg * 100 else -1.0
            val delta = (samples.lastOrNull()?.percent ?: reading.percent) - (samples.firstOrNull()?.percent ?: reading.percent)
            report = when {
                !reading.charging -> "لم يُكتشف شحن مستمر أثناء الاختبار. أعد توصيل الشاحن بإحكام."
                valid.size < 5 -> "تم رصد الشحن، لكن الهاتف لا يتيح بيانات تيار كافية لتحليل الاستقرار."
                variation >= 0 && variation <= 18 -> "القراءات مستقرة نسبياً خلال الاختبار. هذا مؤشر لسلوك الشحن وليس إثباتاً لأصالة الشاحن."
                variation > 18 -> "لوحظ تذبذب في تيار البطارية. قد ينتج عن الهاتف أو الحرارة أو تفاوض الشحن أو الشاحن؛ يلزم قياس USB خارجي للتأكد."
                else -> "اكتمل الرصد، لكن لا تتوفر قراءات كافية للحكم على الاستقرار."
            }
            report += if (delta > 0) " ارتفعت نسبة البطارية $delta% خلال دقيقة." else " لم تتغير نسبة البطارية خلال دقيقة."
            testing = false
        }
    }
    val current = reading.currentMa?.let { abs(it) }
    val watts = if (current != null && reading.voltage > 0) current * reading.voltage / 1000.0 else null
    val plug = when (reading.plugged) { 1 -> "شاحن كهربائي"; 2 -> "USB"; 4 -> "لاسلكي"; else -> if (reading.charging) "مصدر غير محدد" else "غير متصل" }
    val health = when (reading.health) { 2 -> "جيدة"; 3 -> "مرتفعة الحرارة"; 4 -> "تالفة أو منخفضة جداً"; 5 -> "جهد مرتفع"; 6 -> "خلل غير محدد"; 7 -> "باردة"; else -> "غير محددة" }

    Surface(Modifier.fillMaxSize(), color = Beige) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(58.dp).background(Brown, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Search, null, tint = Beige, modifier = Modifier.size(35.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("أبو كنان", color = Brown, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    Text("فحص الشاحن", color = Brown2, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("1.0", color = Muted, fontSize = 12.sp)
            }
            Card(colors = CardDefaults.cardColors(containerColor = Brown), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.BatteryChargingFull, null, tint = Beige, modifier = Modifier.size(36.dp))
                    Text(if (reading.charging) "الشحن متصل" else "الشاحن غير متصل", color = Beige, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(reading.percent.toString() + "%", color = Color.White, fontSize = 46.sp, fontWeight = FontWeight.ExtraBold)
                    Text(plug, color = Color(0xFFE6CDAA))
                }
            }
            Text("القياسات الحية", color = Brown, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("جهد البطارية", if (reading.voltage > 0) fmt(reading.voltage,2) + " V" else "غير متاح", Modifier.weight(1f))
                MetricCard("تيار البطارية", current?.let { it.toString() + " mA" } ?: "غير متاح", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("حرارة البطارية", fmt(reading.temp,1) + " °C", Modifier.weight(1f))
                MetricCard("قدرة تقديرية", watts?.let { fmt(it,2) + " W" } ?: "غير متاح", Modifier.weight(1f))
            }
            Card(colors = CardDefaults.cardColors(containerColor = Cream), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("الفحص العميق", color = Brown, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("يراقب التطبيق بيانات البطارية كل ثانيتين لمدة دقيقة، ثم يحلل تغير التيار والحرارة والجهد ونسبة الشحن التي يتيحها النظام.", color = Ink, lineHeight = 22.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { if (!testing) testing = true }, enabled = !testing, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Brown), shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Default.Search, null); Spacer(Modifier.width(8.dp)); Text(if (testing) "جارٍ الفحص..." else "ابدأ فحصاً لمدة دقيقة")
                    }
                    if (testing) {
                        LinearProgressIndicator(progress = { seconds / 60f }, modifier = Modifier.fillMaxWidth(), color = Gold)
                        Text("تم الفحص: $seconds من 60 ثانية", color = Brown2)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(report, color = Brown2, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Cream), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timeline, null, tint = Brown)
                        Spacer(Modifier.width(8.dp))
                        Text("معلومات إضافية", color = Brown, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    InfoLine("نوع البطارية", reading.technology)
                    InfoLine("حالة البطارية", health)
                    InfoLine("مصدر الطاقة", plug)
                    InfoLine("عداد الشحنة", reading.chargeCounterMah?.let { it.toString() + " mAh حسب النظام" } ?: "غير متاح")
                    InfoLine("مؤشر السعة", reading.capacity?.let { it.toString() + "%" } ?: "غير متاح")
                    TextButton(onClick = { showLimits = !showLimits }) { Text(if (showLimits) "إخفاء حدود الفحص" else "عرض حدود الفحص") }
                    if (showLimits) Text("الجهد والتيار هنا خاصان بالبطارية كما يبلّغ عنهما نظام الهاتف، وليسا قياساً مباشراً لخرج USB. القدرة تقديرية على جهة البطارية. تختلف دقة التيار وتوفره بين الهواتف. لا يستطيع التطبيق وحده إثبات أن الشاحن أصلي أو تقليد أو قياس تموجات الكهرباء أو بروتوكولات PD/QC. يلزم مقياس USB خارجي موثوق لفحص خرج الشاحن.", color = Muted, lineHeight = 21.sp)
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE9D9C2)), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp)) {
                    Text("لنتيجة أدق", color = Brown, fontWeight = FontWeight.Bold)
                    Text("استخدم كابلاً سليماً، وأوقف الألعاب أثناء الاختبار، واترك الهاتف في حرارة معتدلة. لقياس خرج الشاحن نفسه استخدم مقياس USB مناسباً بين الشاحن والكابل.", color = Ink, lineHeight = 21.sp)
                }
            }
            Text("أبو كنان للبرمجيات وخدمات الجوال", color = Muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 12.sp)
        }
    }
}

private fun fmt(v: Double, digits: Int) = String.format(Locale.US, "%." + digits + "f", v)

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Cream), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(label, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(7.dp))
            Text(value, color = Brown, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 13.sp)
        Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
