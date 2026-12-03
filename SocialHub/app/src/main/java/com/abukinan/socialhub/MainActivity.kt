package com.abukinan.socialhub

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {
    private val backgroundColor = Color.rgb(22, 12, 8)
    private val surface = Color.rgb(47, 30, 20)
    private val gold = Color.rgb(231, 185, 95)
    private val ivory = Color.rgb(250, 239, 218)
    private val secondary = Color.rgb(190, 169, 143)
    private lateinit var page: LinearLayout
    private lateinit var search: EditText
    private lateinit var grid: GridLayout
    private lateinit var chips: LinearLayout
    private var category = "الكل"
    private var favoritesOnly = false
    private val favorites = linkedSetOf<String>()

    data class Service(val name:String, val mark:String, val url:String, val section:String, val color:Int)
    private val services = listOf(
        Service("واتساب","☎","https://www.whatsapp.com/","التواصل",0xFF20C76A.toInt()),
        Service("تيليجرام","➤","https://telegram.org/","التواصل",0xFF229ED9.toInt()),
        Service("فيسبوك","f","https://www.facebook.com/","التواصل",0xFF1877F2.toInt()),
        Service("إنستغرام","◎","https://www.instagram.com/","التواصل",0xFFE1306C.toInt()),
        Service("تيك توك","♪","https://www.tiktok.com/","التواصل",0xFF111111.toInt()),
        Service("سناب شات","S","https://www.snapchat.com/","التواصل",0xFFFFE500.toInt()),
        Service("إكس","X","https://x.com/","التواصل",0xFF111111.toInt()),
        Service("لينكدإن","in","https://www.linkedin.com/","التواصل",0xFF0A66C2.toInt()),
        Service("ماسنجر","ϟ","https://www.messenger.com/","التواصل",0xFF087DFA.toInt()),
        Service("يوتيوب","▶","https://www.youtube.com/","الفيديو",0xFFFF0033.toInt()),
        Service("يوتيوب ميوزك","♫","https://music.youtube.com/","الفيديو",0xFFFF0033.toInt()),
        Service("تويتش","▣","https://www.twitch.tv/","الفيديو",0xFF9146FF.toInt()),
        Service("جوجل","G","https://www.google.com/","المواقع",0xFFFFFFFF.toInt()),
        Service("Gmail","M","https://mail.google.com/","المواقع",0xFFFFFFFF.toInt()),
        Service("خرائط جوجل","⌖","https://maps.google.com/","المواقع",0xFFFFFFFF.toInt()),
        Service("ويكيبيديا","W","https://www.wikipedia.org/","المواقع",0xFFFFFFFF.toInt()),
        Service("ChatGPT","✳","https://chatgpt.com/","الذكاء الاصطناعي",0xFF111111.toInt()),
        Service("Gemini","✦","https://gemini.google.com/","الذكاء الاصطناعي",0xFF202B55.toInt()),
        Service("ترجمة جوجل","文","https://translate.google.com/","الأدوات",0xFFFFFFFF.toInt()),
        Service("Canva","C","https://www.canva.com/","الأدوات",0xFF7D2AE8.toInt()),
        Service("خرائط","⌖","https://maps.google.com/","الأدوات",0xFFFFFFFF.toInt()),
        Service("Reddit","r","https://www.reddit.com/","المجتمعات",0xFFFF4500.toInt())
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(backgroundColor) }
        val scroll = ScrollView(this).apply { fillViewport=true }
        page = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(17),dp(15),dp(17),dp(24)) }
        scroll.addView(page)
        root.addView(scroll, LinearLayout.LayoutParams(-1,0,1f))
        root.addView(bottomNavigation(), LinearLayout.LayoutParams(-1,dp(58)))
        setContentView(root)
        buildHome()
    }

    private fun dp(v:Int) = (v * resources.displayMetrics.density).toInt()
    private fun shape(color:Int, radius:Int=18, border:Int=0) = GradientDrawable().apply {
        setColor(color); cornerRadius=dp(radius).toFloat()
        if(border!=0) setStroke(dp(1),border)
    }
    private fun label(value:String,size:Float,color:Int,bold:Boolean=false)=TextView(this).apply {
        text=value; textSize=size; setTextColor(color); gravity=Gravity.CENTER_VERTICAL
        if(bold) typeface=Typeface.DEFAULT_BOLD
    }

    private fun buildHome() {
        page.removeAllViews()
        val hero=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER
            background=GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF432817.toInt(),0xFF1B100A.toInt())).apply {
                cornerRadius=dp(24).toFloat(); setStroke(dp(1),gold)
            }
            setPadding(dp(15),dp(16),dp(15),dp(17))
        }
        hero.addView(label("♛",38f,gold,true).apply{gravity=Gravity.CENTER})
        hero.addView(label("برامج التواصل الاجتماعي",22f,ivory,true).apply{gravity=Gravity.CENTER})
        hero.addView(label("أهلاً وسهلاً أبوكنان 👋",17f,gold,true).apply{gravity=Gravity.CENTER;setPadding(0,dp(7),0,0)})
        hero.addView(label("كل تطبيقاتك ومواقعك المفضلة في مكان واحد",12f,secondary).apply{gravity=Gravity.CENTER;setPadding(0,dp(5),0,0)})
        page.addView(hero,LinearLayout.LayoutParams(-1,-2))

        search=EditText(this).apply {
            hint="ابحث عن تطبيق أو موقع..."; setHintTextColor(secondary); setTextColor(ivory); textSize=15f
            singleLine=true; setPadding(dp(16),0,dp(16),0); background=shape(surface,24,0xFF705338.toInt())
        }
        val searchParams=LinearLayout.LayoutParams(-1,dp(49)); searchParams.topMargin=dp(15)
        page.addView(search,searchParams)

        chips=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
        val chipScroll=HorizontalScrollView(this).apply{isHorizontalScrollBarEnabled=false;addView(chips)}
        val chipParams=LinearLayout.LayoutParams(-1,-2);chipParams.topMargin=dp(13)
        page.addView(chipScroll,chipParams)
        page.addView(label("⭐  التطبيقات والمواقع المشهورة",17f,ivory,true).apply{setPadding(dp(2),dp(18),0,dp(9))})
        grid=GridLayout(this).apply{columnCount=3;useDefaultMargins=false}
        page.addView(grid)
        search.addTextChangedListener(object:TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){renderGrid()}
            override fun afterTextChanged(s:Editable?){}
        })
        renderChips()
        renderGrid()
    }

    private fun renderChips() {
        chips.removeAllViews()
        val options=listOf("الكل","التواصل","الفيديو","المواقع","الذكاء الاصطناعي","الأدوات","المجتمعات")
        options.forEach { option ->
            val chip=TextView(this).apply {
                text=option; textSize=12f; gravity=Gravity.CENTER
                setPadding(dp(13),dp(9),dp(13),dp(9))
                setTextColor(if(category==option) backgroundColor else ivory)
                background=shape(if(category==option) gold else surface,22)
                setOnClickListener { category=option; favoritesOnly=false; renderChips(); renderGrid() }
            }
            val params=LinearLayout.LayoutParams(-2,dp(37));params.marginEnd=dp(7)
            chips.addView(chip,params)
        }
    }

    private fun renderGrid() {
        if(!::grid.isInitialized) return
        grid.removeAllViews()
        val query=if(::search.isInitialized) search.text.toString().trim() else ""
        val filtered=services.filter {
            (category=="الكل" || it.section==category) &&
            (!favoritesOnly || favorites.contains(it.name)) &&
            (it.name.contains(query,true) || it.section.contains(query,true))
        }
        filtered.forEach { service ->
            val card=LinearLayout(this).apply {
                orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER
                background=shape(surface,17,0xFF5A412C.toInt())
                setPadding(dp(4),dp(11),dp(4),dp(9))
                setOnClickListener { launch(service.url) }
                setOnLongClickListener {
                    if(favorites.contains(service.name)) favorites.remove(service.name) else favorites.add(service.name)
                    Toast.makeText(this@MainActivity,if(favorites.contains(service.name)) "أضيف إلى المفضلة" else "أزيل من المفضلة",Toast.LENGTH_SHORT).show()
                    renderGrid(); true
                }
            }
            val logo=TextView(this).apply {
                text=service.mark; textSize=if(service.mark.length>1) 22f else 29f
                gravity=Gravity.CENTER; typeface=Typeface.DEFAULT_BOLD
                setTextColor(if(service.color==Color.WHITE || service.color==0xFFFFFFFF.toInt() || service.color==0xFFFFE500.toInt()) 0xFF29221B.toInt() else Color.WHITE)
                background=shape(service.color,16)
            }
            card.addView(logo,LinearLayout.LayoutParams(dp(55),dp(55)))
            card.addView(label(service.name,11.5f,ivory,true).apply{gravity=Gravity.CENTER;setPadding(0,dp(7),0,0)})
            if(favorites.contains(service.name)) card.addView(label("★",11f,gold,true).apply{gravity=Gravity.CENTER})
            val params=GridLayout.LayoutParams().apply {
                width=0; height=dp(112); columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f)
                setMargins(dp(4),dp(4),dp(4),dp(4))
            }
            grid.addView(card,params)
        }
        if(filtered.isEmpty()) grid.addView(label("لا توجد نتائج مطابقة",14f,secondary).apply{setPadding(dp(12),dp(20),0,dp(20))})
    }

    private fun launch(url:String) {
        try { startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url))) }
        catch(_:Exception) { Toast.makeText(this,"تعذر فتح الرابط، تحقق من اتصال الإنترنت",Toast.LENGTH_LONG).show() }
    }

    private fun bottomNavigation():View {
        val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;setBackgroundColor(0xFF21140D.toInt())}
        val tabs=listOf("⌂\nالرئيسية","▦\nالتصنيفات","★\nالمفضلة","ⓘ\nحول")
        tabs.forEachIndexed { index,title ->
            val item=label(title,12f,if(index==0) gold else secondary,true).apply {
                gravity=Gravity.CENTER
                setOnClickListener {
                    when(index) {
                        0 -> { category="الكل"; favoritesOnly=false; if(::search.isInitialized) search.setText(""); renderChips(); renderGrid() }
                        1 -> { category=if(category=="الكل") "التواصل" else "الكل"; favoritesOnly=false; renderChips(); renderGrid() }
                        2 -> { favoritesOnly=!favoritesOnly; category="الكل"; renderChips(); renderGrid(); Toast.makeText(this@MainActivity,"اضغط مطولاً على أي بطاقة لإضافتها للمفضلة",Toast.LENGTH_SHORT).show() }
                        3 -> Toast.makeText(this@MainActivity,"برامج التواصل الاجتماعي • تطوير أبوكنان",Toast.LENGTH_LONG).show()
                    }
                }
            }
            bar.addView(item,LinearLayout.LayoutParams(0,-1,1f))
        }
        return bar
    }
}
