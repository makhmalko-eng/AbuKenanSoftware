# أبوكنان للبرمجيات وخدمات الجوال — الإصدار المستقل 2.0

مشروع Android مستقل داخل هذا المستودع:
- Application ID: `com.abukinan.mobilelab`
- Kotlin + Jetpack Compose
- Android 8.0 (API 26) وما بعده
- واجهة عربية RTL
- لا يعتمد على ملفات أو حزم التطبيق السابق

## البناء
من هذا المجلد شغّل:
```bash
gradle assembleDebug
```
ملف APK الناتج:
`app/build/outputs/apk/debug/app-debug.apk`

## حدود النظام
تُعرض فقط المعلومات التي تسمح بها واجهات Android. لا ينفذ التطبيق فك قفل أو تجاوز FRP/MDM/Knox أو تغيير لغة النظام قسراً. بعض معلومات الشبكة والعتاد تختلف حسب الشركة والطراز وإصدار Android.

هذه نسخة تطوير Debug وليست إصدار Release موقعاً للنشر.
