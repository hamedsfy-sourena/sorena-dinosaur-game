package com.sorena.dinosaur
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private var score = 0
    private var level = 1
    private var answered = 0
    private var highScore = 0
    private var coins = 0
    private var correctInStage = 0
    private var streak = 0
    private var bossHealth = 2
    private var playerHearts = 3
    private val usedQuestions = mutableSetOf<Int>()
    private lateinit var scoreView: TextView
    private lateinit var highScoreView: TextView
    private lateinit var stageView: TextView
    private lateinit var challengeProgressView: TextView
    private lateinit var bossView: TextView
    private lateinit var healthView: TextView
    private lateinit var sceneView: DinoSceneView
    private lateinit var questionView: TextView
    private lateinit var feedbackView: TextView
    private lateinit var answers: LinearLayout
    private lateinit var nextButton: Button
    private var current: Question? = null
    private val questions = listOf(
        Question("دایناسورها در چه زمانی زندگی می‌کردند؟", listOf("میلیون‌ها سال پیش", "هفته پیش", "همین امروز"), 0, "دایناسورها میلیون‌ها سال پیش روی زمین زندگی می‌کردند."),
        Question("کدام دایناسور گردن بسیار بلندی داشت؟", listOf("تیرانوسور", "براکیوسور", "تریسراتوپس"), 1, "براکیوسور گردن بلندی داشت تا به برگ درختان برسد."),
        Question("تریسراتوپس چند شاخ روی سرش داشت؟", listOf("یک شاخ", "دو شاخ", "سه شاخ"), 2, "تریسراتوپس سه شاخ روی سرش داشت."),
        Question("غذای تیرانوسور بیشتر چه بود؟", listOf("گوشت", "علف", "سنگ"), 0, "تیرانوسور یک شکارچی گوشت‌خوار بود."),
        Question("کدام جانور امروزی از خویشاوندان نزدیک دایناسورهاست؟", listOf("گربه", "پرندگان", "ماهی قرمز"), 1, "پرندگان امروزی از نسل دایناسورهای پردار هستند."),
        Question("کدام دایناسور زره و دم گرزدار داشت؟", listOf("آنکیلوسور", "ولوسی‌رپتور", "استگوسور"), 0, "آنکیلوسور بدن زره‌دار و دم محکمی داشت."),
        Question("استگوسور روی پشتش چه چیزی داشت؟", listOf("بال بزرگ", "صفحه‌های استخوانی", "شاخ بلند"), 1, "استگوسور صفحه‌های استخوانی روی پشتش داشت."),
        Question("بیشتر دایناسورهای گیاه‌خوار چه می‌خوردند؟", listOf("برگ و گیاه", "ماهی", "گوشت"), 0, "دایناسورهای گیاه‌خوار از برگ‌ها و گیاهان تغذیه می‌کردند."),
        Question("فسیل چیست؟", listOf("باقی‌مانده یا اثر جاندار قدیمی", "سنگ جادویی", "تخم تازه"), 0, "فسیل‌ها سرنخ‌هایی از زندگی گذشته زمین هستند."),
        Question("دایناسورها در کدام دوران بسیار فراوان بودند؟", listOf("مزوزوئیک", "امروز", "عصر یخبندان اخیر"), 0, "دوران مزوزوئیک عصر دایناسورها نامیده می‌شود."),
        Question("کدام دایناسور سه شاخ داشت؟", listOf("تریسراتوپس", "استگوسور", "براکیوسور"), 0, "تریسراتوپس سه شاخ و یک یقه استخوانی داشت."),
        Question("کدام دایناسور سریع و کوچک‌تر از تیرانوسور بود؟", listOf("ولوسی‌رپتور", "براکیوسور", "دیپلودوکوس"), 0, "ولوسی‌رپتورها شکارچیان چابکی بودند."),
        Question("دایناسورها چگونه به دنیا می‌آمدند؟", listOf("از تخم", "از آب", "از زیر خاک"), 0, "دایناسورها تخم می‌گذاشتند."),
        Question("کدام جانور پرنده امروزی از نسل دایناسورهاست؟", listOf("مرغ", "پروانه", "خفاش"), 0, "پرندگان امروزی بازماندگان دایناسورهای پردار هستند."),
        Question("کدام دایناسور صفحه‌هایی روی پشتش داشت؟", listOf("استگوسور", "تریسراتوپس", "تیرانوسور"), 0, "صفحه‌های پشت استگوسور ویژگی معروف آن است."),
        Question("دایناسورها چند میلیون سال پیش منقرض شدند؟", listOf("حدود ۶۶ میلیون سال پیش", "۶۶ سال پیش", "هزار سال پیش"), 0, "بیشتر دایناسورهای غیرپرنده حدود ۶۶ میلیون سال پیش منقرض شدند."),
        Question("کدام دایناسور گردن بسیار بلندی داشت؟", listOf("دیپلودوکوس", "تیرانوسور", "ولوسی‌رپتور"), 0, "دیپلودوکوس گیاه‌خوار و دارای گردن و دم بلند بود."),
        Question("دانشمندان از چه چیزی برای شناخت دایناسورها کمک می‌گیرند؟", listOf("فسیل‌ها", "داستان‌های خیالی", "ابرها"), 0, "فسیل‌ها مهم‌ترین شواهد مستقیم از دایناسورها هستند."),
        Question("کدام دایناسور بدن زره‌دار داشت؟", listOf("آنکیلوسور", "کامپسوگناتوس", "آرکئوپتریکس"), 0, "آنکیلوسور زره استخوانی و دم گرزدار داشت."),
        Question("تیرانوسور بیشتر با چه چیزی شکار می‌کرد؟", listOf("آرواره و دندان‌های قوی", "بال‌های بزرگ", "شاخ‌های سه‌گانه"), 0, "تیرانوسور دندان‌ها و آرواره بسیار نیرومندی داشت."),
        Question("آیا همه دایناسورها غول‌پیکر بودند؟", listOf("نه، بعضی کوچک بودند", "بله، همه بزرگ بودند", "همه هم‌اندازه بودند"), 0, "اندازه دایناسورها بسیار متنوع بود."),
        Question("کدام محیط برای فسیل‌شدن بقایا مناسب‌تر است؟", listOf("رسوب و گل", "آتش", "باد شدید"), 0, "رسوبات می‌توانند بقایا را سریع بپوشانند و حفظ کنند."),
        Question("کدام دایناسور به خاطر صفحات بزرگ روی پشتش شناخته می‌شود؟", listOf("استگوسور", "تیرانوسور", "کامپسوگناتوس"), 0, "استگوسور صفحه‌های استخوانی مشخصی روی پشتش داشت."),
        Question("پتروسورها چه جانورانی بودند؟", listOf("خزندگان پرنده و خویشاوند دایناسورها", "ماهی‌های غول‌پیکر", "پستانداران دریایی"), 0, "پتروسورها خزندگان پرنده بودند، اما دایناسور محسوب نمی‌شدند."),
        Question("کدام دوره پس از ژوراسیک آمد؟", listOf("کرتاسه", "تریاس", "عصر یخبندان"), 0, "ترتیب دوره‌های مزوزوئیک تریاس، ژوراسیک و کرتاسه است."),
        Question("دانشمندی که فسیل‌ها را بررسی می‌کند چه نام دارد؟", listOf("دیرینه‌شناس", "ستاره‌شناس", "اقیانوس‌شناس"), 0, "دیرینه‌شناسان از فسیل‌ها برای شناخت زندگی گذشته استفاده می‌کنند."),
        Question("کدام دایناسور منقار اردکی داشت؟", listOf("هادروسور", "تیرانوسور", "آنکیلوسور"), 0, "هادروسورها گروهی از دایناسورهای گیاه‌خوار منقاراردکی بودند."),
        Question("بیشتر دایناسورهای غیرپرنده چه زمانی از بین رفتند؟", listOf("در پایان دوره کرتاسه", "در آغاز ژوراسیک", "در عصر یخبندان"), 0, "انقراض دایناسورهای غیرپرنده در پایان کرتاسه رخ داد."),
        Question("کدام ویژگی به پرندگان امروزی کمک به پرواز می‌کند؟", listOf("پرها و بال‌ها", "شاخ‌های بلند", "زره سنگی"), 0, "پرها در پرواز و تنظیم دمای بدن پرندگان نقش دارند."),
        Question("دایناسورهای گیاه‌خوار معمولاً چه دندان‌هایی داشتند؟", listOf("مناسب بریدن یا خردکردن گیاه", "همیشه نیش‌های بسیار بلند", "بدون هیچ دندانی"), 0, "شکل دندان‌ها با نوع غذای جانور ارتباط داشت."),
        Question("فسیل ردپا چه چیزی را نشان می‌دهد؟", listOf("نشانه‌ای از حرکت جانور", "رنگ واقعی پوست", "صدای جانور"), 0, "ردپاها می‌توانند درباره اندازه و حرکت جانور اطلاعات بدهند."),
        Question("کدام جانور باستانی گردن و دم بسیار بلندی داشت؟", listOf("دیپلودوکوس", "ولوسی‌رپتور", "تیرانوسور"), 0, "دیپلودوکوس از دایناسورهای گیاه‌خوار و بسیار درازگردن بود."),
        Question("آرکئوپتریکس چه ویژگی جالبی داشت؟", listOf("پر داشت و ویژگی‌های دایناسوری هم داشت", "زره فلزی داشت", "در دریا زندگی می‌کرد"), 0, "آرکئوپتریکس یکی از فسیل‌های مهم برای شناخت پیوند تکاملی دایناسورهای پردار و پرندگان است."),
        Question("دانشمندان از لایه‌های سنگی چه چیزی می‌فهمند؟", listOf("ترتیب نسبی زمان تشکیل فسیل‌ها", "رنگ صدای دایناسورها", "سرعت باد امروز"), 0, "لایه‌های سنگی به دانشمندان کمک می‌کنند سن نسبی فسیل‌ها را بررسی کنند."),
        Question("دایناسورهای سوروپود معمولاً چه نوع جانورانی بودند؟", listOf("گیاه‌خوار و گردن‌بلند", "شکارچی پرنده", "خزنده کوچک دریایی"), 0, "سوروپودها گروهی از دایناسورهای گیاه‌خوار با گردن و دم بلند بودند."),
        Question("شهاب‌سنگ بزرگِ پایان کرتاسه چه اثری داشت؟", listOf("به تغییرات شدید محیطی و انقراض کمک کرد", "دایناسورها را نامرئی کرد", "اقیانوس‌ها را خشک کرد"), 0, "برخورد سیارک در پایان کرتاسه از عوامل اصلی انقراض گسترده بود."),
        Question("فسیل‌ها بیشتر در کجا پیدا می‌شوند؟", listOf("در سنگ‌های رسوبی", "در ابرها", "در شعله آتش"), 0, "بسیاری از فسیل‌ها در سنگ‌های رسوبی حفظ می‌شوند."),
        Question("آیا پتروسورها دایناسور بودند؟", listOf("نه، خزندگان پرنده خویشاوندشان بودند", "بله، همه دایناسور بودند", "آن‌ها پستاندار بودند"), 0, "پتروسورها خزندگان پرنده بودند و با دایناسورها خویشاوندی داشتند، اما دایناسور نبودند."),
        Question("دندان‌های دایناسورهای گیاه‌خوار چه کمکی می‌کرد؟", listOf("بریدن یا خرد کردن گیاهان", "شلیک آب", "پرواز کردن"), 0, "شکل و آرایش دندان‌ها با نوع خوراک دایناسور ارتباط داشت."),
        Question("ردپاهای فسیلی در دسته کدام فسیل‌ها قرار می‌گیرند؟", listOf("فسیل‌های اثری", "فسیل‌های فلزی", "سنگ‌های آذرین"), 0, "ردپاها و لانه‌ها نمونه‌هایی از فسیل‌های اثری هستند."),
        Question("چرا دانشمندان استخوان‌های فسیل‌شده را کنار هم می‌چینند؟", listOf("برای بازسازی شکل بدن جانور", "برای زنده کردن دایناسور", "برای ساختن شهاب‌سنگ"), 0, "با مقایسه استخوان‌ها می‌توانند درباره اندازه و حرکت جانوران گذشته نتیجه‌گیری کنند."),
        Question("کدام گزینه درباره پرندگان امروزی درست است؟", listOf("آن‌ها دایناسورهای زنده‌مانده از شاخه پردار هستند", "از پتروسورها به وجود آمده‌اند", "هیچ ارتباطی با دایناسورها ندارند"), 0, "پرندگان امروزی از تبار دایناسورهای تروپود پردار هستند."),
        Question("چرا فسیل‌های یک گونه در لایه‌های گوناگون سنگی اهمیت دارند؟", listOf("به بررسی تغییرات آن در زمان کمک می‌کنند", "رنگ زنده جانور را نشان می‌دهند", "صدای جانور را ضبط می‌کنند"), 0, "جایگاه فسیل در لایه‌های سنگی می‌تواند سرنخ‌هایی درباره زمان و تغییرات زیستی بدهد.", difficulty = 2),
        Question("تفاوت اصلی دایناسورهای پرنده‌مانند با پتروسورها چیست؟", listOf("پرندگان‌مانندها دایناسور بودند؛ پتروسورها خزندگان پرنده جداگانه بودند", "هر دو ماهی بودند", "پتروسورها پستاندار بودند"), 0, "پتروسورها گروه جداگانه‌ای از خزندگان پرنده بودند، نه دایناسور.", difficulty = 2),
        Question("استخوان‌های توخالی در بعضی دایناسورها چه فایده‌ای داشت؟", listOf("کاهش وزن اسکلت", "ذخیره آتش", "تولید نور"), 0, "در برخی دایناسورها استخوان‌های دارای فضاهای هوایی به سبک‌تر شدن اسکلت کمک می‌کردند.", difficulty = 2),
        Question("از شکل لگن دایناسورها دانشمندان چه چیزی را بررسی می‌کنند؟", listOf("روابط گروهی و ویژگی‌های بدنی", "رنگ پوست قطعی", "صدای دقیق"), 0, "ویژگی‌های لگن یکی از معیارهای مهم در طبقه‌بندی دایناسورهاست.", difficulty = 2),
        Question("کدام دوره پس از ژوراسیک آمد؟", listOf("کرتاسه", "تریاس", "پالئوزوئیک"), 0, "ترتیب دوره‌ها تریاس، ژوراسیک و سپس کرتاسه است.", difficulty = 2),
        Question("چرا وجود پر در فسیل بعضی تروپودها مهم است؟", listOf("نشان می‌دهد پر پیش از پرواز هم وجود داشته", "ثابت می‌کند همه پرواز می‌کردند", "یعنی آن‌ها پستاندار بودند"), 0, "پرها احتمالاً ابتدا برای کارکردهایی مانند عایق یا نمایش پدیدار شدند و الزاماً برای پرواز نبودند.", difficulty = 2),
        Question("کدام شواهد می‌تواند رژیم غذایی دایناسور را روشن کند؟", listOf("دندان‌ها و محتویات فسیل‌شده معده", "رنگ سنگ اطراف", "اندازه سایه"), 0, "دندان‌ها، آثار گازگرفتگی و گاهی محتویات گوارشی فسیل‌شده سرنخ غذایی می‌دهند.", difficulty = 2),
        Question("تخم‌های فسیل‌شده چه اطلاعاتی می‌دهند؟", listOf("درباره تولیدمثل و رشد جنین", "درباره صدای والدین", "درباره سرعت باد"), 0, "تخم‌ها و لانه‌های فسیلی به شناخت شیوه تولیدمثل و مراقبت از نوزادان کمک می‌کنند.", difficulty = 2),
        Question("چرا دانشمندان از چندین فسیل برای بازسازی یک گونه استفاده می‌کنند؟", listOf("برای جدا کردن تفاوت فردی از ویژگی‌های گونه", "برای تغییر سن سنگ‌ها", "برای حدس رنگ قطعی"), 0, "نمونه‌های متعدد کمک می‌کنند تنوع فردی، سن و تفاوت‌های واقعی گونه بهتر تشخیص داده شوند.", difficulty = 3),
        Question("انقراض پایان کرتاسه کدام گروه را از میان برد؟", listOf("دایناسورهای غیرپرنده", "همه خزندگان", "همه پستانداران"), 0, "دایناسورهای غیرپرنده منقرض شدند، اما شاخه پرندگان از دایناسورها باقی ماند.", difficulty = 3),
        Question("چرا تعیین سن رادیومتری برای برخی سنگ‌ها مفید است؟", listOf("با واپاشی ایزوتوپ‌ها سن تقریبی را برآورد می‌کند", "رنگ فسیل را تعیین می‌کند", "قد جانور را اندازه می‌گیرد"), 0, "روش‌های رادیومتری از نرخ واپاشی ایزوتوپ‌های ناپایدار برای برآورد سن استفاده می‌کنند.", difficulty = 3),
        Question("تفاوت فسیل بدن و فسیل اثری چیست؟", listOf("یکی بقایای بدن و دیگری نشانه فعالیت جانور است", "هر دو فقط دندان‌اند", "فسیل اثری همیشه زنده است"), 0, "استخوان و دندان فسیل بدن‌اند؛ ردپا و لانه فسیل اثری محسوب می‌شوند.", difficulty = 3),
        Question("چرا پرندگان در گروه دایناسورها قرار می‌گیرند؟", listOf("ویژگی‌های آناتومی و شواهد تکاملی آن‌ها را در تروپودها جای می‌دهد", "چون می‌توانند شنا کنند", "چون تخم می‌گذارند"), 0, "مجموعه‌ای از ویژگی‌های اسکلتی و شواهد فسیلی جایگاه پرندگان را در تبار دایناسورهای تروپود نشان می‌دهد.", difficulty = 3),
        Question("کدام عامل در حفظ شدن فسیل نقش مهمی دارد؟", listOf("دفن سریع و شرایط مناسب رسوبی", "ماندن طولانی روی سطح زمین", "تابش مستقیم خورشید"), 0, "دفن سریع می‌تواند بقایا را از فرسایش و تجزیه دور کند و شانس فسیل‌شدن را افزایش دهد.", difficulty = 3),
        Question("چرا بازسازی رنگ دایناسورها معمولاً قطعی نیست؟", listOf("رنگدانه‌ها به‌ندرت حفظ می‌شوند و شواهد محدود است", "همه دایناسورها یک‌رنگ بودند", "سنگ‌ها رنگ را همیشه عوض می‌کنند"), 0, "در موارد نادری ساختارهای رنگدانه‌ای حفظ شده‌اند، اما برای بسیاری از گونه‌ها رنگ دقیق نامعلوم است.", difficulty = 3),
        Question("ردّ گازگرفتگی روی استخوان فسیلی چه چیزی را ممکن است نشان دهد؟", listOf("رفتار تغذیه‌ای یا درگیری جانوران", "رنگ چشم", "مسیر مهاجرت پرندگان امروزی"), 0, "الگوی آسیب استخوان می‌تواند درباره تغذیه، شکار لاشه یا تعامل جانوران سرنخ بدهد.", difficulty = 3)
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        highScore = getSharedPreferences("sorena_game", MODE_PRIVATE).getInt("high_score", 0)
        coins = getSharedPreferences("sorena_game", MODE_PRIVATE).getInt("coins", 0)
        level = getSharedPreferences("sorena_game", MODE_PRIVATE).getInt("stage", 1)
        window.statusBarColor = Color.rgb(16, 45, 37)
        window.navigationBarColor = Color.rgb(16, 45, 37)
        buildScreen()
        updateScore()
        nextQuestion()
    }
    private fun makeText(value: String, size: Float, color: Int = Color.rgb(30, 45, 38)) =
        TextView(this).apply { text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER; setPadding(18, 12, 18, 12) }
    private fun buildScreen() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(20, 24, 20, 28); setBackgroundColor(Color.rgb(239, 248, 226)) }
        scroll.addView(root); setContentView(scroll)
        sceneView = DinoSceneView(this, StageCatalog.get(level).biome)
        root.addView(sceneView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 230))
        root.addView(makeText("🦖🌿", 42f))
        root.addView(makeText("ماجراجویی سورنا", 30f, Color.rgb(20, 91, 62)))
        root.addView(makeText("قهرمان دره دایناسورها | بیش از ۱۰۰ مرحله!", 17f))
        scoreView = makeText("", 19f, Color.rgb(151, 92, 0)); root.addView(scoreView)
        highScoreView = makeText("", 16f, Color.rgb(20, 91, 62)); root.addView(highScoreView)
        stageView = makeText("", 16f, Color.rgb(92, 75, 35)); root.addView(stageView)
        challengeProgressView = makeText("", 16f, Color.rgb(20, 91, 62)); root.addView(challengeProgressView)
        bossView = makeText("", 18f, Color.rgb(156, 54, 35)); root.addView(bossView)
        healthView = makeText("", 20f, Color.rgb(190, 55, 65)); root.addView(healthView)
        root.addView(makeText("به اردوگاه دایناسورها خوش اومدی سورنا!", 20f, Color.rgb(20, 91, 62)))
        root.addView(makeText("هر ۱۰ مرحله یک نبرد رئیس؛ با پیشرفت، چالش‌ها سخت‌تر می‌شوند! 👑", 16f))
        questionView = makeText("", 22f); root.addView(questionView)
        answers = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }; root.addView(answers)
        feedbackView = makeText("", 17f, Color.rgb(20, 91, 62)); root.addView(feedbackView)
        nextButton = Button(this).apply { text = "سؤال بعدی 🚀"; textSize = 18f; setOnClickListener { nextQuestion() } }; root.addView(nextButton)
        root.addView(Button(this).apply { text = "شروع دوباره 🔄"; textSize = 16f; setOnClickListener { restartGame() } })
        root.addView(makeText("⭐ هر پاسخ درست سکه می‌دهد | 👑 در نبرد رئیس، دو ضربه درست برای شکست لازم است", 14f))
    }
    private fun updateScore() {
        val digits = "۰۱۲۳۴۵۶۷۸۹"
        fun fa(n: Int) = n.toString().map { digits[it.digitToInt()] }.joinToString("")
        scoreView.text = "⭐ امتیاز: ${fa(score)}     🏆 مرحله: ${fa(level)}     🔥 زنجیره: ${fa(streak)}"
        highScoreView.text = "🥇 بهترین امتیاز: ${fa(highScore)}     🪙 سکه: ${fa(coins)}"
        val stageInfo = StageCatalog.get(level)
        sceneView.setStage(stageInfo.biome, level % 10 == 0)
        stageView.text = "🗺️ ${stageInfo.title} | ${stageInfo.difficulty}\n🎯 مأموریت: ${stageInfo.mission}"
        bossView.visibility = if (level % 10 == 0) View.VISIBLE else View.GONE
        bossView.text = "👑 سلامت رئیس: " + (if (bossHealth > 0) "🟥".repeat(bossHealth) + "⬜".repeat(2 - bossHealth) else "شکست خورد!")
        healthView.text = "❤️ جان سورنا: " + "❤️".repeat(playerHearts) + "🖤".repeat(3 - playerHearts)
        refreshChallengeProgress()
    }
    private fun refreshChallengeProgress() {
        val done = usedQuestions.size.coerceAtMost(3)
        challengeProgressView.text = "پیشرفت چالش: " + "🟩".repeat(done) + "⬜".repeat(3 - done) + "  ${done}/۳"
    }
    private fun nextQuestion() {
        if (usedQuestions.size == 3) {
            usedQuestions.clear()
            answered = 0
            if (level % 10 == 0 && bossHealth > 0) {
                correctInStage = 0
                bossHealth = 2
                feedbackView.text = "👑 رئیس هنوز شکست نخورده! دو ضربه لازم بود؛ دوباره تلاش کن و پاسخ‌های درست بده!"
            } else {
                val defeatedBoss = level % 10 == 0
                if (defeatedBoss) { coins += 50; sceneView.showVictory() }
                level++
                bossHealth = 2
                correctInStage = 0
                getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("stage", level).putInt("coins", coins).apply()
                feedbackView.text = if (defeatedBoss) "🏆 رئیس شکست خورد! ۵۰ سکه جایزه گرفتی؛ مرحله تازه باز شد!" else "🎉 سه چالش تمام شد؛ مرحله تازه باز شد!"
            }
            updateScore()
        }
        var index: Int
        val questionLimit = questions.size
        if (usedQuestions.size >= questionLimit) usedQuestions.clear()
        val maxDifficulty = when { level < 10 -> 1; level < 30 -> 2; else -> 3 }
        var eligible = (0 until questionLimit.coerceAtMost(questions.size)).filter { questions[it].difficulty <= maxDifficulty && it !in usedQuestions }
        if (eligible.isEmpty()) { usedQuestions.clear(); eligible = (0 until questionLimit.coerceAtMost(questions.size)).filter { questions[it].difficulty <= maxDifficulty } }
        index = eligible.random()
        usedQuestions.add(index)
        refreshChallengeProgress()
        val original = questions[index]
        val shuffledOptions = original.options.mapIndexed { optionIndex, option -> optionIndex to option }.shuffled()
        current = original.copy(
            options = shuffledOptions.map { it.second },
            correct = shuffledOptions.indexOfFirst { it.first == original.correct }
        )
        answered++
        val stageInfo = StageCatalog.get(level)
        questionView.text = (if (level % 10 == 0) "👑 نبرد رئیس مرحله $level | ${stageInfo.boss}\n" else "🧭 ${stageInfo.title}\n") + current!!.title
        feedbackView.text = "یکی از جواب‌ها رو انتخاب کن!"; feedbackView.tag = null; nextButton.isEnabled = false
        answers.removeAllViews()
        current!!.options.forEachIndexed { optionIndex, option ->
            answers.addView(Button(this).apply { text = option; textSize = 17f; setOnClickListener { checkAnswer(optionIndex) } })
        }
    }
    private fun checkAnswer(index: Int) {
        val q = current ?: return
        if (feedbackView.tag == q.title) return
        feedbackView.tag = q.title
        if (index == q.correct) {
            sceneView.showImpact(true)
            streak++
            score++
            correctInStage++
            if (level % 10 == 0) bossHealth = (bossHealth - 1).coerceAtLeast(0)
            val reward = if (level % 10 == 0) 25 else if (level >= 60) 15 else 10
            val comboBonus = if (streak > 0 && streak % 3 == 0) 5 else 0
            coins += reward + comboBonus
            feedbackView.text = "آفرین قهرمان! 🌟  +${reward + comboBonus} سکه" + (if (comboBonus > 0) " (جایزه زنجیره پاسخ درست!)" else "") + "\n${q.explanation}"
            if (score > highScore) highScore = score
            getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("high_score", highScore).putInt("coins", coins).apply()
        } else {
            sceneView.showImpact(false)
            streak = 0
            playerHearts = (playerHearts - 1).coerceAtLeast(0)
            if (playerHearts == 0) {
                playerHearts = 3
                usedQuestions.clear()
                answered = 0
                correctInStage = 0
                bossHealth = 2
                feedbackView.text = "💫 سورنا خسته شد، اما تسلیم نشد! سه قلبش برگشت؛ این چالش رو دوباره امتحان کن! 💚\nپاسخ درست: ${q.options[q.correct]}\n${q.explanation}"
            } else {
                feedbackView.text = "اوه! یک قلب کم شد ❤️\nپاسخ درست: ${q.options[q.correct]}\n${q.explanation}"
            }
        }
        updateScore()
        for (i in 0 until answers.childCount) answers.getChildAt(i).isEnabled = false
        nextButton.isEnabled = true
    }
    private fun restartGame() {
        score = 0; level = 1; coins = 0; answered = 0; correctInStage = 0; streak = 0; bossHealth = 2; playerHearts = 3; usedQuestions.clear()
        getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("stage", 1).putInt("coins", 0).apply()
        updateScore(); nextQuestion()
    }
    data class Question(val title: String, val options: List<String>, val correct: Int, val explanation: String, val difficulty: Int = 1)
}


