package com.abukinan.phoneinspector;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.BatteryManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.StatFs;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        TextView view = findViewById(R.id.specsContainer);
        view.setText(report());
        view.setTextIsSelectable(true);
    }
    private String report() {
        StringBuilder s = new StringBuilder();
        section(s, "معلومات الجهاز");
        line(s,"الشركة المصنّعة: "+Build.MANUFACTURER);
        line(s,"العلامة التجارية: "+Build.BRAND);
        line(s,"طراز الجهاز: "+Build.MODEL);
        line(s,"اسم الجهاز: "+Build.DEVICE);
        line(s,"اسم المنتج: "+Build.PRODUCT);
        line(s,"رقم البناء: "+Build.DISPLAY);
        line(s,"إصدار Android: "+Build.VERSION.RELEASE);
        line(s,"مستوى API: "+Build.VERSION.SDK_INT);
        line(s,"تصحيح الأمان: "+Build.VERSION.SECURITY_PATCH);
        line(s,"معرّف البناء: "+Build.ID);

        section(s,"الشاشة");
        DisplayMetrics dm=new DisplayMetrics();
        ((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(dm);
        line(s,"الدقة: "+dm.widthPixels+" × "+dm.heightPixels);
        line(s,"الكثافة: "+dm.densityDpi+" DPI");

        section(s,"البطارية");
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if(b!=null){
            int level=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1), scale=b.getIntExtra(BatteryManager.EXTRA_SCALE,100);
            int temp=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1), voltage=b.getIntExtra(BatteryManager.EXTRA_VOLTAGE,-1);
            int status=b.getIntExtra(BatteryManager.EXTRA_STATUS,-1);
            line(s,"نسبة الشحن: "+(level>=0?(level*100/Math.max(scale,1))+"%":"غير متاح"));
            line(s,"الحرارة: "+(temp>=0?String.format(Locale.US,"%.1f °C",temp/10.0):"غير متاح"));
            line(s,"الجهد: "+(voltage>=0?voltage+" mV":"غير متاح"));
            line(s,"الحالة: "+batteryStatus(status));
        } else line(s,"تعذر قراءة البطارية");

        section(s,"التخزين");
        try{
            StatFs fs=new StatFs(android.os.Environment.getDataDirectory().getPath());
            long total=fs.getTotalBytes(), free=fs.getAvailableBytes();
            line(s,"إجمالي قسم البيانات: "+bytes(total));
            line(s,"المتاح: "+bytes(free));
            line(s,"المستخدم تقريباً: "+bytes(Math.max(0,total-free)));
        }catch(Exception e){line(s,"تعذر قراءة التخزين");}

        section(s,"المستشعرات");
        SensorManager sm=(SensorManager)getSystemService(Context.SENSOR_SERVICE);
        if(sm!=null){
            java.util.List<Sensor> list=sm.getSensorList(Sensor.TYPE_ALL);
            line(s,"عدد المستشعرات: "+list.size());
            for(Sensor x:list) line(s,"• "+x.getName()+" — "+x.getVendor());
        }else line(s,"غير متاح");

        section(s,"ملاحظات");
        line(s,"• المعلومات مقروءة من واجهات Android المتاحة.");
        line(s,"• بعض بيانات المعالج والبطارية المتقدمة محجوبة عن التطبيقات العادية.");
        line(s,"• لا يجمع التطبيق IMEI أو رقم الهاتف.");
        line(s,"");
        line(s,"المطور: أبو كنان");
        return s.toString();
    }
    private void section(StringBuilder s,String t){line(s,"\n━━━━━━━━ "+t+" ━━━━━━━━");}
    private void line(StringBuilder s,String t){s.append(t).append("\n");}
    private String batteryStatus(int x){
        if(x==BatteryManager.BATTERY_STATUS_CHARGING)return "قيد الشحن";
        if(x==BatteryManager.BATTERY_STATUS_FULL)return "ممتلئة";
        if(x==BatteryManager.BATTERY_STATUS_DISCHARGING)return "قيد التفريغ";
        if(x==BatteryManager.BATTERY_STATUS_NOT_CHARGING)return "غير قيد الشحن";
        return "غير محددة";
    }
    private String bytes(long n){
        if(n<1024)return n+" B";
        double v=n; String[] u={"KB","MB","GB","TB"}; int i=-1;
        do{v/=1024.0;i++;}while(v>=1024&&i<u.length-1);
        return String.format(Locale.US,"%.2f %s",v,u[i]);
    }
}
