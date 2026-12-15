package com.abukinan.screenchecker

import android.os.Bundle
import android.os.Build
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF07152D)
private val Panel = Color(0xFF102544)
private val Blue = Color(0xFF168BFA)
private val Gold = Color(0xFFF2C76A)
private val Green = Color(0xFF35D887)
private val Muted = Color(0xFFB8C8DD)

class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val display = windowManager.defaultDisplay
        val mode = display.mode
        val info = DeviceInfo(
            model = Build.MODEL ?: "غير معروف",
            manufacturer = Build.MANUFACTURER ?: "Samsung",
            android = Build.VERSION.RELEASE ?: "غير معروف",
            width = mode.physicalWidth,
            height = mode.physicalHeight,
            refresh = mode.refreshRate
        )
        setContent { ScreenCheckerApp(info) }
    }
}

private data class DeviceInfo(
    val model: String,
    val manufacturer: String,
    val android: String,
    val width: Int,
    val height: Int,
    val refresh: Float
)

private data class DisplayReference(val label: String, val width: Int, val height: Int, val hz: Int)
private fun referenceFor(model: String): DisplayReference? {
    val m = model.uppercase()
    return when {
        m.contains("G998") || m.contains("S21 ULTRA") -> DisplayReference("Galaxy S21 Ultra", 1440, 3200, 120)
        m.contains("S908") || m.contains("S22 ULTRA") -> DisplayReference("Galaxy S22 Ultra", 1440, 3088, 120)
        m.contains("S918") || m.contains("S23 ULTRA") -> DisplayReference("Galaxy S23 Ultra", 1440, 3088, 120)
        m.contains("S928") || m.contains("S24 ULTRA") -> DisplayReference("Galaxy S24 Ultra", 1440, 3120, 120)
        m.contains("S938") || m.contains("S25 ULTRA") -> DisplayReference("Galaxy S25 Ultra", 1440, 3120, 120)
        else -> null
    }
}

private enum class Page { HOME, RESULTS, COLORS, TOUCH, UNIFORMITY }

@Composable
private fun ScreenCheckerApp(info: DeviceInfo) {
    var page by remember { mutableStateOf(Page.HOME) }
    var colorStep by remember { mutableIntStateOf(0) }
    var touchDone by remember { mutableStateOf(false) }
    var uniformDone by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Blue, secondary = Gold, background = Navy, surface = Panel
    )) {
        when (page) {
            Page.COLORS -> ColorTestScreen(colorStep, onNext = { if (colorStep < 5) colorStep++ else { colorStep = 0; page = Page.HOME } }, onBack = { page = Page.HOME })
            Page.TOUCH -> TouchTestScreen(onBack = { page = Page.HOME }, onDone = { touchDone = true; page = Page.HOME })
            Page.UNIFORMITY -> UniformityScreen(onBack = { page = Page.HOME }, onDone = { uniformDone = true; page = Page.HOME })
            Page.RESULTS -> ResultsScreen(info, touchDone, uniformDone, onBack = { page = Page.HOME })
            Page.HOME -> HomeScreen(
                info = info,
                checked = checked,
                onStart = { checked = true; page = Page.RESULTS },
                onColors = { colorStep = 0; page = Page.COLORS },
                onTouch = { page = Page.TOUCH },
                onUniformity = { page = Page.UNIFORMITY },
                onResults = { page = Page.RESULTS }
            )
        }
    }
}

@Composable
private fun ScreenBackground(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF061126), Navy, Color(0xFF102A50)))).padding(18.dp),
        content = content
    )
}

