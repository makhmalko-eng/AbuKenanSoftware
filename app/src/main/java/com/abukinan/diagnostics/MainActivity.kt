package com.abukinan.diagnostics

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.TelephonyManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

private val Brown = Color(0xFF302016)
private val Panel = Color(0xFF493323)
private val Beige = Color(0xFFF2E4D0)
private val Gold = Color(0xFFD0A36B)
private val Muted = Color(0xFFCBB99F)
private val Red = Color(0xFFE28B75)
private val Green = Color(0xFF9BC69B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(48,32,22)
        window.navigationBarColor = android.graphics.Color.rgb(48,32,22)
        setContent { NetworkLockApp() }
    }
}

private data class ScanResult(val title: String, val detail: String, val locked: Boolean? = null)

private fun scanNetworkLock(activity: ComponentActivity): ScanResult {
    if (ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_PHONE_STATE)
        != PackageManager.PERMISSION_GRANTED) {
        activity.requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), 410)
        return ScanResult("نحتاج إذن قراءة حالة الشريحة", "اسمح بالإذن ثم اضغط «ابدأ الفحص» مرة أخرى. لا يقرأ التطبيق رقم IMEI ولا رقم هاتفك.")
    }
    return try {
        val tm = activity.getSystemService(TelephonyManager::class.java)
        val slots = (0 until tm.phoneCount.coerceAtLeast(1)).map { slot ->
            try { tm.getSimState(slot) } catch (_: Exception) { TelephonyManager.SIM_STATE_UNKNOWN }
        }
        when {
            slots.any { it == TelephonyManager.SIM_STATE_NETWORK_LOCKED } ->
                ScanResult("تم اكتشاف مؤشر قفل شبكة", "أبلغ نظام الهاتف أن إحدى فتحات SIM في حالة NETWORK_LOCKED. هذه علامة مباشرة من النظام على وجود قفل شبكة.", true)
            slots.all { it == TelephonyManager.SIM_STATE_READY } ->
                ScanResult("لم يُكتشف قفل شبكة", "كل الشرائح المركبة جاهزة حالياً، لكن هذا لا يثبت أن الهاتف مفتوح لكل شركات الاتصالات. يلزم اختبار شريحة من مشغل آخر أو تأكيد المشغل الأصلي.", false)
            slots.all { it == TelephonyManager.SIM_STATE_ABSENT } ->
                ScanResult("لا توجد شريحة للفحص", "أدخل شريحة SIM فعّالة ثم أعد الفحص.")
            slots.any { it == TelephonyManager.SIM_STATE_PIN_REQUIRED || it == TelephonyManager.SIM_STATE_PUK_REQUIRED } ->
                ScanResult("الشريحة تطلب PIN أو PUK", "أكمل فتح الشريحة أولاً، ثم أعد فحص قفل الشبكة.")
            else ->
                ScanResult("تعذر تأكيد حالة القفل", "حالة الشريحة غير مكتملة أو أن الشركة المصنّعة لا تكشفها للتطبيق. لا يمكن إصدار حكم موثوق الآن.")
        }
    } catch (_: SecurityException) {
        ScanResult("تعذر الوصول إلى حالة الشريحة", "لم يسمح النظام بقراءة حالة SIM على هذا الجهاز.")
    } catch (_: Exception) {
        ScanResult("الفحص غير متاح على هذا الجهاز", "واجه النظام مشكلة أثناء قراءة حالة SIM. جرّب إعادة تشغيل الهاتف أو استخدم تأكيد شركة الاتصالات.")
    }
}

@Composable
private fun NetworkLockApp() {
    val activity = androidx.compose.ui.platform.LocalContext.current as ComponentActivity
    var result by remember { mutableStateOf(ScanResult("جاهز للفحص", "اضغط الزر لقراءة حالة قفل الشبكة التي يتيحها نظام الهاتف.")) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Brown, surface = Panel, onPrimary = Brown, onBackground = Beige, onSurface = Beige)) {
        Column(
            Modifier.fillMaxSize().background(Brown).padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))
            Text("أبو كنان", color = Beige, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("فاحص قفل شبكة الهاتف", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("SAMSUNG NETWORK LOCK CHECK", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(42.dp))
            Text("▣   🔒   🔓", color = Gold, fontSize = 43.sp)
            Spacer(Modifier.height(28.dp))
            Text("فحص قفل الشبكة", color = Beige, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("قراءة مباشرة لمؤشر قفل SIM من نظام Android", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(26.dp))
            Button(
                onClick = { result = scanNetworkLock(activity) },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Brown)
            ) { Text("ابدأ الفحص الآن", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(22.dp))
            Column(
                Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(18.dp)
            ) {
                val statusColor = when (result.locked) { true -> Red; false -> Green; null -> Gold }
                Text("نتيجة الفحص", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(9.dp))
                Text(result.title, color = statusColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(9.dp))
                Text(result.detail, color = Beige, fontSize = 14.sp, lineHeight = 22.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("يدعم واجهات Android من الإصدار 8 فما فوق", color = Muted, fontSize = 11.sp)
            Text("النتيجة تعتمد على ما يكشفه نظام الهاتف ومشغل الاتصالات", color = Muted, fontSize = 10.sp)
        }
    }
}
