package com.abukinan.networkchecker

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.telephony.TelephonyManager
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var result: TextView
    private lateinit var details: LinearLayout
    private val permissionRequest = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(75, 52, 39)
        window.navigationBarColor = Color.rgb(75, 52, 39)
        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(24, 30, 24, 28)
            setBackgroundColor(Color.rgb(247, 241, 232))
        }
        scroll.addView(page)
        setContentView(scroll)

        page.addView(text("أبو كنان", 30, Color.rgb(75,52,39), true))
        page.addView(text("فاحص حالة قفل شبكة الهاتف", 17, Color.rgb(110,84,65), false))
        page.addView(space(18))
        page.addView(text("نتيجة الفحص", 20, Color.rgb(75,52,39), true))
        result = text("اضغط «ابدأ الفحص» لقراءة معلومات الشبكة.", 17, Color.DKGRAY, true)
        page.addView(result)
        val scan = Button(this).apply {
            text = "ابدأ الفحص"
            textSize = 17f
            setOnClickListener { checkPermissionAndScan() }
        }
        page.addView(scan)
        page.addView(space(16))
        page.addView(text("معلومات الجهاز والشريحة", 20, Color.rgb(75,52,39), true))
        details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(details)
        page.addView(space(14))
        page.addView(text("مهم: هذا الفحص يعرض المعلومات التي يسمح بها أندرويد، لكنه لا يستطيع تأكيد الفتح الرسمي لقفل الشبكة على كل الأجهزة. التأكيد النهائي يكون من الشركة المصنّعة أو شركة الاتصالات عبر قنواتها الرسمية. لا تعتبر النتيجة غير المعروفة دليلاً على أن الهاتف مفتوح.", 15, Color.rgb(90,65,48), false))
        page.addView(space(16))
        page.addView(text("أبو كنان للبرمجيات وخدمات الجوال", 14, Color.rgb(110,84,65), true))
        checkPermissionAndScan()
    }

    private fun checkPermissionAndScan() {
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), permissionRequest)
        } else scan()
    }

    private fun scan() {
        details.removeAllViews()
        val tm = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val simState = try { tm.simState } catch (_: Exception) { TelephonyManager.SIM_STATE_UNKNOWN }
        val sim = when (simState) {
            TelephonyManager.SIM_STATE_READY -> "الشريحة جاهزة"
            TelephonyManager.SIM_STATE_ABSENT -> "لا توجد شريحة"
            TelephonyManager.SIM_STATE_PIN_REQUIRED -> "تطلب رمز PIN"
            TelephonyManager.SIM_STATE_PUK_REQUIRED -> "تطلب رمز PUK"
            TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "النظام أبلغ عن حالة قفل شبكة"
            TelephonyManager.SIM_STATE_NOT_READY -> "الشريحة غير جاهزة"
            else -> "غير معروف"
        }
        result.text = "حالة الفتح الرسمي: غير مؤكدة من هذا الفحص"
        addRow("حالة الشريحة", sim)
        addRow("مشغل الشبكة الحالي", safe { tm.networkOperatorName }.ifBlank { "غير متاح" })
        addRow("مشغل الشريحة", safe { tm.simOperatorName }.ifBlank { "غير متاح" })
        addRow("نوع الشبكة", try { networkType(tm.dataNetworkType) } catch (_: Exception) { "غير متاح" })
        addRow("الشركة المصنّعة", android.os.Build.MANUFACTURER)
        addRow("طراز الجهاز", android.os.Build.MODEL)
        addRow("إصدار أندرويد", android.os.Build.VERSION.RELEASE)
    }

    private fun safe(block: () -> String?): String = try { block() ?: "" } catch (_: Exception) { "" }

    private fun networkType(type: Int): String = when (type) {
        TelephonyManager.NETWORK_TYPE_GPRS, TelephonyManager.NETWORK_TYPE_EDGE -> "2G"
        TelephonyManager.NETWORK_TYPE_UMTS, TelephonyManager.NETWORK_TYPE_HSPA -> "3G"
        TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
        TelephonyManager.NETWORK_TYPE_NR -> "5G"
        TelephonyManager.NETWORK_TYPE_CDMA -> "CDMA"
        else -> "غير معروف"
    }

    private fun addRow(title: String, value: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(14, 10, 14, 10)
            setBackgroundColor(Color.WHITE)
        }
        card.addView(text(title, 14, Color.rgb(130,105,85), true))
        card.addView(text(value, 17, Color.rgb(55,45,38), false))
        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 8
        details.addView(card, params)
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.RIGHT
            textDirection = View.TEXT_DIRECTION_RTL
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(2, 5, 2, 5)
        }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == permissionRequest && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            scan()
        } else {
            result.text = "لم يتم منح إذن قراءة معلومات الهاتف؛ لا يمكن إكمال الفحص."
        }
    }
}