/** Animated hand-drawn adventure scene. Sorena's personalized face will replace
 * the temporary hero design after the family photo is supplied. */
private class DinoSceneView(context: android.content.Context, initialBiome: String) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var tick = 0f
    private var biome: String = initialBiome
    private var bossMode = false
    private var impactFrames = 0
    private var impactSuccess = true
    private var victoryFrames = 0
    fun showImpact(success: Boolean) { impactSuccess = success; impactFrames = 9; invalidate() }
    fun showVictory() { victoryFrames = 42; invalidate() }
    fun setStage(value: String, boss: Boolean) {
        if (biome != value || bossMode != boss) { biome = value; bossMode = boss; invalidate() }
    }
    private fun color(value: Int) { p.color = value; p.style = Paint.Style.FILL }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        canvas.save()
        canvas.scale(w / 360f, h / 230f)
        val sky = when (biome) {
            "دره آتشفشان" -> Color.rgb(91,67,75)
            "غار بلورین" -> Color.rgb(40,65,91)
            "قله یخی" -> Color.rgb(151,205,218)
            "باتلاق مه‌آلود" -> Color.rgb(91,126,116)
            "بیابان استخوان‌ها" -> Color.rgb(222,174,111)
            "سرزمین رعد" -> Color.rgb(66,75,105)
            "قلمرو باستانی" -> Color.rgb(116,100,133)
            else -> Color.rgb(113,190,196)
        }
        color(sky); canvas.drawRoundRect(0f,0f,360f,230f,26f,26f,p)
        color(if (biome == "قله یخی" || biome == "غار بلورین") Color.rgb(224,244,255) else Color.rgb(247,205,105))
        canvas.drawCircle(300f,42f,23f,p)
        val ground = when (biome) {
            "دره آتشفشان" -> Color.rgb(107,62,54)
            "غار بلورین" -> Color.rgb(55,87,112)
            "قله یخی" -> Color.rgb(205,231,236)
            "باتلاق مه‌آلود" -> Color.rgb(67,103,78)
            "بیابان استخوان‌ها" -> Color.rgb(177,132,76)
            "سرزمین رعد" -> Color.rgb(61,76,82)
            else -> Color.rgb(64,126,91)
        }
        color(ground); canvas.drawOval(-35f,118f,230f,260f,p); canvas.drawOval(115f,130f,405f,265f,p)
        when (biome) {
            "دره آتشفشان" -> {
                color(Color.rgb(91,62,66)); val peak=android.graphics.Path().apply { moveTo(190f,150f); lineTo(270f,38f); lineTo(350f,150f); close() }; canvas.drawPath(peak,p)
                color(Color.rgb(255,112,55)); canvas.drawOval(254f,35f,286f,57f,p)
                color(Color.rgb(255,173,64)); canvas.drawCircle(270f,67f,5f,p)
            }
            "غار بلورین" -> {
                color(Color.rgb(104,190,220))
                for (i in 0..4) { val x=35f+i*68f; val crystal=android.graphics.Path().apply { moveTo(x-9f,125f); lineTo(x,65f-(i%2)*18f); lineTo(x+10f,125f); close() }; canvas.drawPath(crystal,p) }
            }
            "قله یخی" -> {
                color(Color.rgb(235,250,255)); val peak=android.graphics.Path().apply { moveTo(170f,145f); lineTo(245f,48f); lineTo(285f,95f); lineTo(320f,35f); lineTo(365f,145f); close() }; canvas.drawPath(peak,p)
            }
            "بیابان استخوان‌ها" -> {
                color(Color.rgb(239,218,174)); canvas.drawOval(35f,105f,88f,121f,p); canvas.drawOval(285f,112f,345f,128f,p)
            }
            else -> {
                color(Color.rgb(105,75,73)); val mountain=android.graphics.Path().apply { moveTo(210f,145f); lineTo(270f,45f); lineTo(330f,145f); close() }; canvas.drawPath(mountain,p)
                if (biome == "جنگل زمردی" || biome == "جزیره گمشده") {
                    color(Color.rgb(31,91,65))
                    for (i in 0..3) { val x=18f+i*92f; canvas.drawRect(x,92f,x+8f,145f,p); canvas.drawCircle(x+4f,88f,22f,p) }
                }
            }
        }
        if (biome == "باتلاق مه‌آلود") {
            color(Color.argb(65,230,245,220))
            for (i in 0..3) canvas.drawOval(i*92f-20f,75f,i*92f+95f,112f,p)
        }
        if (biome == "قله یخی" || biome == "غار بلورین") {
            color(Color.argb(180,255,255,255))
            for (i in 0..9) { val x=(i*37f+tick*13f)%350f; val y=(i*23f+tick*8f)%150f; canvas.drawCircle(x,y,1.8f,p) }
        }
        // animated dinosaur
        val bob = kotlin.math.sin(tick.toDouble()).toFloat()*5f
        val bossShake = if (impactFrames > 0 && impactSuccess) kotlin.math.sin(impactFrames.toDouble() * 2.4).toFloat() * 5f else 0f
        canvas.save(); canvas.translate(235f + bossShake, 130f+bob)
        if (bossMode) canvas.scale(1.42f, 1.42f)
        if (impactFrames > 0 && impactSuccess) canvas.scale(1f, 0.94f)
        color(if (bossMode) Color.rgb(153, 55, 48) else if (biome == "قله یخی") Color.rgb(104, 160, 183) else Color.rgb(49,117,67))
        canvas.drawOval(-42f,-30f,38f,25f,p)
        canvas.drawCircle(27f,-28f,19f,p); canvas.drawOval(27f,-17f,65f,-4f,p)
        color(Color.WHITE); canvas.drawCircle(34f,-33f,5f,p); color(Color.BLACK); canvas.drawCircle(36f,-33f,2f,p)
        if (bossMode) {
            color(Color.rgb(255, 205, 67))
            val crown = android.graphics.Path().apply { moveTo(5f,-51f); lineTo(9f,-65f); lineTo(20f,-55f); lineTo(29f,-70f); lineTo(38f,-54f); lineTo(47f,-64f); lineTo(48f,-48f); close() }
            canvas.drawPath(crown,p)
        }
        color(Color.rgb(36,88,54)); canvas.drawRoundRect(-27f,8f,-15f,43f,6f,6f,p); canvas.drawRoundRect(12f,8f,24f,43f,6f,6f,p)
        val tail=android.graphics.Path().apply { moveTo(-38f,-15f); lineTo(-68f,-30f); lineTo(-52f,0f); close() }; canvas.drawPath(tail,p)
        canvas.restore()
        // young explorer hero (temporary generic design)
        val run = kotlin.math.sin(tick.toDouble()*1.7).toFloat()*4f
        val jump = kotlin.math.max(0f, kotlin.math.sin(tick.toDouble()*0.72).toFloat()) * 17f
        canvas.save(); canvas.translate(95f, 145f+run-jump)
        color(Color.rgb(244,190,142)); canvas.drawCircle(0f,-48f,19f,p)
        color(Color.rgb(70,47,35)); canvas.drawArc(-19f,-68f,19f,-34f,180f,180f,true,p)
        color(Color.rgb(37,111,173)); canvas.drawRoundRect(-17f,-28f,17f,18f,9f,9f,p)
        // explorer backpack and bright adventure scarf
        color(Color.rgb(190,112,48)); canvas.drawRoundRect(-25f,-23f,-15f,7f,4f,4f,p)
        color(Color.rgb(245,174,52)); canvas.drawRoundRect(-14f,-23f,15f,-17f,3f,3f,p)
        // alternating legs create a clear running cycle
        val stride = kotlin.math.sin(tick.toDouble()*2.2).toFloat()*13f
        p.color=Color.rgb(35,55,72); p.style=Paint.Style.STROKE; p.strokeWidth=7f; p.strokeCap=Paint.Cap.ROUND
        canvas.drawLine(-7f,13f,-9f+stride,39f,p)
        canvas.drawLine(7f,13f,9f-stride,39f,p)
        p.color=Color.rgb(244,190,142); p.strokeWidth=6f
        canvas.drawLine(-15f,-17f,-25f+stride*0.45f,-2f,p)
        canvas.drawLine(15f,-17f,27f-stride*0.45f,-4f,p)
        p.style=Paint.Style.FILL; p.strokeCap=Paint.Cap.BUTT
        color(Color.rgb(28,38,48)); canvas.drawOval(-16f,35f+stride*0.18f,-4f,43f+stride*0.18f,p)
        canvas.drawOval(4f,35f-stride*0.18f,16f,43f-stride*0.18f,p)
        canvas.restore()
        // brief feedback burst: hit the dinosaur or shield the explorer
        if (impactFrames > 0) {
            val centerX = if (impactSuccess) 235f else 95f
            val centerY = if (impactSuccess) 125f else 100f
            val progress = (9 - impactFrames).toFloat()
            val radius = 10f + progress * 4f
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3.5f
            p.color = if (impactSuccess) Color.rgb(255,205,65) else Color.rgb(95,220,255)
            canvas.drawCircle(centerX, centerY, radius, p)
            for (i in 0..7) {
                val angle = i * (Math.PI / 4.0)
                val dx = kotlin.math.cos(angle).toFloat()
                val dy = kotlin.math.sin(angle).toFloat()
                canvas.drawLine(centerX + dx * (radius + 3f), centerY + dy * (radius + 3f),
                    centerX + dx * (radius + 11f), centerY + dy * (radius + 11f), p)
            }
            p.style = Paint.Style.FILL
            impactFrames--
        }
        // celebratory burst after a boss victory
        if (victoryFrames > 0) {
            val pulse = (42 - victoryFrames).toFloat()
            color(Color.rgb(255, 220, 80))
            for (i in 0..11) {
                val angle = i * (Math.PI / 6.0)
                val radius = 18f + pulse * 1.8f
                val x = 95f + kotlin.math.cos(angle).toFloat() * radius
                val y = 93f + kotlin.math.sin(angle).toFloat() * radius
                canvas.drawCircle(x, y, 2.5f + (victoryFrames % 3), p)
            }
            p.color = Color.WHITE
            p.textSize = 17f
            p.typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
            canvas.drawText("پیروزی سورنا!", 55f, 55f, p)
            victoryFrames--
        }
        // floating stars
        color(Color.rgb(255,244,170))
        for (i in 0..3) { val x=35f+i*78f; val y=25f+(kotlin.math.sin(tick.toDouble()+i).toFloat()*5f); canvas.drawCircle(x,y,3.5f,p) }
        p.color=Color.WHITE; p.textSize=13f; p.typeface=Typeface.create("sans-serif-bold",Typeface.BOLD)
        canvas.drawText("ماجراجویی سورنا",14f,213f,p)
        canvas.restore()
        tick += 0.12f
        postInvalidateDelayed(40)
    }
}