@Composable
private fun HomeScreen(
    info: DeviceInfo, checked: Boolean, onStart: () -> Unit, onColors: () -> Unit,
    onTouch: () -> Unit, onUniformity: () -> Unit, onResults: () -> Unit
) {
    ScreenBackground {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("أبو كنان", color = Gold, fontSize = 29.sp, fontWeight = FontWeight.Black)
            Text("فحص شاشات سامسونج", color = Muted, fontSize = 13.sp)
        }
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF102F5C)), shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⌕", color = Blue, fontSize = 76.sp, fontWeight = FontWeight.Bold)
                Text("مختبر الشاشة الذكي", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("اختبارات عملية ومقارنة مواصفات الجهاز", color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))
                Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp)) {
                    Text("بدء الفحص والتحليل", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("اختبارات الشاشة", color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TestTile("الألوان والبكسلات", "RGB • تدرجات", Modifier.weight(1f), onColors)
            TestTile("استجابة اللمس", "رسم وتتبع", Modifier.weight(1f), onTouch)
        }
        Spacer(Modifier.height(10.dp))
        TestTile("تجانس الشاشة والاحتراق", "أسود • أبيض • رمادي", Modifier.fillMaxWidth(), onUniformity)
        Spacer(Modifier.height(14.dp))
        Text("معلومات الجهاز", color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        InfoCard(info)
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onResults, modifier = Modifier.fillMaxWidth()) { Text(if (checked) "عرض آخر تقرير" else "عرض معلومات التحليل") }
        Text("أداة فحص مساعدة — لا تمثل شهادة أصالة رسمية", color = Muted, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun TestTile(title: String, detail: String, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.heightIn(min = 82.dp), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.Center) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(detail, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun InfoCard(info: DeviceInfo) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            InfoLine("الموديل", info.model)
            InfoLine("الشركة", info.manufacturer)
            InfoLine("إصدار أندرويد", info.android)
            InfoLine("دقة وضع العرض", "${info.width} × ${info.height}")
            InfoLine("معدل التحديث المعلن", "${info.refresh.toInt()} Hz")
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted, fontSize = 13.sp)
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ResultsScreen(info: DeviceInfo, touchDone: Boolean, uniformDone: Boolean, onBack: () -> Unit) {
    val reference = referenceFor(info.model)
    val isSamsung = info.manufacturer.equals("samsung", ignoreCase = true)
    val resolutionMatches = reference != null && info.width == reference.width && info.height == reference.height
    val refreshMatches = reference != null && info.refresh >= reference.hz - 1f
    ScreenBackground {
        Text("نتيجة الفحص والتحليل", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("بيانات قرأها التطبيق من نظام الهاتف", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("معلومات العرض", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                InfoLine("الموديل", info.model)
                InfoLine("الدقة الحالية", "${info.width} × ${info.height}")
                InfoLine("معدل التحديث", "${info.refresh.toInt()} Hz")
                Divider(color = Color(0xFF355174))
                Text("مطابقة المواصفات المرجعية", color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                    when {
                        !isSamsung -> "هذا التطبيق مخصص لهواتف Samsung Galaxy. الجهاز الحالي لا يعرّف نفسه على أنه Samsung."
                        reference == null -> "لم تتوفر بعد مواصفات مرجعية محلية لهذا الطراز. أُدرجت بيانات الجهاز الفعلية أعلاه فقط."
                        else -> "الموديل المرجعي: ${reference.label} — الدقة القصوى المرجعية ${reference.width} × ${reference.height} ومعدل تحديث يصل إلى ${reference.hz} Hz."
                    },
                    color = Muted, fontSize = 13.sp
                )
                if (reference != null && isSamsung) {
                    ResultLine("مطابقة الدقة القصوى", if (resolutionMatches) "مطابقة" else "غير مطابقة حالياً", resolutionMatches)
                    ResultLine("معدل التحديث المرجعي", if (refreshMatches) "يصل إلى المرجع" else "أقل من المرجع", refreshMatches)
                    Text("قد يخفض إعداد دقة الشاشة الدقة الحالية؛ عدم التطابق لا يعني أن الشاشة مقلدة.", color = Gold, fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("الاختبارات اليدوية", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                ResultLine("اختبار اللمس", if (touchDone) "أُكمل بواسطة المستخدم" else "لم يُجرَ بعد", touchDone)
                ResultLine("اختبار تجانس الشاشة", if (uniformDone) "أُكمل بواسطة المستخدم" else "لم يُجرَ بعد", uniformDone)
                ResultLine("اختبار الألوان", "يعتمد على ملاحظة المستخدم", false)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF3B2D16)), shape = RoundedCornerShape(18.dp)) {
            Text(
                "تنبيه: لا يستطيع تطبيق عادي قراءة الرقم التسلسلي الداخلي للوحة أو إثبات أنها قطعة سامسونج أصلية بشكل قاطع. الشاشة التجارية قد تطابق الدقة والتحديث وتقنية AMOLED. لذلك لا نعرض نسبة أصالة وهمية.",
                color = Color(0xFFFFE5AE), fontSize = 13.sp, modifier = Modifier.padding(15.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("العودة للرئيسية") }
    }
}

@Composable
private fun ResultLine(title: String, value: String, done: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, color = Color.White, fontSize = 13.sp)
        Text(value, color = if (done) Green else Gold, fontSize = 12.sp, textAlign = TextAlign.End)
    }
}

@Composable
private fun ColorTestScreen(step: Int, onNext: () -> Unit, onBack: () -> Unit) {
    val colors = listOf(Color.Black, Color.White, Color.Red, Color.Green, Color.Blue, Color(0xFF808080))
    val names = listOf("الأسود", "الأبيض", "الأحمر", "الأخضر", "الأزرق", "الرمادي")
    Column(Modifier.fillMaxSize().background(colors[step]).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
        Text("اختبار الألوان والبكسلات", color = if (step == 1 || step == 5) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(names[step], color = if (step == 1 || step == 5) Color.Black else Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("ابحث عن نقاط مختلفة اللون أو مناطق غير متجانسة.", color = if (step == 1 || step == 5) Color.Black else Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onNext) { Text(if (step == 5) "إنهاء الاختبار" else "اللون التالي") }
            TextButton(onClick = onBack) { Text("رجوع", color = if (step == 1 || step == 5) Color.Black else Color.White) }
        }
    }
}

@Composable
private fun TouchTestScreen(onBack: () -> Unit, onDone: () -> Unit) {
    var paths by remember { mutableStateOf(listOf<List<Offset>>()) }
    var current by remember { mutableStateOf(listOf<Offset>()) }
    Column(Modifier.fillMaxSize().background(Navy).padding(16.dp)) {
        Text("اختبار استجابة اللمس", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("مرّر إصبعك على كامل المساحة وارسم خطوطاً متصلة حتى تصل إلى الحواف.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Canvas(
            Modifier.weight(1f).fillMaxWidth().border(1.dp, Blue, RoundedCornerShape(16.dp))
                .background(Color(0xFF0B1D35), RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { current = listOf(it) },
                        onDrag = { change, _ -> current = current + change.position },
                        onDragEnd = { if (current.isNotEmpty()) paths = paths + listOf(current); current = emptyList() }
                    )
                }
        ) {
            val stepX = size.width / 4
            val stepY = size.height / 6
            for (i in 1..3) drawLine(Color(0xFF315477), Offset(stepX * i, 0f), Offset(stepX * i, size.height), 1f)
            for (i in 1..5) drawLine(Color(0xFF315477), Offset(0f, stepY * i), Offset(size.width, stepY * i), 1f)
            (paths + listOf(current)).forEach { points ->
                if (points.size > 1) {
                    val path = Path().apply { moveTo(points.first().x, points.first().y); points.drop(1).forEach { lineTo(it.x, it.y) } }
                    drawPath(path, Green, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 7f))
                }
            }
        }
        Text("عدد المسارات المسجلة: ${paths.size}", color = Muted, modifier = Modifier.padding(vertical = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { paths = emptyList(); current = emptyList() }, modifier = Modifier.weight(1f)) { Text("مسح") }
            Button(onClick = onDone, modifier = Modifier.weight(1f)) { Text("إنهاء الاختبار") }
        }
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("رجوع") }
    }
}

@Composable
private fun UniformityScreen(onBack: () -> Unit, onDone: () -> Unit) {
    val shades = listOf(Color.Black, Color.White, Color(0xFF777777), Color(0xFF202020))
    val labels = listOf("افحص الأسود في غرفة مظلمة", "افحص الأبيض بحثاً عن بقع", "افحص الرمادي بحثاً عن تفاوت", "افحص الرمادي الداكن بحثاً عن آثار الصور")
    var index by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().background(shades[index]).padding(20.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("اختبار التجانس والاحتراق", color = if (index == 1 || index == 2) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(labels[index], color = if (index == 1 || index == 2) Color.Black else Color.White, textAlign = TextAlign.Center, fontSize = 18.sp)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = { if (index < 3) index++ else onDone() }) { Text(if (index == 3) "إنهاء الاختبار" else "المرحلة التالية") }
            TextButton(onClick = onBack) { Text("رجوع", color = if (index == 1 || index == 2) Color.Black else Color.White) }
        }
    }
}
