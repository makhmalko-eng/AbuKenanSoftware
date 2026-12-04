package com.abukenan.android17theme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val bg = Color(0xFF0F172A)
private val surface = Color(0xFF1E293B)
private val cyan = Color(0xFF06B6D4)
private val violet = Color(0xFF8B5CF6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ThemeHome() }
    }
}

@Composable
fun ThemeHome() {
    MaterialTheme(colorScheme = darkColorScheme(primary = cyan, secondary = violet, background = bg, surface = surface)) {
        Column(
            Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("أبو كنان", color = cyan, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("Android 17 Inspired", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Text("حزمة مظهر مستوحاة من تصميم أندرويد الحديث لهواتف Samsung Galaxy", color = Color.LightGray, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Swatch("Midnight", bg)
                Swatch("Surface", surface)
                Swatch("Cyan", cyan)
                Swatch("Violet", violet)
            }
            InfoCard("لوحة الألوان", "خلفيات كحلية داكنة مع لمسات سماوية وبنفسجية ونصوص عالية الوضوح.")
            InfoCard("طريقة التطبيق", "1. افتح Theme Park من Good Lock.\n2. اختر إنشاء Theme جديد.\n3. اختر خلفية الحزمة واضبط الألوان حسب المعاينة.\n4. خصّص الأيقونات ولوحة المفاتيح إذا كانت الخيارات متاحة، ثم احفظ وطبّق.")
            InfoCard("مهم", "هذا تطبيق مرافق للمعاينة والإرشادات، وليس ملف SMT أو تحديثاً لنظام Android. تطبيق Theme Park هو الذي ينشئ حزمة الثيم الفعلية على الهاتف.")
            Text("ABU KENAN SOFTWARE", color = cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun Swatch(name: String, color: Color) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(48.dp).background(color, RoundedCornerShape(12.dp)))
        Text(name, color = Color.LightGray, fontSize = 10.sp)
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = cyan, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(body, color = Color.White, fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}
