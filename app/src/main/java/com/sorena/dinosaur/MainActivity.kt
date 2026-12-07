package com.sorena.dinosaur

import ir.am3n.persian.tts.PersianTextToSpeech
import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.HapticFeedbackConstants
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.view.MotionEvent
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.SeekBar
import android.widget.Switch

class MainActivity : Activity() {
    private var score = 0
    private var level = 1
    private var answered = 0
    private var highScore = 0
    private var coins = 0
    private var correctInStage = 0
    private var streak = 0
    private var bossHealth = 2
    private var bossDefeats = 0
    private var playerHearts = 3
    private var toneGenerator: ToneGenerator? = null
    private var soundEnabled = true
    private var soundVolume = 65
    private var textToSpeech: PersianTextToSpeech? = null
    private var speechReady = false
    private lateinit var readQuestionButton: Button
    private val usedQuestions = mutableSetOf<Int>()
    private val seenQuestions = mutableSetOf<Int>()
    private lateinit var scoreView: TextView
    private lateinit var highScoreView: TextView
    private lateinit var stageView: TextView
    private lateinit var challengeProgressView: TextView
    private lateinit var bossView: TextView
    private lateinit var healthView: TextView
    private lateinit var collectionView: TextView
    private lateinit var medalsView: TextView
    private lateinit var wrongNotebookButton: Button
    private val wrongQuestions = linkedSetOf<String>()
    private val ownedDinosaurs = mutableSetOf("سبز جنگلی")
    private val earnedMedals = mutableSetOf<String>()
    private var selectedDinosaur = "سبز جنگلی"
    private lateinit var sceneView: DinoSceneView
    private lateinit var questionView: TextView
    private lateinit var feedbackView: TextView
    private lateinit var answers: LinearLayout
    private lateinit var nextButton: Button
    private var current: Question? = null
    private val questions = (listOf(
        // فارسی پایه اول: شناخت صدا و حرف
        Question("کدام کلمه با صدای «آ» شروع می‌شود؟", listOf("آب", "نان", "سیب"), 0, "آب با صدای آ شروع می‌شود."),
        Question("کدام کلمه با حرف «م» شروع می‌شود؟", listOf("ماه", "سیب", "نان"), 0, "ماه با حرف م شروع می‌شود."),
        Question("کدام کلمه با حرف «س» شروع می‌شود؟", listOf("درخت", "سیب", "باران"), 1, "سیب با حرف س شروع می‌شود."),
        Question("کدام کلمه با صدای «ب» شروع می‌شود؟", listOf("بابا", "مادر", "آب"), 0, "بابا با صدای ب شروع می‌شود."),
        Question("آخر کدام کلمه صدای «ر» شنیده می‌شود؟", listOf("مادر", "نان", "ماه"), 0, "در پایان کلمه مادر صدای ر شنیده می‌شود."),
        Question("کدام دو کلمه با یک صدا شروع می‌شوند؟", listOf("سیب و سبد", "ماه و نان", "آب و توپ"), 0, "سیب و سبد هر دو با صدای س شروع می‌شوند."),
        Question("کدام کلمه سه بخش دارد؟", listOf("مدرسه", "آب", "نان"), 0, "مدرسه را می‌توان به سه بخش مَد / رَ / سِ خواند."),
        Question("کدام کلمه دو بخش دارد؟", listOf("بابا", "آب", "گل"), 0, "بابا دو بخش دارد: با / با."),
        Question("کدام کلمه با «نا» شروع می‌شود؟", listOf("نان", "ماه", "سیب"), 0, "نان با بخش «نا» شروع می‌شود."),
        Question("کدام حرف در آغاز کلمه «گُل» می‌آید؟", listOf("گ", "م", "س"), 0, "گل با حرف گ شروع می‌شود."),

        // فارسی پایه اول: ساخت واژه و معنی
        Question("از کنار هم گذاشتن «آ» و «ب» چه کلمه‌ای ساخته می‌شود؟", listOf("آب", "بابا", "باد"), 0, "آ و ب کنار هم کلمه آب را می‌سازند."),
        Question("کدام کلمه نام یک جانور است؟", listOf("گربه", "مداد", "پنجره"), 0, "گربه نام یک جانور است."),
        Question("کدام کلمه نام یک خوراکی است؟", listOf("نان", "دویدن", "آبی"), 0, "نان یک خوراکی است."),
        Question("کدام کلمه نام یک وسیله مدرسه است؟", listOf("مداد", "باران", "خواب"), 0, "مداد وسیله‌ای برای نوشتن است."),
        Question("مخالف «بزرگ» کدام است؟", listOf("کوچک", "بلند", "زیبا"), 0, "مخالف بزرگ، کوچک است."),
        Question("مخالف «شب» کدام است؟", listOf("روز", "ماه", "تاریک"), 0, "مخالف شب، روز است."),
        Question("کدام کلمه رنگ را نشان می‌دهد؟", listOf("قرمز", "دویدن", "مدرسه"), 0, "قرمز نام یک رنگ است."),
        Question("کدام کلمه نام یک میوه است؟", listOf("سیب", "دفتر", "کفش"), 0, "سیب یک میوه است."),
        Question("جای خالی را پر کن: خورشید در ... می‌تابد.", listOf("آسمان", "کفش", "مداد"), 0, "خورشید در آسمان می‌تابد."),
        Question("کدام واژه معنی «خوشحال» می‌دهد؟", listOf("شاد", "غمگین", "خسته"), 0, "شاد هم‌معنی خوشحال است."),

        // فارسی پایه اول: جمله‌سازی، خواندن و نشانه‌ها
        Question("کدام گزینه یک جمله کامل است؟", listOf("توپ قرمز", "سارا آب خورد.", "کتاب بزرگ"), 1, "سارا آب خورد یک جمله کامل است."),
        Question("جای خالی را پر کن: پرنده ... می‌کند.", listOf("پرواز", "مداد", "آبی"), 0, "می‌گوییم پرنده پرواز می‌کند."),
        Question("کدام جمله درباره باران درست است؟", listOf("باران از آسمان می‌بارد.", "باران می‌دود.", "باران غذا می‌خورد."), 0, "باران از آسمان می‌بارد."),
        Question("در جمله «علی توپ دارد» نام چه کسی آمده است؟", listOf("علی", "توپ", "دارد"), 0, "نام شخص در این جمله علی است."),
        Question("در جمله «مینا می‌خندد» چه کاری انجام می‌شود؟", listOf("می‌خندد", "مینا", "مداد"), 0, "کاری که انجام می‌شود خندیدن است."),
        Question("کدام جمله پرسش است؟", listOf("من به خانه رفتم.", "تو چند سال داری؟", "هوا آفتابی است."), 1, "جمله‌ای که سؤال می‌پرسد با علامت سؤال تمام می‌شود."),
        Question("در پایان جمله «حالت خوب است؟» چه نشانه‌ای می‌آید؟", listOf("؟", ".", "،"), 0, "پایان جمله پرسشی علامت سؤال دارد."),
        Question("در پایان جمله «من کتاب دارم.» چه نشانه‌ای آمده است؟", listOf("نقطه", "علامت سؤال", "ویرگول"), 0, "جمله خبری با نقطه تمام شده است."),
        Question("کدام واژه درست نوشته شده است؟", listOf("مدرسه", "مدرثه", "مذر‌سه"), 0, "شکل درست نوشتن این واژه مدرسه است."),
        Question("اگر نوشته باشد «بابا نان داد»، چه کسی نان داد؟", listOf("بابا", "نان", "هیچ‌کس"), 0, "در جمله گفته شده بابا نان داد."),

        // فارسی پایه اول: تمرین‌های بیشتر برای خواندن و نوشتن
        Question("کدام کلمه با حرف «د» شروع می‌شود؟", listOf("درخت", "سیب", "نان"), 0, "درخت با حرف د شروع می‌شود."),
        Question("کدام کلمه با حرف «خ» شروع می‌شود؟", listOf("خانه", "مداد", "آب"), 0, "خانه با حرف خ شروع می‌شود."),
        Question("کدام کلمه با حرف «پ» شروع می‌شود؟", listOf("پرنده", "گربه", "باران"), 0, "پرنده با حرف پ شروع می‌شود."),
        Question("کدام کلمه با حرف «ک» شروع می‌شود؟", listOf("کتاب", "سیب", "ماه"), 0, "کتاب با حرف ک شروع می‌شود."),
        Question("کدام کلمه با حرف «ن» شروع می‌شود؟", listOf("نان", "آب", "در"), 0, "نان با حرف ن شروع می‌شود."),
        Question("کدام کلمه با صدای «م» تمام می‌شود؟", listOf("بام", "سیب", "گل"), 0, "واژه بام با صدای م تمام می‌شود."),
        Question("کدام کلمه با صدای «ن» تمام می‌شود؟", listOf("نان", "ماه", "دست"), 0, "واژه نان با صدای ن تمام می‌شود."),
        Question("کدام دو کلمه هم‌آغاز هستند؟", listOf("باران و باد", "سیب و ماه", "نان و گل"), 0, "باران و باد هر دو با ب آغاز می‌شوند."),
        Question("کدام دو کلمه با یک حرف آغاز می‌شوند؟", listOf("کتاب و کفش", "آب و نان", "ماه و سیب"), 0, "کتاب و کفش با ک آغاز می‌شوند."),
        Question("کدام واژه از دو بخش «ما» و «در» ساخته شده است؟", listOf("مادر", "مداد", "باران"), 0, "ما و در کنار هم واژه مادر را می‌سازند."),
        Question("کدام کلمه نام یک عضو بدن است؟", listOf("دست", "دفتر", "درخت"), 0, "دست یکی از اعضای بدن است."),
        Question("کدام کلمه نام یک جای زندگی است؟", listOf("خانه", "سیب", "مداد"), 0, "خانه جای زندگی است."),
        Question("کدام واژه نام یک فصل است؟", listOf("بهار", "کتاب", "آب"), 0, "بهار نام یکی از فصل‌های سال است."),
        Question("کدام واژه نام یک وسیله نقلیه است؟", listOf("اتوبوس", "درخت", "باران"), 0, "اتوبوس وسیله نقلیه است."),
        Question("هم‌معنی «زیبا» کدام است؟", listOf("قشنگ", "زشت", "دور"), 0, "قشنگ هم‌معنی زیباست."),
        Question("مخالف «گرم» کدام است؟", listOf("سرد", "داغ", "روشن"), 0, "مخالف گرم، سرد است."),
        Question("مخالف «بالا» کدام است؟", listOf("پایین", "بلند", "بزرگ"), 0, "مخالف بالا، پایین است."),
        Question("کدام واژه نشان‌دهنده یک کار است؟", listOf("دویدن", "مداد", "آبی"), 0, "دویدن نام یک کار است."),
        Question("جای خالی را پر کن: ماهی در آب ... .", listOf("شنا می‌کند", "پرواز می‌کند", "می‌خواند"), 0, "ماهی در آب شنا می‌کند."),
        Question("جای خالی را پر کن: ما با چشم ... .", listOf("می‌بینیم", "می‌شنویم", "می‌چشیم"), 0, "با چشم می‌بینیم."),
        Question("کدام جمله درست است؟", listOf("من کتاب می‌خوانم.", "کتاب من می‌خواند.", "می‌خوانم کتاب من."), 0, "من کتاب می‌خوانم جمله‌ای درست و کامل است."),
        Question("کدام جمله درباره گنجشک درست است؟", listOf("گنجشک پرواز می‌کند.", "گنجشک شناور است.", "گنجشک کتاب است."), 0, "گنجشک پرواز می‌کند."),
        Question("در جمله «بابا به خانه آمد» چه کسی آمد؟", listOf("بابا", "خانه", "آمد"), 0, "بابا به خانه آمد."),
        Question("در جمله «سارا سیب خورد» سارا چه خورد؟", listOf("سیب", "نان", "آب"), 0, "سارا سیب خورد."),
        Question("کدام جمله با نقطه تمام می‌شود؟", listOf("من بازی می‌کنم.", "کجا می‌روی؟", "آفرین!"), 0, "جمله خبری با نقطه تمام می‌شود."),
        Question("کدام جمله علامت تعجب دارد؟", listOf("چه گل زیبایی!", "تو کجا هستی؟", "من آمدم."), 0, "برای نشان دادن شگفتی می‌توانیم از علامت تعجب استفاده کنیم."),
        Question("برای پرسیدن نام یک نفر کدام جمله درست است؟", listOf("نام تو چیست؟", "من نام دارم.", "نام من سارا است."), 0, "«نام تو چیست؟» یک پرسش است."),
        Question("کدام واژه درست نوشته شده است؟", listOf("خواهر", "خاهر", "خاهَر"), 0, "شکل درست نوشتن این واژه خواهر است."),
        Question("کدام واژه با «با» شروع می‌شود؟", listOf("باران", "کتاب", "مداد"), 0, "باران با بخش «با» شروع می‌شود."),
        Question("اگر بگوییم «هوا سرد است»، درباره چه چیزی حرف می‌زنیم؟", listOf("هوا", "مداد", "بازی"), 0, "این جمله درباره هواست."),

        // ریاضی پایه اول: ۱۰ تمرین برای مرور مهارت‌های عددی
        Question("۲ + ۳ چند می‌شود؟", listOf("۴", "۵", "۶"), 1, "دو به‌علاوه سه می‌شود پنج.", topic = "ریاضی"),
        Question("۷ - ۲ چند می‌شود؟", listOf("۴", "۵", "۶"), 1, "هفت منهای دو می‌شود پنج.", topic = "ریاضی"),
        Question("بعد از عدد ۹ چه عددی می‌آید؟", listOf("۸", "۱۰", "۱۱"), 1, "بعد از نه، ده می‌آید.", topic = "ریاضی"),
        Question("کدام عدد بزرگ‌تر است؟", listOf("۳", "۸", "۵"), 1, "هشت از سه و پنج بزرگ‌تر است.", topic = "ریاضی"),
        Question("۵ + ۴ چند می‌شود؟", listOf("۸", "۹", "۱۰"), 1, "پنج به‌علاوه چهار می‌شود نه.", topic = "ریاضی"),
        Question("۱۰ - ۳ چند می‌شود؟", listOf("۶", "۷", "۸"), 1, "ده منهای سه می‌شود هفت.", topic = "ریاضی"),
        Question("کدام عدد بین ۱۴ و ۱۶ است؟", listOf("۱۳", "۱۵", "۱۷"), 1, "پانزده بین چهارده و شانزده است.", topic = "ریاضی"),
        Question("اگر ۳ سیب داشته باشی و ۲ سیب دیگر بگیری، چند سیب داری؟", listOf("۴", "۵", "۶"), 1, "سه به‌علاوه دو می‌شود پنج.", topic = "ریاضی"),
        Question("عدد قبل از ۱۲ کدام است؟", listOf("۱۰", "۱۱", "۱۳"), 1, "یازده پیش از دوازده می‌آید.", topic = "ریاضی"),
        Question("۴ + ۴ چند می‌شود؟", listOf("۶", "۷", "۸"), 2, "چهار به‌علاوه چهار می‌شود هشت.", topic = "ریاضی")
    ) + QuestionBank.build()).distinctBy { it.title }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("sorena_game", MODE_PRIVATE)
        score = prefs.getInt("score", 0)
        highScore = prefs.getInt("high_score", 0)
        coins = prefs.getInt("coins", 0)
        level = prefs.getInt("stage", 1)
        streak = prefs.getInt("streak", 0)
        playerHearts = prefs.getInt("hearts", 3).coerceIn(1, 3)
        bossHealth = prefs.getInt("boss_health", 2).coerceIn(0, 2)
        bossDefeats = prefs.getInt("boss_defeats", 0).coerceAtLeast(0)
        answered = prefs.getInt("answered", 0)
        correctInStage = prefs.getInt("correct_in_stage", 0)
        prefs.getStringSet("owned_dinosaurs", setOf("سبز جنگلی"))?.let { ownedDinosaurs.addAll(it) }
        prefs.getStringSet("earned_medals", emptySet())?.let { earnedMedals.addAll(it) }
        prefs.getStringSet("wrong_questions", emptySet())?.let { wrongQuestions.addAll(it) }
        if (bossDefeats == 0) earnedMedals.remove("شکارچی رئیس‌ها")
        selectedDinosaur = prefs.getString("selected_dinosaur", "سبز جنگلی") ?: "سبز جنگلی"
        if (selectedDinosaur !in ownedDinosaurs) selectedDinosaur = "سبز جنگلی"
        val questionBankVersion = prefs.getInt("question_bank_version", 0)
        if (questionBankVersion != 1) {
            usedQuestions.clear()
            seenQuestions.clear()
            prefs.edit().putInt("question_bank_version", 1).remove("used_questions").remove("seen_questions").apply()
        } else {
            prefs.getStringSet("used_questions", emptySet())?.forEach { value ->
                value.toIntOrNull()?.takeIf { it in questions.indices }?.let { usedQuestions.add(it) }
            }
            prefs.getStringSet("seen_questions", emptySet())?.forEach { value ->
                value.toIntOrNull()?.takeIf { it in questions.indices }?.let { seenQuestions.add(it) }
            }
        }
        soundEnabled = prefs.getBoolean("sound_enabled", true)
        soundVolume = prefs.getInt("sound_volume", 65).coerceIn(0, 100)
        refreshToneGenerator()
        window.statusBarColor = Color.rgb(16, 45, 37)
        window.navigationBarColor = Color.rgb(16, 45, 37)
        buildScreen()
        initPersianSpeech()
    }
    private fun initPersianSpeech() {
        if (::readQuestionButton.isInitialized) {
            readQuestionButton.text = "⏳ آماده‌سازی صدای فارسی..."
            readQuestionButton.isEnabled = false
        }
        textToSpeech = PersianTextToSpeech(this) { status ->
            runOnUiThread {
                speechReady = status == PersianTextToSpeech.SUCCESS
                if (speechReady) textToSpeech?.setSpeechRate(0.82f)
                if (::readQuestionButton.isInitialized) {
                    readQuestionButton.text = if (speechReady) "🔊 خواندن سؤال با صدای فارسی" else "⚠️ آماده‌سازی صدای فارسی ناموفق بود"
                    readQuestionButton.isEnabled = speechReady
                }
                if (!speechReady && ::feedbackView.isInitialized) {
                    feedbackView.text = "صدای فارسی داخلی آماده نشد. بازی را یک‌بار ببند و دوباره باز کن."
                }
            }
        }
    }
    private fun speakCurrentQuestion() {
        val q = current ?: return
        if (!speechReady) {
            feedbackView.text = "صدای فارسی هنوز در حال آماده‌سازی است؛ چند لحظه دیگر دوباره امتحان کن."
            return
        }
        val labels = listOf("گزینه یک", "گزینه دو", "گزینه سه", "گزینه چهار")
        val spoken = buildString {
            append(q.title)
            q.options.forEachIndexed { index, option ->
                append(". ")
                append(labels.getOrElse(index) { "گزینه بعدی" })
                append(": ")
                append(option)
            }
        }
        val params = android.os.Bundle().apply {
            putInt(android.speech.tts.TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            putFloat(android.speech.tts.TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        textToSpeech?.speak(spoken, PersianTextToSpeech.QUEUE_FLUSH, params, "sorena-question")
    }
    private fun makeText(value: String, size: Float, color: Int = Color.rgb(235, 244, 232)) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER
            setPadding(14, 9, 14, 9)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
    private fun makePanel(bg: Int = Color.rgb(24, 49, 44)) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
        setPadding(16, 15, 16, 15)
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(bg); cornerRadius = 22f * resources.displayMetrics.density
            setStroke((resources.displayMetrics.density).toInt().coerceAtLeast(1), Color.rgb(49, 83, 69))
        }
        elevation = 5f * resources.displayMetrics.density
    }
    private fun styleGameButton(button: Button, fill: Int, ink: Int = Color.WHITE) {
        button.apply {
            isAllCaps = false; textSize = 16f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(ink)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(fill); cornerRadius = 16f * resources.displayMetrics.density
                setStroke((resources.displayMetrics.density).toInt().coerceAtLeast(1), Color.argb(90,255,255,255))
            }
            setPadding(18,12,18,12); minHeight = (54 * resources.displayMetrics.density).toInt()
            elevation = 3f * resources.displayMetrics.density
        }
    }
    private fun gap(parent: LinearLayout, dp: Int = 14) {
        parent.addView(View(this), LinearLayout.LayoutParams(1,(dp * resources.displayMetrics.density).toInt()))
    }
    private fun buildScreen() {
        val d = resources.displayMetrics.density
        window.statusBarColor = Color.rgb(7, 19, 28)
        window.navigationBarColor = Color.rgb(7, 19, 28)
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(7, 19, 28))
            clipToPadding = false
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding((18*d).toInt(), (22*d).toInt(), (18*d).toInt(), (30*d).toInt())
        }
        scroll.addView(root)
        setContentView(scroll)

        val banner = makePanel(Color.rgb(15, 42, 52))
        banner.background = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(14, 54, 65), Color.rgb(22, 38, 48), Color.rgb(40, 45, 37))
        ).apply {
            cornerRadius = 28f*d
            setStroke((1*d).toInt().coerceAtLeast(1), Color.rgb(91, 145, 130))
        }
        root.addView(banner, LinearLayout.LayoutParams(-1, -2))
        banner.addView(makeText("دنیای گمشده", 15f, Color.rgb(131, 224, 204)))
        banner.addView(makeText("ماجراجویی سورنا", 30f, Color.rgb(255, 211, 105)))
        banner.addView(makeText("قهرمان کوچک، مأموریت‌های بزرگ!", 16f, Color.rgb(226, 239, 220)))
        sceneView = DinoSceneView(this, StageCatalog.get(level).biome, selectedDinosaur)
        banner.addView(sceneView, LinearLayout.LayoutParams(-1, (245*d).toInt()))
        // Illustrated animated camp vignette: tents, ancient trees, mountains and a flickering fire.
        val campArt = object : View(this) {
            private val brush = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            private var phase = 0f
            override fun onDraw(canvas: android.graphics.Canvas) {
                super.onDraw(canvas)
                val w = width.toFloat(); val h = height.toFloat()
                canvas.save(); canvas.scale(w/340f,h/112f)
                brush.style = android.graphics.Paint.Style.FILL
                brush.color = Color.rgb(20,48,53); canvas.drawRoundRect(0f,0f,340f,112f,18f,18f,brush)
                // moonlit mountain silhouettes
                brush.color = Color.rgb(47,83,91)
                val ridge = android.graphics.Path().apply {
                    moveTo(0f,70f); lineTo(43f,22f); lineTo(72f,54f); lineTo(112f,13f)
                    lineTo(157f,66f); lineTo(208f,25f); lineTo(260f,68f); lineTo(303f,31f)
                    lineTo(340f,67f); lineTo(340f,112f); lineTo(0f,112f); close()
                }
                canvas.drawPath(ridge,brush)
                brush.color = Color.rgb(32,66,65)
                canvas.drawRect(0f,75f,340f,112f,brush)
                // pine silhouettes on both sides
                for (x in listOf(17f,40f,288f,318f)) {
                    brush.color = Color.rgb(18,55,47)
                    canvas.drawRect(x-2f,58f,x+2f,96f,brush)
                    for (j in 0..2) {
                        val tree=android.graphics.Path().apply {
                            moveTo(x,24f+j*17f); lineTo(x-13f,59f+j*12f); lineTo(x+13f,59f+j*12f); close()
                        }
                        canvas.drawPath(tree,brush)
                    }
                }
                // explorer tent with warm entrance
                brush.color = Color.rgb(174,112,62)
                val tent=android.graphics.Path().apply {
                    moveTo(82f,92f); lineTo(126f,37f); lineTo(171f,92f); close()
                }
                canvas.drawPath(tent,brush)
                brush.color = Color.rgb(222,167,94)
                val flap=android.graphics.Path().apply {
                    moveTo(126f,39f); lineTo(126f,92f); lineTo(151f,92f); close()
                }
                canvas.drawPath(flap,brush)
                brush.color = Color.rgb(48,55,43); canvas.drawOval(118f,72f,139f,94f,brush)
                // campfire stones and flickering flame
                brush.color = Color.rgb(105,111,101)
                for (x in listOf(204f,214f,226f,237f,247f)) canvas.drawCircle(x,96f,4f,brush)
                val flicker = kotlin.math.sin(phase.toDouble()*2.2).toFloat()*4f
                brush.color = Color.rgb(255,142,51)
                val flame=android.graphics.Path().apply {
                    moveTo(221f,94f); quadTo(207f,76f-flicker,222f,60f-flicker)
                    quadTo(237f,76f+flicker,229f,94f); close()
                }
                canvas.drawPath(flame,brush)
                brush.color = Color.rgb(255,222,111)
                val core=android.graphics.Path().apply {
                    moveTo(223f,93f); quadTo(217f,80f-flicker*0.5f,226f,72f)
                    quadTo(232f,84f,226f,93f); close()
                }
                canvas.drawPath(core,brush)
                // soft fire glow
                brush.color = Color.argb(28,255,164,72)
                canvas.drawCircle(225f,82f,28f+flicker,brush)
                // small supply crate and trail markers
                brush.color = Color.rgb(128,91,55); canvas.drawRoundRect(264f,82f,282f,101f,3f,3f,brush)
                brush.color = Color.rgb(210,172,111); canvas.drawLine(273f,83f,273f,100f,brush)
                canvas.restore()
                phase += 0.13f
                postInvalidateDelayed(65)
            }
        }
        banner.addView(campArt, LinearLayout.LayoutParams(-1, (112*d).toInt()))
        banner.addView(makeText("🦖 سفر در سرزمین دایناسورها آغاز می‌شود 🦕", 15f, Color.rgb(255, 220, 145)))
        gap(root, 18)

        val progress = makePanel(Color.rgb(20, 42, 51))
        root.addView(progress, LinearLayout.LayoutParams(-1, -2))
        progress.orientation = LinearLayout.HORIZONTAL
        progress.gravity = Gravity.CENTER
        val stageInfo = makeText("مرحله $level", 18f, Color.rgb(255, 213, 112))
        val coinInfo = makeText("🪙 $coins سکه", 16f, Color.rgb(255, 229, 151))
        val heartInfo = makeText("❤️ $playerHearts جان", 16f, Color.rgb(255, 160, 160))
        progress.addView(stageInfo, LinearLayout.LayoutParams(0, -2, 1f))
        progress.addView(coinInfo, LinearLayout.LayoutParams(0, -2, 1f))
        progress.addView(heartInfo, LinearLayout.LayoutParams(0, -2, 1f))

        // Illustrated expedition map: ten distinct biomes with unlocked, active and locked states.
        val worldIndex = ((level - 1) / 10).coerceIn(0, 9)
        val stageInWorld = ((level - 1) % 10) + 1
        val persianDigits = "۰۱۲۳۴۵۶۷۸۹"
        fun faNumber(value: Int) = value.toString().map { persianDigits[it.digitToInt()] }.joinToString("")
        val worldNames = listOf(
            "جنگل زمردی", "دره آتشفشان", "غار بلورین", "دشت فسیل‌ها", "جزیره گمشده",
            "قله یخی", "باتلاق مه‌آلود", "بیابان استخوان‌ها", "سرزمین رعد", "قلمرو باستانی"
        )
        val worldIcons = listOf("🌲","🌋","💎","🦴","🏝️","❄️","🐊","🏜️","⚡","🏛️")
        val worldColors = listOf(
            Color.rgb(76,166,119), Color.rgb(220,105,62), Color.rgb(105,174,208),
            Color.rgb(190,153,103), Color.rgb(70,174,166), Color.rgb(115,190,224),
            Color.rgb(94,159,130), Color.rgb(207,155,83), Color.rgb(130,132,215),
            Color.rgb(197,164,92)
        )
        val routePanel = makePanel(Color.rgb(13, 35, 48))
        routePanel.background = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(10, 34, 49), Color.rgb(24, 49, 56), Color.rgb(44, 43, 35))
        ).apply {
            cornerRadius = 23f*d
            setStroke((1*d).toInt().coerceAtLeast(1), Color.rgb(82, 145, 147))
        }
        root.addView(routePanel, LinearLayout.LayoutParams(-1, -2))
        routePanel.addView(makeText("🗺️ نقشه بزرگ سفر سورنا", 20f, Color.rgb(139, 226, 232)))
        routePanel.addView(makeText(
            "جهان ${faNumber(worldIndex + 1)} از ۱۰  •  مرحله ${faNumber(level)}",
            14f, Color.rgb(230, 238, 216)
        ))
        val currentBiome = worldNames[worldIndex]
        routePanel.addView(makeText("📍 مقصد فعلی: $currentBiome", 13f, worldColors[worldIndex]))
        val worldScroll = android.widget.HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val worldTrack = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding((5*d).toInt(), (12*d).toInt(), (5*d).toInt(), (12*d).toInt())
        }
        for (i in worldNames.indices) {
            val completed = i < worldIndex
            val current = i == worldIndex
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding((7*d).toInt(), (10*d).toInt(), (7*d).toInt(), (9*d).toInt())
                background = android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                    if (completed) intArrayOf(Color.rgb(28,78,66), Color.rgb(34,58,56))
                    else if (current) intArrayOf(Color.rgb(91,75,39), Color.rgb(54,58,43))
                    else intArrayOf(Color.rgb(27,42,49), Color.rgb(20,33,42))
                ).apply {
                    cornerRadius = 16f*d
                    setStroke(((if (current) 2.5f else 1f)*d).toInt(),
                        if (current) Color.rgb(255,215,112)
                        else if (completed) Color.rgb(103,201,151)
                        else Color.rgb(66,91,99))
                }
            }
            card.addView(makeText(
                if (completed) "🏆" else if (current) worldIcons[i] else "🔒",
                24f, if (completed) Color.rgb(255,219,127) else Color.WHITE
            ))
            card.addView(makeText("جهان ${faNumber(i+1)}", 10f,
                if (current) Color.rgb(255,220,130) else Color.rgb(191,211,205)))
            card.addView(makeText(worldNames[i], 11f,
                if (completed || current) Color.WHITE else Color.rgb(139,157,160)))
            card.addView(makeText(
                if (completed) "فتح‌شده" else if (current) "در حال کاوش" else "قفل",
                9f, if (completed) Color.rgb(130,224,164)
                else if (current) Color.rgb(255,211,111) else Color.rgb(135,151,154)
            ))
            worldTrack.addView(card, LinearLayout.LayoutParams((106*d).toInt(), (112*d).toInt()).apply {
                marginStart = (4*d).toInt()
                marginEnd = (4*d).toInt()
            })
            if (i < worldNames.lastIndex) {
                val connector = View(this).apply {
                    setBackgroundColor(if (i < worldIndex) Color.rgb(103,201,151) else Color.rgb(65,91,98))
                }
                worldTrack.addView(connector, LinearLayout.LayoutParams((12*d).toInt(), (3*d).toInt()))
            }
        }
        worldScroll.addView(worldTrack)
        routePanel.addView(worldScroll, LinearLayout.LayoutParams(-1, (132*d).toInt()))
        val progressLabel = makeText(
            "پیشرفت این سرزمین: ${faNumber(stageInWorld * 10)}٪  •  رئیس در پایان مرحله دهم",
            12f, Color.rgb(255,214,133)
        )
        routePanel.addView(progressLabel)
        val worldProgress = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            this.progress = stageInWorld * 10
            progressTintList = android.content.res.ColorStateList.valueOf(worldColors[worldIndex])
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(54,75,78))
        }
        routePanel.addView(worldProgress, LinearLayout.LayoutParams(-1, (9*d).toInt()).apply {
            topMargin = (5*d).toInt()
            bottomMargin = (4*d).toInt()
        })
        routePanel.addView(makeText(
            "هر ۱۰ مرحله، یک رئیس تازه؛ با شکست او، مسیر سرزمین بعدی باز می‌شود!",
            12f, Color.rgb(208,224,211)
        ))
        gap(root, 18)

        val start = Button(this).apply {
            text = "⚔️  ادامه ماجراجویی"
            setOnClickListener {
                buildGameScreen()
                updateScore()
                nextQuestion()
            }
        }
        styleGameButton(start, Color.rgb(255, 190, 73), Color.rgb(34, 39, 31))
        start.textSize = 20f
        root.addView(start, LinearLayout.LayoutParams(-1, (66*d).toInt()))
        gap(root, 12)

        val menu = makePanel(Color.rgb(18, 35, 45))
        root.addView(menu, LinearLayout.LayoutParams(-1, -2))
        menu.addView(makeText("اردوگاه سورنا", 20f, Color.rgb(132, 213, 239)))
        val shop = Button(this).apply {
            text = "🦕  گاراژ دایناسورها"
            setOnClickListener { showDinosaurShop() }
        }
        styleGameButton(shop, Color.rgb(54, 119, 111))
        menu.addView(shop, LinearLayout.LayoutParams(-1, -2))
        gap(menu, 9)
        val medals = Button(this).apply {
            text = "🏅  گنجینه افتخارات"
            setOnClickListener { showMedals() }
        }
        styleGameButton(medals, Color.rgb(121, 92, 54))
        menu.addView(medals, LinearLayout.LayoutParams(-1, -2))
        gap(menu, 9)
        val review = Button(this).apply {
            text = "📘  دفتر مرور اشتباه‌ها (" + wrongQuestions.size + ")"
            setOnClickListener { showWrongNotebook() }
        }
        styleGameButton(review, Color.rgb(61, 111, 139))
        menu.addView(review, LinearLayout.LayoutParams(-1, -2))
        gap(menu, 9)
        val care = Button(this).apply {
            text = "🦕  اردوگاه مراقبت از دایناسورها"
            setOnClickListener { showDinosaurCareGame() }
        }
        styleGameButton(care, Color.rgb(74, 126, 91))
        menu.addView(care, LinearLayout.LayoutParams(-1, -2))
        gap(menu, 9)
        val settings = Button(this).apply {
            text = "⚙️  تنظیمات صدا"
            setOnClickListener { showSoundSettings() }
        }
        styleGameButton(settings, Color.rgb(76, 91, 112))
        menu.addView(settings, LinearLayout.LayoutParams(-1, -2))
        gap(root, 14)
        root.addView(makeText("📚 فارسی پایه اول  •  🔢 ریاضی  •  👑 نبرد رئیس‌ها", 14f, Color.rgb(172, 201, 194)))
        root.addView(makeText("بیش از ۱۰۰ مرحله برای کشف، یادگیری و پیروزی", 13f, Color.rgb(124, 160, 151)))
    }

    private fun buildGameScreen() {
        val d = resources.displayMetrics.density
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(10,25,24)); clipToPadding = false }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            setPadding((16*d).toInt(),(18*d).toInt(),(16*d).toInt(),(28*d).toInt())
        }
        scroll.addView(root); setContentView(scroll)

        val backHome = Button(this).apply {
            text = "‹  بازگشت به اردوگاه"
            setOnClickListener { buildScreen() }
        }
        styleGameButton(backHome, Color.rgb(48, 77, 78))
        root.addView(backHome, LinearLayout.LayoutParams(-1, -2))
        gap(root, 10)

        val hero = makePanel(Color.rgb(18,43,38))
        root.addView(hero, LinearLayout.LayoutParams(-1,-2))
        hero.addView(makeText("ماجراجویی سورنا",29f,Color.rgb(255,205,91)))
        hero.addView(makeText("قهرمان دره دایناسورها",16f,Color.rgb(190,218,196)))
        sceneView = DinoSceneView(this, StageCatalog.get(level).biome, selectedDinosaur)
        hero.addView(sceneView, LinearLayout.LayoutParams(-1,(280*d).toInt()))
        hero.addView(makeText("🦖 بیش از ۱۰۰ مرحله برای کشف و یادگیری 🦕",15f,Color.rgb(255,220,133)))
        gap(root)

        val stats = makePanel()
        root.addView(stats,LinearLayout.LayoutParams(-1,-2))
        stats.addView(makeText("🏕️ وضعیت ماجراجو",19f,Color.rgb(255,205,91)))
        scoreView=makeText("",18f,Color.WHITE); stats.addView(scoreView)
        highScoreView=makeText("",15f,Color.rgb(190,218,196)); stats.addView(highScoreView)
        stageView=makeText("",15f,Color.rgb(255,220,133)); stats.addView(stageView)
        challengeProgressView=makeText("",16f,Color.rgb(158,226,174)); stats.addView(challengeProgressView)
        bossView=makeText("",17f,Color.rgb(255,224,190)).apply {
            gravity = Gravity.CENTER
            setPadding((12*d).toInt(), (10*d).toInt(), (12*d).toInt(), (10*d).toInt())
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(91,31,37), Color.rgb(42,27,42))
            ).apply {
                cornerRadius = 16*d
                setStroke((1*d).toInt().coerceAtLeast(1), Color.rgb(205,91,75))
            }
        }; stats.addView(bossView)
        healthView=makeText("",19f,Color.rgb(255,155,155)); stats.addView(healthView)
        collectionView=makeText("",14f,Color.rgb(190,218,196)); stats.addView(collectionView)
        medalsView=makeText("",14f,Color.rgb(255,220,133)); stats.addView(medalsView)
        gap(root)

        val toolsPanel=makePanel(Color.rgb(21,39,48))
        root.addView(toolsPanel,LinearLayout.LayoutParams(-1,-2))
        toolsPanel.addView(makeText("🎒 وسایل و افتخارات سورنا",18f,Color.rgb(126,207,240)))
        val shop=Button(this).apply { text="🦕 فروشگاه دایناسورها"; setOnClickListener { showDinosaurShop() } }
        styleGameButton(shop,Color.rgb(111,190,145),Color.rgb(20,39,34))
        toolsPanel.addView(shop,LinearLayout.LayoutParams(-1,-2)); gap(toolsPanel,8)
        val medals=Button(this).apply { text="🏅 دفتر افتخارات"; setOnClickListener { showMedals() } }
        styleGameButton(medals,Color.rgb(244,190,82),Color.rgb(20,39,34))
        toolsPanel.addView(medals,LinearLayout.LayoutParams(-1,-2)); gap(toolsPanel,8)
        wrongNotebookButton=Button(this).apply { setOnClickListener { showWrongNotebook() } }
        styleGameButton(wrongNotebookButton,Color.rgb(112,174,218),Color.rgb(20,39,34))
        toolsPanel.addView(wrongNotebookButton,LinearLayout.LayoutParams(-1,-2))
        gap(root)

        val mission=makePanel(Color.rgb(28,43,55))
        root.addView(mission,LinearLayout.LayoutParams(-1,-2))
        mission.addView(makeText("⚔️ مأموریت آموزشی",21f,Color.rgb(255,205,91)))
        mission.addView(makeText("هر پاسخ درست، یک قدم به گنجینه نزدیک‌ترت می‌کند!",14f,Color.rgb(190,218,220)))
        questionView=makeText("",21f,Color.WHITE); mission.addView(questionView)
        readQuestionButton=Button(this).apply { text=if (speechReady) "🔊 خواندن سؤال با صدای فارسی" else "⏳ آماده‌سازی صدای فارسی..."; isEnabled=speechReady; setOnClickListener { speakCurrentQuestion() } }
        styleGameButton(readQuestionButton,Color.rgb(91,158,205),Color.WHITE)
        mission.addView(readQuestionButton,LinearLayout.LayoutParams(-1,-2))
        answers=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(0,(8*d).toInt(),0,0) }
        mission.addView(answers,LinearLayout.LayoutParams(-1,-2))
        feedbackView=makeText("",16f,Color.rgb(181,232,183)); mission.addView(feedbackView)
        nextButton=Button(this).apply { text="سؤال بعدی  ➜"; setOnClickListener { nextQuestion() } }
        styleGameButton(nextButton,Color.rgb(255,195,79),Color.rgb(30,40,30))
        mission.addView(nextButton,LinearLayout.LayoutParams(-1,-2))
        gap(root,10)
        val restart=Button(this).apply { text="شروع دوباره"; setOnClickListener { restartGame() } }
        styleGameButton(restart,Color.rgb(75,96,91),Color.WHITE)
        root.addView(restart,LinearLayout.LayoutParams(-1,-2))
        root.addView(makeText("⭐ پاسخ درست سکه می‌دهد • 👑 هر ۱۰ مرحله یک نبرد رئیس",13f,Color.rgb(155,184,169)))
    }
    private fun updateScore() {
        val digits = "۰۱۲۳۴۵۶۷۸۹"
        fun fa(n: Int) = n.toString().map { digits[it.digitToInt()] }.joinToString("")
        scoreView.text = "⭐ امتیاز: ${fa(score)}     🏆 مرحله: ${fa(level)}     🔥 زنجیره: ${fa(streak)}"
        highScoreView.text = "🥇 بهترین امتیاز: ${fa(highScore)}     🪙 سکه: ${fa(coins)}"
        val stageInfo = StageCatalog.get(level)
        sceneView.setStage(stageInfo.biome, level % 10 == 0, stageInfo.boss)
        sceneView.setDinosaur(selectedDinosaur)
        stageView.text = "🗺️ ${stageInfo.title} | ${stageInfo.difficulty}\n🎯 مأموریت: ${stageInfo.mission}"
        bossView.visibility = if (level % 10 == 0) View.VISIBLE else View.GONE
        bossView.text = "⚔️ نبرد بزرگ: ${stageInfo.boss}\nسلامت رئیس: " + (if (bossHealth > 0) "❤️".repeat(bossHealth) + "🖤".repeat(2 - bossHealth) else "💥 رئیس شکست خورد! 🏆")
        healthView.text = "❤️ جان سورنا: " + "❤️".repeat(playerHearts) + "🖤".repeat(3 - playerHearts)
        refreshChallengeProgress()
        updateAchievements()
        collectionView.text = "🦕 همراه سورنا: $selectedDinosaur\n📚 کلکسیون: " + ownedDinosaurs.joinToString("، ")
        medalsView.text = "🏅 مدال‌ها: ${earnedMedals.size} از ۶     👑 رئیس‌های شکست‌خورده: $bossDefeats"
        wrongNotebookButton.text = "📘 دفتر مرور اشتباه‌ها (${wrongQuestions.size})"
        saveProgress()
    }
    private fun saveProgress() {
        getSharedPreferences("sorena_game", MODE_PRIVATE).edit()
            .putInt("score", score)
            .putInt("high_score", highScore)
            .putInt("coins", coins)
            .putInt("stage", level)
            .putInt("streak", streak)
            .putInt("hearts", playerHearts)
            .putInt("boss_health", bossHealth)
            .putInt("boss_defeats", bossDefeats)
            .putInt("answered", answered)
            .putInt("correct_in_stage", correctInStage)
            .putStringSet("used_questions", usedQuestions.map { it.toString() }.toSet())
            .putStringSet("seen_questions", seenQuestions.map { it.toString() }.toSet())
            .putStringSet("owned_dinosaurs", ownedDinosaurs.toSet())
            .putStringSet("earned_medals", earnedMedals.toSet())
            .putStringSet("wrong_questions", wrongQuestions.toSet())
            .putString("selected_dinosaur", selectedDinosaur)
            .apply()
    }
    override fun onPause() {
        saveProgress()
        super.onPause()
    }
    override fun onDestroy() {
        toneGenerator?.release()
        toneGenerator = null
        textToSpeech?.shutdown()
        textToSpeech = null
        super.onDestroy()
    }
    private fun playFeedback(correct: Boolean) {
        answers.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        if (soundEnabled) toneGenerator?.startTone(if (correct) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK, 130)
    }

    // Short, gentle electronic cues for discoveries and dinosaur encounters.
    // These are intentionally brief so they never drown out spoken questions.
    private fun refreshToneGenerator() {
        toneGenerator?.release()
        toneGenerator = if (soundEnabled && soundVolume > 0) {
            runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, soundVolume) }.getOrNull()
        } else null
    }

    private fun showDinosaurCareGame() {
        val prefs = getSharedPreferences("sorena_game", MODE_PRIVATE)
        val panel = makePanel(Color.rgb(20, 48, 47))
        panel.addView(makeText("🦕 پناهگاه دوستان سورنا", 22f, Color.rgb(255, 215, 125)))
        panel.addView(makeText("از دوست کوچولویت مراقبت کن؛ حال خوبش با مهربانی تو بیشتر می‌شود.", 14f, Color.rgb(202, 226, 214)))
        var selectedCareDino = "تی‌رکس"
        var selectedCareColor = Color.rgb(212,103,66)
        val stats = makeText("", 14f, Color.WHITE)
        val mood = makeText("", 17f, Color.rgb(255,220,145))
        val growth = makeText("", 14f, Color.rgb(255,205,120))
        val stock = makeText("", 13f, Color.rgb(255,231,173))
        panel.addView(stats)
        panel.addView(mood)
        panel.addView(growth)
        panel.addView(stock)
        val choices = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        panel.addView(makeText("دوستت را انتخاب کن:", 14f, Color.rgb(255,220,145)))
        panel.addView(choices, LinearLayout.LayoutParams(-1,-2))
        val scene = object : View(this) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val w = width.toFloat()
                val h = height.toFloat()
                val sky = android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(Color.rgb(34, 91, 91), Color.rgb(20, 54, 54))
                )
                sky.setBounds(0,0,width,height); sky.draw(canvas)
                paint.color = Color.rgb(71,130,79); canvas.drawOval(w*.08f,h*.70f,w*.92f,h*1.12f,paint)
                val xp = prefs.getInt("care_xp_${selectedCareDino}",0)
                val growthLevel = when { xp >= 25 -> 5; xp >= 16 -> 4; xp >= 9 -> 3; xp >= 4 -> 2; else -> 1 }
                val growthScale = 1f + (growthLevel-1)*0.065f
                canvas.save()
                canvas.scale(growthScale,growthScale,w*.52f,h*.60f)
                paint.color = selectedCareColor; canvas.drawOval(w*.31f,h*.35f,w*.69f,h*.82f,paint)
                canvas.drawCircle(w*.67f,h*.39f,h*.16f,paint)
                paint.color = Color.rgb(255,226,156); canvas.drawCircle(w*.72f,h*.36f,h*.018f,paint)
                paint.color = Color.rgb(35,48,42); canvas.drawCircle(w*.725f,h*.36f,h*.009f,paint)
                paint.color = Color.rgb(226,153,95)
                val tail = android.graphics.Path().apply { moveTo(w*.34f,h*.59f); lineTo(w*.17f,h*.48f); lineTo(w*.25f,h*.67f); close() }
                canvas.drawPath(tail,paint)
                paint.color = Color.rgb(255,190,103)
                canvas.drawCircle(w*.48f,h*.82f,h*.055f,paint); canvas.drawCircle(w*.64f,h*.82f,h*.055f,paint)
                if (growthLevel >= 4) {
                    paint.color = Color.rgb(255,211,91)
                    canvas.drawCircle(w*.53f,h*.20f,h*.035f,paint)
                    canvas.drawCircle(w*.49f,h*.23f,h*.018f,paint)
                    canvas.drawCircle(w*.57f,h*.23f,h*.018f,paint)
                }
                canvas.restore()
                paint.color = Color.WHITE; paint.textAlign = Paint.Align.CENTER; paint.textSize = 25f
                canvas.drawText("♥",w*.51f,h*.25f,paint)
            }
        }
        panel.addView(scene, LinearLayout.LayoutParams(-1,(175*resources.displayMetrics.density).toInt()))
        fun statKey(kind: String) = "care_${kind}_${selectedCareDino}"
        fun statValue(kind: String): Int {
            val key = statKey(kind)
            val now = System.currentTimeMillis() / 86400000L
            val last = prefs.getLong(key + "_day", now)
            val decay = ((now - last).coerceAtLeast(0L) * 8L).coerceAtMost(100L).toInt()
            return (prefs.getInt(key, 65) - decay).coerceIn(0,100)
        }
        fun refreshCare() {
            stock.text = "🎒 کوله‌پشتی: 🍎 ${prefs.getInt("care_stock_food",2)}  •  💧 ${prefs.getInt("care_stock_water",2)}  •  🎾 ${prefs.getInt("care_stock_play",2)}"
            val food = statValue("food")
            val water = statValue("water")
            val funLevel = statValue("play")
            stats.text = "🍎 غذا ${food}%   •   💧 آب ${water}%   •   🎾 شادی ${funLevel}%"
            val average = (food + water + funLevel) / 3
            mood.text = when {
                average >= 75 -> "🥰 ${selectedCareDino} خیلی خوشحاله!"
                average >= 40 -> "😊 ${selectedCareDino} حالش خوبه."
                else -> "🥺 ${selectedCareDino} به مراقبت بیشتری نیاز داره."
            }
            val xp = prefs.getInt("care_xp_${selectedCareDino}",0)
            val level = when { xp >= 25 -> 5; xp >= 16 -> 4; xp >= 9 -> 3; xp >= 4 -> 2; else -> 1 }
            val names = listOf("نوزاد","کوچولو","نوجوان","جوان","بالغ افسانه‌ای")
            val next = listOf(4,9,16,25,25)[level-1]
            growth.text = "🌱 مرحله رشد: ${names[level-1]}  •  تجربه مراقبت: $xp" +
                if (level < 5) "  •  تا رشد بعدی: ${next-xp}" else "  •  به اوج رشد رسید!"
        }
        fun totalCareXp(): Int {
            val starters = listOf("تی‌رکس","تریسراتوپس","استگوسور")
            return starters.sumOf { prefs.getInt("care_xp_${it}",0) }
        }
        fun chooseDino(label: String, color: Int, unlockAt: Int = 0) {
            val b = Button(this).apply { textSize = 12f; isAllCaps = false }
            fun updateLabel() {
                val unlocked = unlockAt == 0 || prefs.getStringSet("care_unlocked_companions", emptySet())!!.contains(label)
                b.text = if (unlocked) (if (selectedCareDino == label) "✓ " else "🦕 ") + label else "🔒 $label  •  تجربه لازم: $unlockAt"
                styleGameButton(b, if (unlocked) Color.rgb(57,91,82) else Color.rgb(65,70,72))
            }
            updateLabel()
            b.setOnClickListener {
                val unlockedSet = prefs.getStringSet("care_unlocked_companions", emptySet())!!.toMutableSet()
                if (unlockAt > 0 && !unlockedSet.contains(label)) {
                    val xp = totalCareXp()
                    if (xp < unlockAt) {
                        AlertDialog.Builder(this).setMessage("برای آزاد کردن $label هنوز به ${unlockAt-xp} امتیاز تجربه مراقبت دیگر نیاز داری!").setPositiveButton("باشه",null).show()
                        return@setOnClickListener
                    }
                    unlockedSet.add(label)
                    prefs.edit().putStringSet("care_unlocked_companions",unlockedSet).apply()
                    AlertDialog.Builder(this).setTitle("🎉 همراه تازه سورنا!").setMessage("$label به جمع دوستانت پیوست.").setPositiveButton("بریم!",null).show()
                }
                selectedCareDino = label
                selectedCareColor = color
                scene.invalidate()
                refreshCare()
                choices.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                updateLabel()
            }
            choices.addView(b, LinearLayout.LayoutParams(-1,(46*resources.displayMetrics.density).toInt()))
            gap(choices,4)
        }
        chooseDino("تی‌رکس", Color.rgb(212,103,66))
        chooseDino("تریسراتوپس", Color.rgb(105,174,208))
        chooseDino("استگوسور", Color.rgb(90,158,103))
        chooseDino("آنکیلوسور", Color.rgb(190,151,82),6)
        chooseDino("براکیوسور", Color.rgb(105,174,142),12)
        chooseDino("راپتور سایه", Color.rgb(112,104,151),18)
        chooseDino("پتروسور آسمانی", Color.rgb(103,164,203),24)
        chooseDino("دایناسور کریستالی", Color.rgb(157,133,205),30)
        refreshCare()
        val shopButton = Button(this).apply { text = "🛍️ فروشگاه خوراکی و اسباب‌بازی" }
        styleGameButton(shopButton, Color.rgb(135,91,48))
        shopButton.setOnClickListener {
            val items = arrayOf("🍎 بسته خوراکی ×۳  —  ۱۵ سکه", "💧 قمقمه آب ×۳  —  ۱۲ سکه", "🎾 اسباب‌بازی ×۳  —  ۱۸ سکه")
            AlertDialog.Builder(this)
                .setTitle("🛍️ فروشگاه پناهگاه  •  سکه: $coins")
                .setItems(items) { _, which ->
                    val kind = listOf("food","water","play")[which]
                    val price = listOf(15,12,18)[which]
                    if (coins >= price) {
                        coins -= price
                        val key = "care_stock_${kind}"
                        prefs.edit().putInt(key,prefs.getInt(key,2)+3).apply()
                        saveProgress()
                        refreshCare()
                        AlertDialog.Builder(this).setMessage("خرید انجام شد! سه وسیله به کوله‌پشتی اضافه شد.").setPositiveButton("عالی!",null).show()
                    } else {
                        AlertDialog.Builder(this).setMessage("سکه کافی نداری؛ با جواب‌های درست و مراقبت از دوستانت سکه جمع کن.").setPositiveButton("باشه",null).show()
                    }
                }
                .setNegativeButton("فعلاً نه",null)
                .show()
        }
        panel.addView(shopButton, LinearLayout.LayoutParams(-1,-2))
        gap(panel,7)
        fun careButton(label: String, kind: String, increase: Int, color: Int) {
            val b = Button(this).apply { text = label }
            styleGameButton(b,color)
            b.setOnClickListener {
                val stockKey = "care_stock_${kind}"
                val stockCount = prefs.getInt(stockKey,2)
                if (stockCount <= 0) {
                    AlertDialog.Builder(this).setMessage("این وسیله در کوله‌پشتی تمام شده؛ از فروشگاه تهیه کن.").setPositiveButton("متوجه شدم",null).show()
                    return@setOnClickListener
                }
                val now = System.currentTimeMillis() / 86400000L
                val value = (statValue(kind) + increase).coerceAtMost(100)
                prefs.edit().putInt(stockKey,stockCount-1).apply()
                prefs.edit().putInt(statKey(kind),value).putLong(statKey(kind)+"_day",now).apply()
                val xpKey = "care_xp_${selectedCareDino}"
                val oldXp = prefs.getInt(xpKey,0)
                val newXp = (oldXp+1).coerceAtMost(25)
                prefs.edit().putInt(xpKey,newXp).apply()
                val oldLevel = when { oldXp >= 25 -> 5; oldXp >= 16 -> 4; oldXp >= 9 -> 3; oldXp >= 4 -> 2; else -> 1 }
                val newLevel = when { newXp >= 25 -> 5; newXp >= 16 -> 4; newXp >= 9 -> 3; newXp >= 4 -> 2; else -> 1 }
                refreshCare()
                scene.invalidate()
                if (newLevel > oldLevel) {
                    mood.text = "🎊 تبریک! ${selectedCareDino} رشد کرد و به مرحله ${newLevel} رسید!"
                    if (soundEnabled) toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK,300)
                }
                b.text = "$label  ✓"
                b.isEnabled = false
                b.alpha = 0.7f
                scene.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                val rewardKey = "care_reward_day_${selectedCareDino}"
                if (listOf("food","water","play").all { statValue(it) >= 70 }) {
                    if (prefs.getLong(rewardKey,-1L) != now) {
                        prefs.edit().putLong(rewardKey,now).apply()
                        coins += 20
                        saveProgress()
                        mood.text = "🎉 آفرین! ${selectedCareDino} خوشحال شد؛ ۲۰ سکه جایزه گرفتی!"
                        if (soundEnabled) toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK,180)
                    } else {
                        mood.text = "💚 مراقبتت عالی بود! جایزه امروز را قبلاً گرفتی."
                    }
                }
            }
            panel.addView(b, LinearLayout.LayoutParams(-1,-2))
            gap(panel,7)
        }
        careButton("🍎 غذا دادن", "food", 35, Color.rgb(150,91,57))
        careButton("💧 آب دادن", "water", 35, Color.rgb(54,116,151))
        careButton("🎾 بازی و سرگرمی", "play", 35, Color.rgb(72,133,91))
        panel.addView(makeText("نیازها با گذشت روزها کم‌کم کاهش پیدا می‌کنند؛ هر روز به دیدنشان بیا!", 12f, Color.rgb(174,207,190)))
        val dialog = AlertDialog.Builder(this).setView(panel).setNegativeButton("بازگشت", null).create()
        dialog.setOnDismissListener { if (::scoreView.isInitialized) updateScore() }
        dialog.show()
    }

    private fun showSoundSettings() {
        val d = resources.displayMetrics.density
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((22*d).toInt(), (16*d).toInt(), (22*d).toInt(), (8*d).toInt())
        }
        val toggle = Switch(this).apply {
            text = "فعال بودن صداهای بازی"
            textSize = 16f
            isChecked = soundEnabled
            setTextColor(Color.WHITE)
        }
        panel.addView(toggle, LinearLayout.LayoutParams(-1, -2))
        val volumeLabel = TextView(this).apply {
            text = "بلندی صدا: $soundVolume٪"
            textSize = 15f
            setTextColor(Color.rgb(255, 218, 135))
            setPadding(0, (14*d).toInt(), 0, (4*d).toInt())
        }
        panel.addView(volumeLabel)
        val volume = SeekBar(this).apply {
            max = 100
            progress = soundVolume
            isEnabled = soundEnabled
        }
        panel.addView(volume, LinearLayout.LayoutParams(-1, -2))
        toggle.setOnCheckedChangeListener { _, checked ->
            soundEnabled = checked
            volume.isEnabled = checked
            refreshToneGenerator()
            getSharedPreferences("sorena_game", MODE_PRIVATE).edit()
                .putBoolean("sound_enabled", soundEnabled).apply()
        }
        volume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                soundVolume = progress
                volumeLabel.text = "بلندی صدا: $soundVolume٪"
            }
            override fun onStartTrackingTouch(bar: SeekBar?) {}
            override fun onStopTrackingTouch(bar: SeekBar?) {
                refreshToneGenerator()
                getSharedPreferences("sorena_game", MODE_PRIVATE).edit()
                    .putInt("sound_volume", soundVolume).apply()
                if (soundEnabled && soundVolume > 0) toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
            }
        })
        AlertDialog.Builder(this).setTitle("🎧 تنظیمات صدای سورنا")
            .setView(panel).setPositiveButton("ذخیره", null).show()
            .also { it.window?.setBackgroundDrawableResource(android.R.color.background_dark) }
    }

    private fun playBiomeCue(biome: String) {
        val cue = when (biome) {
            "دره آتشفشان" -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
            "جنگل زمردی" -> ToneGenerator.TONE_DTMF_2
            "غار بلورین", "قله یخی" -> ToneGenerator.TONE_DTMF_3
            "باتلاق مه‌آلود" -> ToneGenerator.TONE_DTMF_1
            "سرزمین رعد" -> ToneGenerator.TONE_PROP_BEEP
            "جزیره گمشده" -> ToneGenerator.TONE_DTMF_4
            else -> ToneGenerator.TONE_PROP_ACK
        }
        if (soundEnabled) toneGenerator?.startTone(cue, 190)
    }

    private fun playDinosaurCue(species: String) {
        val cue = when (species) {
            "تی‌رکس آتشین" -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
            "پتروسور آسمانی" -> ToneGenerator.TONE_DTMF_3
            "رپتور سایه" -> ToneGenerator.TONE_DTMF_1
            "تریسراتوپس یخی" -> ToneGenerator.TONE_DTMF_2
            else -> ToneGenerator.TONE_PROP_BEEP
        }
        if (soundEnabled) toneGenerator?.startTone(cue, 150)
    }
    private fun updateAchievements() {
        if (score >= 10) earnedMedals.add("شاگرد کوشا")
        if (level >= 5) earnedMedals.add("کاوشگر جنگل")
        if (streak >= 5) earnedMedals.add("زنجیره طلایی")
        if (bossDefeats >= 1) earnedMedals.add("شکارچی رئیس‌ها")
        if (ownedDinosaurs.size >= 5) earnedMedals.add("کلکسیونر دایناسورها")
        if (ownedDinosaurs.size >= 8) earnedMedals.add("فرمانروای دایناسورها")
    }
    private fun showWrongNotebook() {
        val entries = wrongQuestions.toList().sortedBy { it.substringBefore("|||") }
        if (entries.isEmpty()) {
            AlertDialog.Builder(this).setTitle("دفتر مرور سورنا")
                .setMessage("هنوز اشتباهی ثبت نشده! 🌟\nبه همین تلاش ادامه بده.")
                .setPositiveButton("باشه", null).show()
            return
        }
        val labels = entries.mapIndexed { index, entry ->
            "${index + 1}. ${entry.substringBefore("|||")}"
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("📘 دفتر مرور اشتباه‌ها")
            .setItems(labels) { _, which ->
                val parts = entries[which].split("|||", limit = 3)
                val detail = "پرسش: ${parts.getOrElse(0) { "" }}\n\nپاسخ درست: ${parts.getOrElse(1) { "" }}\n\nیاد بگیر: ${parts.getOrElse(2) { "" }}"
                AlertDialog.Builder(this).setTitle("مرور تمرین")
                    .setMessage(detail).setPositiveButton("یاد گرفتم!", null).show()
            }
            .setNeutralButton("پاک کردن دفتر") { _, _ ->
                AlertDialog.Builder(this).setTitle("پاک کردن دفتر؟")
                    .setMessage("همه تمرین‌های ذخیره‌شده پاک شوند؟")
                    .setNegativeButton("نه", null)
                    .setPositiveButton("بله، پاک کن") { _, _ ->
                        wrongQuestions.clear()
                        updateScore()
                    }.show()
            }
            .setNegativeButton("بستن", null).show()
    }
    private fun showMedals() {
        val d = resources.displayMetrics.density
        val allDinosaurs = listOf(
            Triple("سبز جنگلی", "🦕", "همراه آغازین"),
            Triple("تی‌رکس آتشین", "🔥", "نگهبان آتشفشان"),
            Triple("تریسراتوپس یخی", "❄️", "محافظ یخ‌ها"),
            Triple("رپتور سایه", "🌑", "شکارچی سریع"),
            Triple("آنکیلوسور طلایی", "✨", "زره افسانه‌ای"),
            Triple("استگوسور برگ‌تیغ", "🌿", "نگهبان جنگل"),
            Triple("پتروسور آسمانی", "🪽", "فرمانروای آسمان"),
            Triple("براکیوسور غول‌پیکر", "🏔️", "غول آرام")
        )
        val allMedals = listOf(
            Triple("شاگرد کوشا", "📚", "با کسب ۱۰ امتیاز"),
            Triple("کاوشگر جنگل", "🌲", "با رسیدن به مرحله ۵"),
            Triple("زنجیره طلایی", "⚡", "با ۵ پاسخ درست پیاپی"),
            Triple("شکارچی رئیس‌ها", "👑", "با شکست نخستین رئیس"),
            Triple("کلکسیونر دایناسورها", "🦖", "با آزاد کردن ۵ دایناسور"),
            Triple("فرمانروای دایناسورها", "🏆", "با آزاد کردن هر ۸ گونه")
        )
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(8, 20, 29))
            clipToPadding = false
        }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((16*d).toInt(), (16*d).toInt(), (16*d).toInt(), (18*d).toInt())
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(11, 34, 47), Color.rgb(27, 43, 48), Color.rgb(44, 38, 29))
            ).apply {
                cornerRadius = 22f*d
                setStroke((1*d).toInt().coerceAtLeast(1), Color.rgb(119, 147, 111))
            }
        }
        scroll.addView(panel)
        fun heading(label: String) {
            val title = makeText(label, 18f, Color.rgb(255, 211, 117))
            title.setPadding(0, (13*d).toInt(), 0, (7*d).toInt())
            panel.addView(title)
        }
        fun statCard(label: String, value: String, color: Int) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding((8*d).toInt(), (10*d).toInt(), (8*d).toInt(), (10*d).toInt())
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.rgb(25, 52, 61))
                    cornerRadius = 14f*d
                    setStroke((1*d).toInt().coerceAtLeast(1), Color.rgb(76, 116, 117))
                }
            }
            card.addView(makeText(value, 21f, color))
            card.addView(makeText(label, 12f, Color.rgb(204, 220, 207)))
            panel.addView(card, LinearLayout.LayoutParams(0, -2, 1f).apply {
                marginStart = (4*d).toInt()
                marginEnd = (4*d).toInt()
            })
        }
        panel.addView(makeText("🏛️ تالار افتخارات سورنا", 23f, Color.rgb(255, 220, 133)))
        panel.addView(makeText("هر نشان، یادگاری از یک ماجراجویی بزرگ است!", 13f, Color.rgb(199, 222, 214)))
        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        panel.addView(stats, LinearLayout.LayoutParams(-1, -2).apply { topMargin = (12*d).toInt() })
        fun addStat(label: String, value: String, color: Int) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding((5*d).toInt(), (9*d).toInt(), (5*d).toInt(), (9*d).toInt())
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.rgb(25, 52, 61)); cornerRadius = 13f*d
                    setStroke((1*d).toInt().coerceAtLeast(1), Color.rgb(76, 116, 117))
                }
            }
            card.addView(makeText(value, 20f, color))
            card.addView(makeText(label, 11f, Color.rgb(204,220,207)))
            stats.addView(card, LinearLayout.LayoutParams(0, -2, 1f).apply {
                marginStart = (3*d).toInt(); marginEnd = (3*d).toInt()
            })
        }
        addStat("دایناسورها", "${ownedDinosaurs.size}/۸", Color.rgb(144,230,177))
        addStat("مدال‌ها", "${earnedMedals.size}/۶", Color.rgb(255,215,112))
        addStat("رئیس‌ها", bossDefeats.toString(), Color.rgb(255,153,126))
        addStat("سکه‌ها", coins.toString(), Color.rgb(255,221,112))

        heading("🦖 کلکسیون دایناسورها")
        panel.addView(makeText("همراه فعلی سورنا: $selectedDinosaur", 13f, Color.rgb(151,220,202)))
        val dinoGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        panel.addView(dinoGrid, LinearLayout.LayoutParams(-1, -2))
        allDinosaurs.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEach { (name, icon, detail) ->
                val unlocked = name in ownedDinosaurs
                val active = name == selectedDinosaur
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding((6*d).toInt(), (9*d).toInt(), (6*d).toInt(), (9*d).toInt())
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(if (active) Color.rgb(65,83,53) else Color.rgb(21,43,53))
                        cornerRadius = 14f*d
                        setStroke((if (active) 2*d else 1*d).toInt().coerceAtLeast(1),
                            if (active) Color.rgb(255,210,103) else Color.rgb(69,102,111))
                    }
                }
                card.addView(makeText(if (unlocked) icon else "🔒", 25f,
                    if (unlocked) Color.WHITE else Color.rgb(130,145,145)))
                card.addView(makeText(name, 12f, if (unlocked) Color.WHITE else Color.rgb(151,164,164)))
                card.addView(makeText(if (active) "⭐ همراه فعلی" else if (unlocked) "✅ آزادشده" else "هنوز کشف نشده", 10f,
                    if (active) Color.rgb(255,220,127) else if (unlocked) Color.rgb(133,222,166) else Color.rgb(145,157,157)))
                row.addView(card, LinearLayout.LayoutParams(0, -2, 1f).apply {
                    marginStart = (4*d).toInt(); marginEnd = (4*d).toInt(); topMargin = (5*d).toInt()
                })
            }
            if (pair.size == 1) row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
            dinoGrid.addView(row)
        }

        heading("🏅 مدال‌ها و نشان‌های قهرمانی")
        val medalGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        panel.addView(medalGrid, LinearLayout.LayoutParams(-1, -2))
        allMedals.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEach { (name, icon, hint) ->
                val unlocked = name in earnedMedals
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding((7*d).toInt(), (10*d).toInt(), (7*d).toInt(), (10*d).toInt())
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(if (unlocked) Color.rgb(68,58,37) else Color.rgb(25,39,47))
                        cornerRadius = 14f*d
                        setStroke((1*d).toInt().coerceAtLeast(1),
                            if (unlocked) Color.rgb(191,151,73) else Color.rgb(68,88,96))
                    }
                }
                card.addView(makeText(if (unlocked) icon else "🔒", 24f, Color.WHITE))
                card.addView(makeText(name, 12f, if (unlocked) Color.rgb(255,226,155) else Color.rgb(157,171,171)))
                card.addView(makeText(if (unlocked) "به دست آمده!" else hint, 10f,
                    if (unlocked) Color.rgb(153,220,165) else Color.rgb(158,174,174)))
                row.addView(card, LinearLayout.LayoutParams(0, -2, 1f).apply {
                    marginStart = (4*d).toInt(); marginEnd = (4*d).toInt(); topMargin = (5*d).toInt()
                })
            }
            medalGrid.addView(row)
        }

        heading("👑 تالار نبردها و گنج‌ها")
        val bossPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((12*d).toInt(), (12*d).toInt(), (12*d).toInt(), (12*d).toInt())
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(48,35,39)); cornerRadius = 15f*d
                setStroke((1*d).toInt().coerceAtLeast(1), Color.rgb(142,83,68))
            }
        }
        bossPanel.addView(makeText("⚔️ رئیس‌های شکست‌خورده: $bossDefeats", 15f, Color.rgb(255,190,144)))
        bossPanel.addView(makeText("🎁 صندوق‌های گنج فتح‌شده: $bossDefeats", 13f, Color.rgb(255,220,142)))
        bossPanel.addView(makeText("🪙 موجودی فعلی: $coins سکه", 13f, Color.rgb(255,226,153)))
        bossPanel.addView(makeText("🗺️ پیشرفت سفر: جهان ${((level-1)/10+1).coerceIn(1,10)} • مرحله $level", 13f, Color.rgb(188,220,212)))
        panel.addView(bossPanel, LinearLayout.LayoutParams(-1, -2))
        val dialog = AlertDialog.Builder(this)
            .setView(scroll)
            .setPositiveButton("بازگشت به اردوگاه", null)
            .create()
        dialog.show()
    }
    private fun showDinosaurShop() {
        val shop = listOf(
            Triple("سبز جنگلی", "همراه وفادار سورنا", 0),
            Triple("تی‌رکس آتشین", "نگهبان آتشفشان", 80),
            Triple("تریسراتوپس یخی", "محافظ قله‌های برفی", 120),
            Triple("رپتور سایه", "سریع و چابک", 160),
            Triple("آنکیلوسور طلایی", "زره‌پوش افسانه‌ای", 220),
            Triple("استگوسور برگ‌تیغ", "نگهبان جنگل‌های سبز", 260),
            Triple("پتروسور آسمانی", "پرنده باستانی و چابک", 320),
            Triple("براکیوسور غول‌پیکر", "غول آرام دره‌ها", 400)
        )
        val icons = listOf("🦖", "🔥", "❄️", "🌑", "✨", "🌿", "🪽", "🏔️")
        val d = resources.displayMetrics.density
        lateinit var shopDialog: android.app.AlertDialog
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((16*d).toInt(), (10*d).toInt(), (16*d).toInt(), (12*d).toInt())
            setBackgroundColor(Color.rgb(12, 29, 39))
        }
        panel.addView(makeText("🪙 کیف پول: $coins سکه     🦕 آزادشده: ${ownedDinosaurs.size}/۸", 16f, Color.rgb(255,210,111)))
        panel.addView(makeText("دایناسور دلخواهت را انتخاب کن؛ هرکدام ظاهر و توانایی مخصوص خودش را دارد.", 13f, Color.rgb(190,218,220)))
        val scroll = android.widget.ScrollView(this)
        val cards = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        shop.forEachIndexed { index, item ->
            val (name, detail, price) = item
            val unlocked = name in ownedDinosaurs
            val selected = selectedDinosaur == name
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding((12*d).toInt(), (10*d).toInt(), (10*d).toInt(), (10*d).toInt())
                background = android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf(if (selected) Color.rgb(57,91,70) else Color.rgb(29,55,67), Color.rgb(19,39,51))
                ).apply {
                    cornerRadius = 18*d
                    setStroke((if (selected) 2*d else 1*d).toInt().coerceAtLeast(1),
                        if (selected) Color.rgb(255,205,91) else Color.rgb(64,103,116))
                }
            }
            // Hand-drawn mini dinosaur portrait for each shop card (lightweight Canvas art).
            val palettes = arrayOf(
                intArrayOf(72,174,112), intArrayOf(226,103,54), intArrayOf(105,190,224),
                intArrayOf(116,103,157), intArrayOf(224,177,70), intArrayOf(91,157,83),
                intArrayOf(113,184,207), intArrayOf(159,174,117)
            )
            val palette = palettes[index]
            val art = object : View(this) {
                private val brush = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                override fun onDraw(canvas: android.graphics.Canvas) {
                    super.onDraw(canvas)
                    val w = width.toFloat(); val h = height.toFloat()
                    val save = canvas.save()
                    canvas.scale(w/100f, h/100f)
                    brush.style = android.graphics.Paint.Style.FILL
                    brush.color = Color.rgb(35,67,76)
                    canvas.drawRoundRect(2f,2f,98f,98f,19f,19f,brush)
                    // soft habitat glow
                    brush.color = Color.argb(45,palette[0],palette[1],palette[2])
                    canvas.drawCircle(51f,48f,39f,brush)
                    val skin = Color.rgb(palette[0],palette[1],palette[2])
                    brush.color = skin
                    // tail, body, neck and head
                    val tail = android.graphics.Path().apply {
                        moveTo(28f,57f); lineTo(7f,44f); lineTo(12f,67f); lineTo(34f,68f); close()
                    }
                    canvas.drawPath(tail,brush)
                    canvas.drawOval(23f,47f,75f,78f,brush)
                    canvas.drawRoundRect(59f,29f,75f,61f,8f,8f,brush)
                    canvas.drawOval(59f,19f,88f,43f,brush)
                    // legs and feet
                    brush.color = Color.rgb((palette[0]*0.72f).toInt(),(palette[1]*0.72f).toInt(),(palette[2]*0.72f).toInt())
                    canvas.drawRoundRect(34f,68f,44f,88f,4f,4f,brush)
                    canvas.drawRoundRect(59f,67f,69f,87f,4f,4f,brush)
                    canvas.drawRoundRect(29f,83f,48f,90f,4f,4f,brush)
                    canvas.drawRoundRect(55f,82f,75f,89f,4f,4f,brush)
                    // back plates / horns vary by dinosaur
                    brush.color = Color.rgb(255,205,105)
                    if (index == 2 || index == 4 || index == 5) {
                        for (x in 35..62 step 9) {
                            val spike = android.graphics.Path().apply {
                                moveTo(x.toFloat(),49f); lineTo(x+4f,34f); lineTo(x+9f,50f); close()
                            }
                            canvas.drawPath(spike,brush)
                        }
                    } else if (index == 1 || index == 0) {
                        val horn = android.graphics.Path().apply {
                            moveTo(73f,25f); lineTo(81f,9f); lineTo(83f,27f); close()
                        }
                        canvas.drawPath(horn,brush)
                    } else {
                        for (x in 37..62 step 10) canvas.drawCircle(x.toFloat(),48f,4f,brush)
                    }
                    // eye and friendly smile
                    brush.color = Color.WHITE; canvas.drawCircle(80f,29f,4.2f,brush)
                    brush.color = Color.rgb(25,37,42); canvas.drawCircle(81f,29f,2f,brush)
                    brush.style = android.graphics.Paint.Style.STROKE
                    brush.strokeWidth = 1.8f
                    brush.color = Color.rgb(30,53,48)
                    canvas.drawArc(73f,31f,85f,39f,15f,65f,false,brush)
                    brush.style = android.graphics.Paint.Style.FILL
                    canvas.restoreToCount(save)
                }
            }
            card.addView(art, LinearLayout.LayoutParams((70*d).toInt(), (70*d).toInt()))
            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding((10*d).toInt(), 0, (5*d).toInt(), 0)
            }
            info.addView(makeText(name, 16f, Color.WHITE))
            info.addView(makeText(detail, 12f, Color.rgb(177,205,205)))
            info.addView(makeText(if (unlocked) "✅ آزاد شده" else "🪙 قیمت: $price سکه", 13f,
                if (unlocked) Color.rgb(117,224,159) else Color.rgb(255,207,112)))
            card.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            val action = Button(this).apply {
                text = when { selected -> "انتخاب‌شده"; unlocked -> "انتخاب"; coins >= price -> "خرید"; else -> "کمبود سکه" }
                isEnabled = !selected && (unlocked || coins >= price)
                textSize = 11f
                setOnClickListener {
                    if (unlocked) {
                        selectedDinosaur = name
                    } else {
                        coins -= price
                        ownedDinosaurs.add(name)
                        selectedDinosaur = name
                    }
                    saveProgress()
                    sceneView.setDinosaur(name)
                    sceneView.showSelection()
                    if (::scoreView.isInitialized) updateScore() else buildScreen()
                    shopDialog.dismiss()
                    showDinosaurShop()
                }
            }
            styleGameButton(action, if (selected) Color.rgb(100,135,105) else Color.rgb(226,174,76), Color.rgb(22,37,35))
            card.addView(action, LinearLayout.LayoutParams((88*d).toInt(), (45*d).toInt()))
            cards.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = (8*d).toInt()
            })
        }
        scroll.addView(cards)
        panel.addView(scroll, LinearLayout.LayoutParams(-1, (390*d).toInt()))
        shopDialog = AlertDialog.Builder(this)
            .setTitle("🦕 گالری و فروشگاه دایناسورها")
            .setView(panel)
            .setNegativeButton("بازگشت به اردوگاه", null)
            .create()
        shopDialog.show()
    }
    private fun refreshChallengeProgress() {
        val done = usedQuestions.size.coerceAtMost(10)
        challengeProgressView.text = "پیشرفت چالش: " + "🟩".repeat(done) + "⬜".repeat(10 - done) + "  ${done}/۱۰"
    }
    private fun showWorldArrival() {
        val info = StageCatalog.get(level)
        val d = resources.displayMetrics.density
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding((22*d).toInt(), (24*d).toInt(), (22*d).toInt(), (20*d).toInt())
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(17,45,57), Color.rgb(38,76,69), Color.rgb(93,67,48))
            ).apply { cornerRadius = 24*d; setStroke((2*d).toInt(), Color.rgb(238,190,92)) }
        }
        fun line(text: String, size: Float, color: Int, bold: Boolean = false) {
            panel.addView(TextView(this).apply {
                this.text = text; textSize = size; setTextColor(color)
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
                setPadding(0,(5*d).toInt(),0,(5*d).toInt())
            }, LinearLayout.LayoutParams(-1,-2))
        }
        line("✨ جهان تازه کشف شد ✨", 22f, Color.rgb(255,221,139), true)
        line("🌄", 42f, Color.WHITE)
        line(info.biome, 25f, Color.WHITE, true)
        line(info.title, 16f, Color.rgb(218,237,221))
        line("مأموریت سورنا", 17f, Color.rgb(255,205,103), true)
        line(info.mission, 16f, Color.WHITE)
        line("نگهبان این سرزمین: ${info.boss}", 15f, Color.rgb(255,180,139), true)
        AlertDialog.Builder(this).setView(panel).setCancelable(false)
            .setPositiveButton("🚀 عبور از دروازه") { dialog, _ ->
                dialog.dismiss()
                playBiomeCue(info.biome)
                sceneView.showWorldGate(info.biome)
            }.show()
    }

    private fun showWorldTreasureChest() {
        val nextDinosaur = listOf(
            "تی‌رکس آتشین", "تریسراتوپس یخی", "رپتور سایه", "آنکیلوسور طلایی",
            "استگوسور برگ‌تیغ", "پتروسور آسمانی", "براکیوسور غول‌پیکر"
        ).firstOrNull { it !in ownedDinosaurs }
        val choices = arrayOf(
            "🪙 ۱۰۰ سکه طلایی",
            if (playerHearts < 3) "❤️ یک جان اضافه" else "🪙 ۶۰ سکه (جان‌ها کامل‌اند)",
            if (nextDinosaur != null) "🦖 آزادسازی رایگان $nextDinosaur" else "✨ ۱۵۰ سکه افسانه‌ای (کلکسیون کامل)"
        )
        AlertDialog.Builder(this)
            .setTitle("🎁 صندوق گنج جهان باز شد!")
            .setMessage("رئیس این سرزمین شکست خورد! سورنا می‌تواند یکی از سه جایزه را انتخاب کند:")
            .setItems(choices) { _, which ->
                val rewardText = when (which) {
                    0 -> { coins += 100; "۱۰۰ سکه طلایی به کیف پول سورنا اضافه شد!" }
                    1 -> {
                        if (playerHearts < 3) { playerHearts++; "یک جان اضافه برای سورنا!" }
                        else { coins += 60; "۶۰ سکه جایزه گرفتی؛ جان‌ها از قبل کامل بودند!" }
                    }
                    else -> {
                        if (nextDinosaur != null) {
                            ownedDinosaurs.add(nextDinosaur)
                            selectedDinosaur = nextDinosaur
                            sceneView.setDinosaur(nextDinosaur)
                            sceneView.showSelection()
                            "دایناسور تازه $nextDinosaur به کلکسیون سورنا پیوست!"
                        } else {
                            coins += 150
                            "۱۵۰ سکه افسانه‌ای برای کلکسیون کامل!"
                        }
                    }
                }
                sceneView.showReward()
                updateScore()
                AlertDialog.Builder(this)
                    .setTitle("🏆 جایزه سورنا")
                    .setMessage(rewardText)
                    .setPositiveButton("🚀 کشف جهان بعدی") { _, _ -> showWorldArrival() }
                    .setCancelable(false)
                    .show()
            }
            .setCancelable(false)
            .show()
    }

    private fun nextQuestion() {
        if (usedQuestions.size == 10) {
            usedQuestions.clear()
            answered = 0
            if (level % 10 == 0 && bossHealth > 0) {
                correctInStage = 0
                bossHealth = 2
                feedbackView.text = "👑 رئیس هنوز شکست نخورده! دو ضربه لازم بود؛ دوباره تلاش کن و پاسخ‌های درست بده!"
            } else {
                val defeatedBoss = level % 10 == 0
                if (defeatedBoss) { bossDefeats++; coins += 50; sceneView.showBossDefeat() }
                level++
                bossHealth = 2
                correctInStage = 0
                getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("stage", level).putInt("coins", coins).apply()
                feedbackView.text = if (defeatedBoss) "🏆 رئیس شکست خورد! ۵۰ سکه جایزه گرفتی؛ مرحله تازه باز شد!" else "🎉 ۱۰ سؤال این مرحله تمام شد؛ مرحله تازه باز شد!"
                if (defeatedBoss) showWorldTreasureChest()
            }
            updateScore()
        }
        var index: Int
        val questionLimit = questions.size
        if (usedQuestions.size >= questionLimit) usedQuestions.clear()
        val maxDifficulty = when { level < 10 -> 1; level < 30 -> 2; else -> 3 }
        val preferredTopic = if (usedQuestions.size % 10 in setOf(2, 5, 9)) "ریاضی" else "فارسی"
        var eligible = (0 until questionLimit.coerceAtMost(questions.size)).filter {
            questions[it].difficulty <= maxDifficulty && it !in usedQuestions && it !in seenQuestions && questions[it].topic == preferredTopic
        }
        if (eligible.isEmpty()) {
            eligible = (0 until questionLimit.coerceAtMost(questions.size)).filter {
                questions[it].difficulty <= maxDifficulty && it !in usedQuestions && it !in seenQuestions
            }
        }
        if (eligible.isEmpty()) {
            seenQuestions.clear()
            eligible = (0 until questionLimit.coerceAtMost(questions.size)).filter {
                questions[it].difficulty <= maxDifficulty && it !in usedQuestions && questions[it].topic == preferredTopic
            }
        }
        if (eligible.isEmpty()) eligible = (0 until questionLimit.coerceAtMost(questions.size)).filter { questions[it].difficulty <= maxDifficulty && it !in usedQuestions }
        index = eligible.random()
        usedQuestions.add(index)
        seenQuestions.add(index)
        refreshChallengeProgress()
        val original = questions[index]
        val shuffledOptions = original.options.mapIndexed { optionIndex, option -> optionIndex to option }.shuffled()
        current = original.copy(
            options = shuffledOptions.map { it.second },
            correct = shuffledOptions.indexOfFirst { it.first == original.correct }
        )
        answered++
        val stageInfo = StageCatalog.get(level)
        questionView.text = (if (level % 10 == 0) "👑 نبرد رئیس مرحله $level | ${stageInfo.boss}\n" else "🧭 ${stageInfo.title}\n") + (if (current!!.topic == "ریاضی") "🔢 ریاضی | " else "📚 فارسی | ") + current!!.title
        feedbackView.text = "یکی از جواب‌ها رو انتخاب کن!"; feedbackView.tag = null; nextButton.isEnabled = false
        answers.removeAllViews()
        current!!.options.forEachIndexed { optionIndex, option ->
            val optionButton = Button(this).apply { text = option; setOnClickListener { checkAnswer(optionIndex) } }
            styleGameButton(optionButton, if (optionIndex % 2 == 0) Color.rgb(55,91,79) else Color.rgb(62,101,88), Color.WHITE)
            val params = LinearLayout.LayoutParams(-1,-2)
            params.bottomMargin = (8 * resources.displayMetrics.density).toInt()
            answers.addView(optionButton, params)
        }
    }
    private fun checkAnswer(index: Int) {
        val q = current ?: return
        if (feedbackView.tag == q.title) return
        feedbackView.tag = q.title
        if (index == q.correct) {
            playFeedback(true)
            sceneView.showImpact(true)
            sceneView.showReward()
            streak++
            score++
            correctInStage++
            if (level % 10 == 0) {
                bossHealth = (bossHealth - 1).coerceAtLeast(0)
                sceneView.showBossHit(bossHealth)
            }
            val reward = if (level % 10 == 0) 25 else if (level >= 60) 15 else 10
            val comboBonus = if (streak > 0 && streak % 3 == 0) 5 else 0
            coins += reward + comboBonus
            feedbackView.text = "آفرین قهرمان! 🌟  +${reward + comboBonus} سکه" + (if (comboBonus > 0) " (جایزه زنجیره پاسخ درست!)" else "") + "\n${q.explanation}"
            if (score > highScore) highScore = score
            getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("high_score", highScore).putInt("coins", coins).apply()
        } else {
            wrongQuestions.add(listOf(q.title, q.options[q.correct], q.explanation).joinToString("|||"))
            playFeedback(false)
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
        score = 0; level = 1; coins = 0; answered = 0; correctInStage = 0; streak = 0; bossHealth = 2; playerHearts = 3; usedQuestions.clear(); seenQuestions.clear()
        getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("stage", 1).putInt("coins", 0).apply()
        updateScore(); nextQuestion()
    }
    data class Question(val title: String, val options: List<String>, val correct: Int, val explanation: String, val difficulty: Int = 1, val topic: String = "فارسی")
}


/** Animated hand-drawn adventure scene. Sorena's personalized face will replace
 * the temporary hero design after the family photo is supplied. */
private class DinoSceneView(context: android.content.Context, initialBiome: String, initialDinosaur: String) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var tick = 0f
    private var biome: String = initialBiome
    private var dinosaur: String = initialDinosaur
    private var bossMode = false
    private var impactFrames = 0
    private var impactSuccess = true
    private var victoryFrames = 0
    private var rewardFrames = 0
    private var selectionFrames = 0
    private var bossIntroFrames = 0
    private var bossTitle = "نگهبان باستانی"
    private var bossHitFrames = 0
    private var bossHealthDisplay = 2
    private var bossDefeatFrames = 0
    private var gateFrames = 0
    private var gateWorldTitle = "جهان تازه"
    private var landingFrames = 0
    private var heroActionFrames = 0
    private var heroAction = 0 // 1 = jump, 2 = wave, 3 = friendly dinosaur greeting
    private var dinoFriendFrames = 0
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val scaledX = event.x * 360f / width.coerceAtLeast(1)
            heroAction = when {
                scaledX < 120f -> 1
                scaledX < 240f -> 2
                else -> 3
            }
            heroActionFrames = if (heroAction == 1) 34 else 42
            if (heroAction == 3) dinoFriendFrames = 58
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            invalidate()
            return true
        }
        return event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_CANCEL
    }
    fun showWorldGate(worldTitle: String) {
        gateWorldTitle = worldTitle
        gateFrames = 112
        landingFrames = 0
        invalidate()
    }
    fun showSelection() { selectionFrames = 52; invalidate() }
    fun showBossHit(remainingHealth: Int) {
        bossHealthDisplay = remainingHealth.coerceIn(0,2)
        bossHitFrames = 24
        impactSuccess = true
        impactFrames = 14
        invalidate()
    }
    fun showReward() { rewardFrames = 42; invalidate() }
    fun showImpact(success: Boolean) { impactSuccess = success; impactFrames = 9; invalidate() }
    fun setDinosaur(value: String) { if (dinosaur != value) { dinosaur = value; invalidate() } }
    fun showVictory() { victoryFrames = 70; invalidate() }
    fun showBossDefeat() { victoryFrames = 70; bossDefeatFrames = 70; bossHealthDisplay = 0; bossHitFrames = 0; invalidate() }
    fun setStage(value: String, boss: Boolean, title: String = "نگهبان باستانی") {
        if (biome != value || bossMode != boss) {
            val enteringBoss = boss && !bossMode
            biome = value
            bossMode = boss
            if (enteringBoss) { bossTitle = title; bossIntroFrames = 64 }
            invalidate()
        } else if (boss && bossTitle != title) {
            bossTitle = title
        }
    }
    private fun color(value: Int) { p.color = value; p.style = Paint.Style.FILL }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        canvas.save()
        canvas.scale(w / 360f, h / 230f)
        if (bossIntroFrames > 0) {
            val shake = kotlin.math.sin(tick.toDouble()*2.8).toFloat() * (bossIntroFrames / 64f) * 3.2f
            canvas.translate(shake, 0f)
        }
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
        // Rich vertical sky gradient gives every biome a more cinematic atmosphere.
        val skyBottom = when (biome) {
            "دره آتشفشان" -> Color.rgb(39, 31, 48)
            "غار بلورین" -> Color.rgb(17, 34, 65)
            "قله یخی" -> Color.rgb(83, 151, 185)
            "باتلاق مه‌آلود" -> Color.rgb(42, 78, 76)
            "بیابان استخوان‌ها" -> Color.rgb(143, 91, 67)
            "سرزمین رعد" -> Color.rgb(27, 35, 65)
            "قلمرو باستانی" -> Color.rgb(67, 51, 91)
            else -> Color.rgb(35, 103, 105)
        }
        p.shader = android.graphics.LinearGradient(0f, 0f, 0f, 230f, sky, skyBottom, android.graphics.Shader.TileMode.CLAMP)
        canvas.drawRoundRect(0f,0f,360f,230f,26f,26f,p)
        p.shader = null
        // Soft rays and a halo make the light source visible without heavy image assets.
        val lightX = if (biome == "دره آتشفشان") 270f else 300f
        val lightColor = when (biome) {
            "دره آتشفشان" -> Color.argb(55, 255, 104, 49)
            "قله یخی", "غار بلورین" -> Color.argb(70, 203, 240, 255)
            "سرزمین رعد" -> Color.argb(45, 154, 174, 255)
            else -> Color.argb(58, 255, 225, 151)
        }
        color(lightColor)
        canvas.drawCircle(lightX, 42f, 49f + kotlin.math.sin(tick.toDouble()*0.7).toFloat()*3f, p)
        color(if (biome == "قله یخی" || biome == "غار بلورین") Color.rgb(224,244,255) else Color.rgb(247,205,105))
        canvas.drawCircle(lightX,42f,23f,p)
        // Moving atmospheric motes differ by world: embers, snow, spores or ancient dust.
        val moteColor = when (biome) {
            "دره آتشفشان" -> Color.rgb(255, 137, 65)
            "قله یخی", "غار بلورین" -> Color.rgb(225, 249, 255)
            "باتلاق مه‌آلود", "جنگل زمردی" -> Color.rgb(184, 232, 150)
            "سرزمین رعد" -> Color.rgb(191, 205, 255)
            else -> Color.rgb(255, 225, 167)
        }
        color(Color.argb(175, Color.red(moteColor), Color.green(moteColor), Color.blue(moteColor)))
        for (i in 0..13) {
            val x = (i * 31f + tick * (if (biome == "دره آتشفشان") 18f else 8f)) % 370f
            val y = 18f + ((i * 29f + tick * (if (biome == "قله یخی") 21f else 7f)) % 125f)
            val radius = if (i % 4 == 0) 2.4f else 1.3f
            canvas.drawCircle(x, y, radius, p)
        }

        // Layered distant scenery adds depth to each world without heavy bitmap assets.
        color(Color.argb(75, 20, 42, 48))
        val farMountains = android.graphics.Path().apply {
            moveTo(0f, 142f); lineTo(42f, 83f); lineTo(78f, 124f)
            lineTo(133f, 67f); lineTo(192f, 133f); lineTo(252f, 78f)
            lineTo(315f, 126f); lineTo(360f, 91f); lineTo(360f, 170f); lineTo(0f, 170f); close()
        }
        canvas.drawPath(farMountains,p)
        color(Color.argb(45, 245, 250, 230))
        for (i in 0..2) {
            val x = 35f + i*112f + kotlin.math.sin(tick.toDouble()*0.22+i).toFloat()*5f
            canvas.drawOval(x, 28f+i%2*13f, x+48f, 39f+i%2*13f, p)
            canvas.drawCircle(x+13f, 31f+i%2*13f, 8f, p)
            canvas.drawCircle(x+29f, 27f+i%2*13f, 10f, p)
        }

        val ground = when (biome) {
            "دره آتشفشان" -> Color.rgb(107,62,54)
            "غار بلورین" -> Color.rgb(55,87,112)
            "قله یخی" -> Color.rgb(205,231,236)
            "باتلاق مه‌آلود" -> Color.rgb(67,103,78)
            "بیابان استخوان‌ها" -> Color.rgb(177,132,76)
            "دشت فسیل‌ها" -> Color.rgb(174,151,108)
            "جزیره گمشده" -> Color.rgb(64,139,112)
            "سرزمین رعد" -> Color.rgb(61,76,82)
            "قلمرو باستانی" -> Color.rgb(103,99,91)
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
            "دشت فسیل‌ها" -> {
                color(Color.rgb(220,205,166))
                canvas.drawOval(35f,83f,82f,96f,p)
                canvas.drawCircle(39f,89f,8f,p); canvas.drawCircle(78f,89f,8f,p)
                color(Color.rgb(127,111,82))
                canvas.drawRoundRect(260f,91f,330f,101f,5f,5f,p)
                canvas.drawCircle(260f,96f,8f,p); canvas.drawCircle(330f,96f,8f,p)
            }
            "جزیره گمشده" -> {
                color(Color.rgb(51,145,164)); canvas.drawOval(0f,120f,360f,190f,p)
                color(Color.rgb(112,78,49))
                canvas.drawRoundRect(62f,57f,72f,145f,5f,5f,p)
                val palm = android.graphics.Path().apply { moveTo(67f,62f); lineTo(31f,43f); lineTo(58f,53f); lineTo(54f,25f); lineTo(70f,51f); lineTo(93f,29f); lineTo(78f,58f); lineTo(111f,54f); lineTo(76f,68f); close() }
                color(Color.rgb(38,112,69)); canvas.drawPath(palm,p)
                color(Color.rgb(112,78,49)); canvas.drawRoundRect(294f,71f,302f,145f,4f,4f,p)
                canvas.drawCircle(298f,67f,21f,p)
                color(Color.rgb(43,128,73)); canvas.drawCircle(283f,60f,14f,p); canvas.drawCircle(311f,57f,15f,p)
            }
            "سرزمین رعد" -> {
                color(Color.rgb(52,61,83))
                canvas.drawOval(28f,34f,124f,78f,p); canvas.drawOval(77f,22f,170f,77f,p); canvas.drawOval(126f,37f,210f,79f,p)
                color(Color.rgb(255,220,91))
                val bolt = android.graphics.Path().apply { moveTo(151f,70f); lineTo(132f,105f); lineTo(151f,101f); lineTo(139f,132f); lineTo(178f,88f); lineTo(158f,94f); close() }
                canvas.drawPath(bolt,p)
                p.color = Color.argb(160,220,235,255); p.style = Paint.Style.STROKE; p.strokeWidth = 2f
                canvas.drawLine(248f,42f,235f,63f,p); canvas.drawLine(235f,63f,246f,59f,p); p.style = Paint.Style.FILL
            }
            "قلمرو باستانی" -> {
                color(Color.rgb(139,126,105))
                for (i in 0..2) {
                    val x = 35f + i*116f
                    canvas.drawRoundRect(x,62f,x+19f,145f,4f,4f,p)
                    canvas.drawRect(x-5f,58f,x+24f,66f,p)
                    canvas.drawRect(x-5f,140f,x+24f,148f,p)
                }
                color(Color.rgb(185,163,125))
                canvas.drawRect(25f,54f,280f,62f,p)
            }
            else -> {
                color(Color.rgb(105,75,73)); val mountain=android.graphics.Path().apply { moveTo(210f,145f); lineTo(270f,45f); lineTo(330f,145f); close() }; canvas.drawPath(mountain,p)
                if (biome == "جنگل زمردی" || biome == "جزیره گمشده") {
                    color(Color.rgb(31,91,65))
                    for (i in 0..3) { val x=18f+i*92f; canvas.drawRect(x,92f,x+8f,145f,p); canvas.drawCircle(x+4f,88f,22f,p) }
                }
            }
        }
        // Signature animated landmarks make each region visually recognizable.
        when (biome) {
            "دره آتشفشان" -> {
                val flow = (tick * 22f) % 70f
                color(Color.rgb(255,104,45))
                p.style = Paint.Style.STROKE; p.strokeWidth = 5f
                canvas.drawLine(248f,119f,270f,150f,p)
                canvas.drawLine(270f,150f,302f,174f,p)
                p.style = Paint.Style.FILL
                color(Color.rgb(255,194,75))
                for (i in 0..4) canvas.drawCircle(250f + ((i*17f+flow)%62f), 118f+(i%2)*8f, 2.2f,p)
            }
            "جنگل زمردی" -> {
                color(Color.argb(210,255,231,123))
                for (i in 0..5) {
                    val x=24f+((i*57f+tick*13f)%315f)
                    val y=54f+(i%3)*23f+kotlin.math.sin(tick.toDouble()+i).toFloat()*5f
                    canvas.drawCircle(x,y,2.2f+(i%2),p)
                }
            }
            "جزیره گمشده" -> {
                color(Color.argb(130,172,239,231))
                p.style=Paint.Style.STROKE; p.strokeWidth=2f
                val wave=(tick*12f)%24f
                for(i in 0..2) canvas.drawArc(12f+i*112f,132f+wave%9f,74f+i*88f,148f+wave%9f,190f,155f,false,p)
                p.style=Paint.Style.FILL
            }
            "باتلاق مه‌آلود" -> {
                color(Color.argb(155,164,218,139))
                for(i in 0..3) {
                    val x=44f+i*88f+kotlin.math.sin(tick.toDouble()*0.7+i).toFloat()*5f
                    val y=139f-((tick*9f+i*21f)%34f)
                    canvas.drawCircle(x,y,2.5f+(i%2),p)
                }
            }
            "قلمرو باستانی" -> {
                color(Color.argb(150,255,215,120))
                for(i in 0..2) {
                    val x=42f+i*116f
                    val pulse=1.5f+kotlin.math.sin(tick.toDouble()*1.8+i).toFloat()*0.8f
                    p.style=Paint.Style.STROKE; p.strokeWidth=1.5f
                    canvas.drawCircle(x+9f,103f,pulse+3f,p)
                    p.style=Paint.Style.FILL
                    canvas.drawCircle(x+9f,103f,pulse,p)
                }
            }
            else -> Unit
        }

        if (biome == "باتلاق مه‌آلود") {
            color(Color.argb(65,230,245,220))
            for (i in 0..3) canvas.drawOval(i*92f-20f,75f,i*92f+95f,112f,p)
        }
        if (biome == "قله یخی" || biome == "غار بلورین") {
            color(Color.argb(180,255,255,255))
            for (i in 0..9) { val x=(i*37f+tick*13f)%350f; val y=(i*23f+tick*8f)%150f; canvas.drawCircle(x,y,1.8f,p) }
        }

        // Foreground plants, stones and tracks make the landscape feel inhabited.
        val foliage = when (biome) {
            "دره آتشفشان" -> Color.rgb(91, 48, 39)
            "قله یخی", "غار بلورین" -> Color.rgb(128, 183, 199)
            "بیابان استخوان‌ها" -> Color.rgb(125, 91, 55)
            else -> Color.rgb(37, 91, 61)
        }
        color(foliage)
        for (i in 0..5) {
            val x = 12f + i*67f
            val sway = kotlin.math.sin(tick.toDouble()*1.1+i).toFloat()*3f
            canvas.drawRoundRect(x, 150f, x+4f, 178f, 2f, 2f, p)
            val leaf1 = android.graphics.Path().apply {
                moveTo(x+2f, 165f); lineTo(x-9f+sway, 153f); lineTo(x+3f, 158f); close()
            }
            val leaf2 = android.graphics.Path().apply {
                moveTo(x+3f, 160f); lineTo(x+13f+sway, 147f); lineTo(x+4f, 154f); close()
            }
            canvas.drawPath(leaf1,p); canvas.drawPath(leaf2,p)
        }
        color(Color.argb(100, 34, 39, 35))
        for (i in 0..4) {
            val x = 28f + i*79f
            canvas.drawOval(x, 171f, x+17f, 178f, p)
        }
        // A soft atmospheric glow changes with the region's palette.
        val glowColor = when (biome) {
            "دره آتشفشان" -> Color.argb(24, 255, 104, 45)
            "قله یخی", "غار بلورین" -> Color.argb(35, 185, 231, 255)
            "سرزمین رعد" -> Color.argb(22, 185, 190, 255)
            else -> Color.argb(20, 255, 227, 151)
        }
        color(glowColor)
        canvas.drawOval(115f, 22f, 270f, 178f, p)

        // Distinct rival creature appears opposite Sorena during boss encounters.
        if (bossMode) {
            val enemyRecoil = if (bossHitFrames > 0) kotlin.math.sin((24 - bossHitFrames).toDouble()*Math.PI/3).toFloat() * (bossHitFrames/24f) * 13f else 0f
            val enemyBob = kotlin.math.sin(tick.toDouble()*0.9).toFloat()*4f
            val enemyColor = when (biome) {
                "دره آتشفشان" -> Color.rgb(174,65,48)
                "قله یخی", "غار بلورین" -> Color.rgb(80,151,190)
                "باتلاق مه‌آلود" -> Color.rgb(91,119,76)
                "بیابان استخوان‌ها" -> Color.rgb(164,117,75)
                "سرزمین رعد" -> Color.rgb(91,85,139)
                else -> Color.rgb(130,76,69)
            }
            canvas.save()
            val defeatProgress = if (bossDefeatFrames > 0) (70 - bossDefeatFrames) / 70f else 0f
            canvas.translate(91f + enemyRecoil, 132f+enemyBob + defeatProgress*22f)
            canvas.rotate(defeatProgress*48f, 0f, 20f)
            canvas.scale(0.88f*(1f-defeatProgress*0.16f),0.88f*(1f-defeatProgress*0.16f))
            // Ground shadow and heavy body
            color(Color.argb(75,10,17,22)); canvas.drawOval(-52f,30f,52f,43f,p)
            color(enemyColor); canvas.drawOval(-43f,-28f,34f,29f,p)
            // Long tail and raised neck
            val enemyTail=android.graphics.Path().apply {
                moveTo(-38f,-8f); lineTo(-78f,-29f); lineTo(-63f,4f); lineTo(-39f,13f); close()
            }
            canvas.drawPath(enemyTail,p)
            canvas.drawRoundRect(14f,-52f,37f,9f,10f,10f,p)
            canvas.drawOval(19f,-65f,59f,-29f,p)
            // Two strong legs
            color(Color.rgb((Color.red(enemyColor)*0.78f).toInt(),(Color.green(enemyColor)*0.78f).toInt(),(Color.blue(enemyColor)*0.78f).toInt()))
            canvas.drawRoundRect(-26f,17f,-12f,43f,5f,5f,p)
            canvas.drawRoundRect(13f,16f,27f,43f,5f,5f,p)
            canvas.drawRoundRect(-34f,38f,-7f,44f,3f,3f,p)
            canvas.drawRoundRect(7f,38f,34f,44f,3f,3f,p)
            // Jagged back plates and crown-like horns
            color(if (biome == "قله یخی" || biome == "غار بلورین") Color.rgb(199,244,255) else Color.rgb(255,174,83))
            for (j in 0..4) {
                val x = -25f+j*13f
                val spike=android.graphics.Path().apply {
                    moveTo(x,-19f); lineTo(x+7f,-43f-(j%2)*6f); lineTo(x+14f,-18f); close()
                }
                canvas.drawPath(spike,p)
            }
            val horn=android.graphics.Path().apply {
                moveTo(39f,-56f); lineTo(49f,-79f); lineTo(52f,-53f); close()
            }
            canvas.drawPath(horn,p)
            // Fierce eye and mouth
            color(Color.rgb(255,236,190)); canvas.drawCircle(49f,-51f,5f,p)
            color(Color.rgb(32,27,29)); canvas.drawCircle(51f,-51f,2.4f,p)
            p.style=Paint.Style.STROKE; p.strokeWidth=2.4f; p.color=Color.rgb(48,27,27)
            canvas.drawArc(38f,-43f,62f,-30f,8f,105f,false,p)
            p.style=Paint.Style.FILL
            color(Color.rgb(255,220,125))
            for(j in 0..2) canvas.drawCircle(31f+j*10f,-24f,1.8f,p)
            canvas.restore()
        }

        // animated dinosaur
        val motionSpeed = when (dinosaur) {
            "رپتور سایه" -> 1.65f
            "پتروسور آسمانی" -> 1.42f
            "تی‌رکس آتشین" -> 0.78f
            "استگوسور برگ‌تیغ" -> 0.72f
            "تریسراتوپس یخی" -> 0.92f
            "آنکیلوسور طلایی", "براکیوسور غول‌پیکر" -> 0.62f
            else -> 1f
        }
        val bob = kotlin.math.sin(tick.toDouble()*motionSpeed).toFloat() * when (dinosaur) {
            "رپتور سایه", "پتروسور آسمانی" -> 8f
            "آنکیلوسور طلایی", "براکیوسور غول‌پیکر" -> 2.5f
            else -> 5f
        }
        val bossShake = if (impactFrames > 0 && impactSuccess) kotlin.math.sin(impactFrames.toDouble() * 2.4).toFloat() * 5f else 0f
        // Ground shadow and species-specific idle motion
        color(Color.argb(65, 20, 28, 30)); canvas.drawOval(185f, 151f, 286f, 166f, p)
        val breathing = 1f + kotlin.math.sin(tick.toDouble() * 1.35).toFloat() * 0.025f
        val tailSwing = kotlin.math.sin(tick.toDouble() * motionSpeed * 1.8).toFloat() * when (dinosaur) {
            "رپتور سایه" -> 19f
            "آنکیلوسور طلایی", "براکیوسور غول‌پیکر" -> 7f
            "پتروسور آسمانی" -> 16f
            "استگوسور برگ‌تیغ" -> 10f
            else -> 12f
        }
        val stepSwing = kotlin.math.sin(tick.toDouble() * motionSpeed * 2.4).toFloat() * 17f
        canvas.save(); canvas.translate(235f + bossShake, 130f+bob)
        if (bossMode) canvas.scale(1.42f, 1.42f)
        if (impactFrames > 0 && impactSuccess) canvas.scale(1f, 0.94f)
        canvas.scale(breathing, 1f / breathing)
        if (bossMode) {
            val pulse = kotlin.math.sin(tick.toDouble()*2.0).toFloat()
            p.style = Paint.Style.STROKE; p.strokeWidth = 3f
            p.color = Color.argb(105, 255, 90, 65)
            canvas.drawCircle(0f, -5f, 53f + pulse*4f, p)
            p.strokeWidth = 1.5f
            p.color = Color.argb(75, 255, 202, 105)
            canvas.drawOval(-61f, 20f, 61f, 39f + pulse*2f, p)
            p.style = Paint.Style.FILL
            // Rotating embers orbit the boss; icy bosses use bright blue sparks.
            val aura = if (biome == "قله یخی" || biome == "غار بلورین") Color.rgb(174,235,255) else Color.rgb(255,157,72)
            color(aura)
            for (i in 0..7) {
                val angle = tick*0.075f + i*0.785f
                val radius = 57f + kotlin.math.sin(tick.toDouble()*0.8+i).toFloat()*4f
                val sx = kotlin.math.cos(angle.toDouble()).toFloat()*radius
                val sy = -7f + kotlin.math.sin(angle.toDouble()).toFloat()*radius*0.58f
                canvas.drawCircle(sx, sy, if (i%2==0) 3.2f else 2f, p)
            }
        }
        color(when (dinosaur) {
            "تی‌رکس آتشین" -> Color.rgb(220,82,42)
            "تریسراتوپس یخی" -> Color.rgb(119,194,220)
            "رپتور سایه" -> Color.rgb(70,65,105)
            "آنکیلوسور طلایی" -> Color.rgb(218,169,48)
            "استگوسور برگ‌تیغ" -> Color.rgb(76,145,73)
            "پتروسور آسمانی" -> Color.rgb(117,105,183)
            "براکیوسور غول‌پیکر" -> Color.rgb(166,112,72)
            else -> if (bossMode) Color.rgb(153,55,48) else Color.rgb(49,117,67)
        })
        canvas.drawOval(-42f,-30f,38f,25f,p)
        canvas.drawCircle(27f,-28f,19f,p); canvas.drawOval(27f,-17f,65f,-4f,p)

        // Polished character pass: shaded belly, layered skin, expressive face and limbs.
        p.shader = android.graphics.LinearGradient(
            -5f, -5f, 18f, 24f,
            intArrayOf(Color.argb(225,255,239,190), Color.argb(220,190,143,91)),
            null, android.graphics.Shader.TileMode.CLAMP
        )
        canvas.drawOval(-22f,-2f,25f,22f,p)
        p.shader = null
        // Soft contour gives the body a more dimensional illustrated silhouette.
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.2f
        p.color = Color.argb(155,24,35,32)
        canvas.drawOval(-42f,-30f,38f,25f,p)
        canvas.drawCircle(27f,-28f,19f,p)
        canvas.drawOval(27f,-17f,65f,-4f,p)
        p.style = Paint.Style.FILL
        // Individual scales catch the light along the back and shoulder.
        for (i in 0..4) {
            val sx = -27f + i*12f
            color(Color.argb(105,255,238,172))
            canvas.drawOval(sx,-23f,sx+5f,-18f,p)
            color(Color.argb(75,20,45,34))
            canvas.drawCircle(sx+2f,-11f,1.5f,p)
        }
        // Tiny forearm with curved claws.
        color(Color.rgb(38,91,54))
        val arm = android.graphics.Path().apply {
            moveTo(2f,-3f); quadTo(12f,0f,17f,8f); quadTo(10f,12f,4f,7f); close()
        }
        canvas.drawPath(arm,p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.8f
        p.color = Color.rgb(238,220,170)
        canvas.drawLine(7f,7f,4f,11f,p)
        canvas.drawLine(12f,7f,10f,11f,p)
        p.style = Paint.Style.FILL
        // Eye with iris, twin catchlights and a confident brow.
        color(Color.rgb(255,249,220)); canvas.drawCircle(34f,-34f,6.2f,p)
        color(Color.rgb(48,75,54)); canvas.drawCircle(35.5f,-34f,3.2f,p)
        color(Color.WHITE); canvas.drawCircle(36.5f,-35.2f,1.25f,p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.2f
        p.color = Color.argb(220,25,42,34)
        canvas.drawLine(28f,-42f,40f,-40f,p)
        p.strokeWidth = 1.5f
        p.color = Color.rgb(65,42,35)
        canvas.drawLine(42f,-8f,58f,-8f,p)
        p.style = Paint.Style.FILL
        color(Color.rgb(46,37,31)); canvas.drawCircle(57f,-13f,1.7f,p)
        color(Color.argb(80,255,255,255)); canvas.drawOval(-28f,-26f,-9f,-21f,p)

        // Tail sways independently from the body
        canvas.save(); canvas.rotate(tailSwing, -38f, -12f)
        val tail=android.graphics.Path().apply { moveTo(-38f,-15f); lineTo(-76f,-31f); lineTo(-52f,0f); close() }
        canvas.drawPath(tail,p); canvas.restore()
        when (dinosaur) {
            "تی‌رکس آتشین" -> { color(Color.rgb(255,177,49)); for (i in 0..3) { val flame=android.graphics.Path().apply { moveTo(-30f+i*16f,-28f); lineTo(-24f+i*16f,-48f-(i%2)*7f); lineTo(-16f+i*16f,-27f); close() }; canvas.drawPath(flame,p) } }
            "تریسراتوپس یخی" -> { color(Color.rgb(220,248,255)); for (i in 0..2) { val horn=android.graphics.Path().apply { moveTo(18f+i*12f,-39f); lineTo(23f+i*12f,-57f); lineTo(28f+i*12f,-37f); close() }; canvas.drawPath(horn,p) } }
            "رپتور سایه" -> { color(Color.rgb(35,31,57)); val crest=android.graphics.Path().apply { moveTo(-18f,-25f); lineTo(-29f,-47f); lineTo(-7f,-32f); close() }; canvas.drawPath(crest,p) }
            "آنکیلوسور طلایی" -> { color(Color.rgb(255,218,91)); for (i in 0..3) canvas.drawCircle(-28f+i*17f,-31f,5f,p); canvas.drawCircle(-68f,-14f,8f,p) }
            "استگوسور برگ‌تیغ" -> {
                color(Color.rgb(229,115,74))
                for (i in 0..4) {
                    val plate = android.graphics.Path().apply {
                        moveTo(-31f+i*14f,-23f); lineTo(-25f+i*14f,-45f-(i%2)*5f); lineTo(-17f+i*14f,-22f); close()
                    }
                    canvas.drawPath(plate,p)
                }
            }
            "پتروسور آسمانی" -> {
                color(Color.rgb(78,61,143))
                val leftWing = android.graphics.Path().apply { moveTo(-17f,-12f); lineTo(-53f,-49f); lineTo(-39f,-8f); close() }
                val rightWing = android.graphics.Path().apply { moveTo(4f,-12f); lineTo(45f,-52f); lineTo(32f,-5f); close() }
                canvas.drawPath(leftWing,p); canvas.drawPath(rightWing,p)
                color(Color.rgb(239,205,118)); canvas.drawCircle(45f,-43f,3f,p)
            }
            "براکیوسور غول‌پیکر" -> {
                color(Color.rgb(126,79,51))
                canvas.drawRoundRect(14f,-68f,28f,4f,7f,7f,p)
                canvas.drawCircle(27f,-69f,10f,p)
                color(Color.rgb(230,185,126)); canvas.drawCircle(32f,-72f,2f,p)
            }
        }
        color(Color.WHITE); canvas.drawCircle(34f,-33f,5f,p); color(Color.BLACK); canvas.drawCircle(36f,-33f,2f,p)
        if (bossMode) {
            color(Color.rgb(255, 205, 67))
            val crown = android.graphics.Path().apply { moveTo(5f,-51f); lineTo(9f,-65f); lineTo(20f,-55f); lineTo(29f,-70f); lineTo(38f,-54f); lineTo(47f,-64f); lineTo(48f,-48f); close() }
            canvas.drawPath(crown,p)
        }
        // Alternating feet make each dinosaur feel alive
        color(when (dinosaur) {
            "تی‌رکس آتشین" -> Color.rgb(135,54,34)
            "تریسراتوپس یخی" -> Color.rgb(70,139,166)
            "رپتور سایه" -> Color.rgb(39,35,62)
            "آنکیلوسور طلایی" -> Color.rgb(150,111,30)
            "استگوسور برگ‌تیغ" -> Color.rgb(48,105,48)
            "پتروسور آسمانی" -> Color.rgb(74,61,128)
            "براکیوسور غول‌پیکر" -> Color.rgb(111,73,49)
            else -> Color.rgb(36,88,54)
        })
        canvas.save(); canvas.rotate(stepSwing, -20f, 8f); canvas.drawRoundRect(-27f,8f,-15f,43f,6f,6f,p); canvas.restore()
        canvas.save(); canvas.rotate(-stepSwing, 15f, 8f); canvas.drawRoundRect(12f,8f,24f,43f,6f,6f,p); canvas.restore()
        // Small jaw and nostril details
        color(Color.rgb(35,32,30)); canvas.drawCircle(53f,-12f,1.8f,p)
        p.color = Color.WHITE; p.strokeWidth = 1.4f
        canvas.drawLine(37f,-5f,54f,-5f,p)
        canvas.restore()

        // A small native dinosaur wanders in the background of each biome.
        val habitatDino = when (biome) {
            "جنگل زمردی" -> "استگوسور برگ‌تیغ"
            "دره آتشفشان" -> "تی‌رکس آتشین"
            "غار بلورین" -> "تریسراتوپس یخی"
            "دشت فسیل‌ها" -> "آنکیلوسور طلایی"
            "جزیره گمشده" -> "براکیوسور غول‌پیکر"
            "قله یخی" -> "تریسراتوپس یخی"
            "باتلاق مه‌آلود" -> "رپتور سایه"
            "بیابان استخوان‌ها" -> "آنکیلوسور طلایی"
            "سرزمین رعد" -> "پتروسور آسمانی"
            else -> "رپتور سایه"
        }
        val encounter = ((kotlin.math.sin(tick.toDouble()*0.38)+1.0)*0.5).toFloat()
        val habitatX = when (habitatDino) {
            "رپتور سایه" -> 28f + ((kotlin.math.sin(tick.toDouble()*2.8)+1.0)*0.5).toFloat()*62f
            "پتروسور آسمانی" -> 38f + encounter*35f
            else -> 34f + encounter*39f
        }
        val habitatBob = kotlin.math.sin(tick.toDouble()*if (habitatDino == "پتروسور آسمانی") 3.8 else 2.2).toFloat()*
            (if (habitatDino == "پتروسور آسمانی") 7f else 2f+encounter*2f)
        val habitatColor = when (habitatDino) {
            "استگوسور برگ‌تیغ" -> Color.rgb(78,143,78)
            "تی‌رکس آتشین" -> Color.rgb(190,76,45)
            "تریسراتوپس یخی" -> Color.rgb(107,177,204)
            "آنکیلوسور طلایی" -> Color.rgb(176,139,58)
            "براکیوسور غول‌پیکر" -> Color.rgb(137,101,70)
            "پتروسور آسمانی" -> Color.rgb(113,105,171)
            else -> Color.rgb(76,72,103)
        }
        canvas.save()
        canvas.translate(habitatX,174f+habitatBob)
        canvas.scale(0.42f,0.42f)
        color(Color.argb(65,15,24,28)); canvas.drawOval(-40f,22f,42f,31f,p)
        color(habitatColor); canvas.drawOval(-28f,-12f,22f,18f,p)
        canvas.drawCircle(23f,-13f,12f,p)
        val habitatTail = android.graphics.Path().apply {
            moveTo(-25f,-5f); lineTo(-57f,-22f); lineTo(-43f,5f); close()
        }
        canvas.drawPath(habitatTail,p)
        when (habitatDino) {
            "استگوسور برگ‌تیغ" -> {
                color(Color.rgb(226,135,83))
                for (i in 0..3) {
                    val plate=android.graphics.Path().apply {
                        moveTo(-22f+i*12f,-9f); lineTo(-17f+i*12f,-31f); lineTo(-10f+i*12f,-8f); close()
                    }
                    canvas.drawPath(plate,p)
                }
            }
            "تی‌رکس آتشین" -> {
                color(Color.rgb(255,176,62))
                for (i in 0..2) canvas.drawCircle(-12f+i*12f,-13f,3.5f,p)
            }
            "تریسراتوپس یخی" -> {
                color(Color.rgb(221,246,255))
                canvas.drawCircle(17f,-26f,11f,p)
                canvas.drawLine(23f,-20f,34f,-34f,p)
                canvas.drawLine(16f,-22f,12f,-36f,p)
            }
            "آنکیلوسور طلایی" -> {
                color(Color.rgb(245,207,93))
                for (i in 0..3) canvas.drawCircle(-20f+i*11f,-13f,3f,p)
                canvas.drawCircle(-48f,-5f,6f,p)
            }
            "پتروسور آسمانی" -> {
                color(Color.rgb(76,61,139))
                val wing=android.graphics.Path().apply {
                    moveTo(-4f,-7f); lineTo(-31f,-37f); lineTo(-22f,0f); close()
                }
                canvas.drawPath(wing,p)
            }
            else -> {
                color(Color.rgb(40,38,57))
                canvas.drawCircle(8f,-26f,4f,p)
                canvas.drawCircle(-5f,-27f,4f,p)
            }
        }
        color(Color.WHITE); canvas.drawCircle(27f,-16f,2.5f,p)
        color(Color.BLACK); canvas.drawCircle(28f,-16f,1.2f,p)
        color(habitatColor)
        val habitatStride = kotlin.math.sin(tick.toDouble()*3.4).toFloat()*5f
        canvas.save(); canvas.rotate(habitatStride,-15f,12f)
        canvas.drawRoundRect(-18f,12f,-11f,27f,3f,3f,p); canvas.restore()
        canvas.save(); canvas.rotate(-habitatStride,7f,12f)
        canvas.drawRoundRect(7f,12f,14f,27f,3f,3f,p); canvas.restore()

        // Signature actions make each local species recognizable at a glance.
        when (habitatDino) {
            "پتروسور آسمانی" -> {
                val flap = kotlin.math.sin(tick.toDouble()*5.5).toFloat()*17f
                p.style = Paint.Style.STROKE; p.strokeWidth = 3f
                p.color = Color.rgb(224,211,255)
                canvas.drawLine(-2f,-8f,-28f,-27f-flap,p)
                canvas.drawLine(-2f,-8f,26f,-29f+flap,p)
                p.style = Paint.Style.FILL
            }
            "تی‌رکس آتشین" -> {
                val roar = kotlin.math.sin(tick.toDouble()*1.7).toFloat()
                if (roar > 0.72f) {
                    color(Color.rgb(65,25,20))
                    canvas.drawOval(26f,-12f,39f,-3f-roar*3f,p)
                    p.style = Paint.Style.STROKE; p.strokeWidth = 1.6f
                    p.color = Color.argb(150,255,177,83)
                    canvas.drawCircle(34f,-8f,13f+(roar-0.72f)*20f,p)
                    p.style = Paint.Style.FILL
                    color(Color.rgb(255,191,93))
                    canvas.drawText("!",43f,-28f,p)
                }
            }
            "رپتور سایه" -> {
                val dash = kotlin.math.sin(tick.toDouble()*2.8).toFloat()
                p.style = Paint.Style.STROKE; p.strokeWidth = 2f
                p.color = Color.argb(120,196,190,255)
                canvas.drawLine(-38f,22f,-49f-dash*7f,22f,p)
                canvas.drawLine(-31f,28f,-41f-dash*5f,28f,p)
                p.style = Paint.Style.FILL
            }
            "استگوسور برگ‌تیغ" -> {
                val swing = kotlin.math.sin(tick.toDouble()*2.1).toFloat()*14f
                p.style = Paint.Style.STROKE; p.strokeWidth = 3f
                p.color = Color.rgb(228,147,91)
                canvas.drawLine(-26f,-4f,-47f+swing,-18f,p)
                p.style = Paint.Style.FILL
            }
            "تریسراتوپس یخی" -> {
                val glint = (kotlin.math.sin(tick.toDouble()*3.2).toFloat()*0.5f+0.5f)
                color(Color.argb((90+glint*140f).toInt(),230,250,255))
                canvas.drawCircle(17f,-29f,2f+glint*2f,p)
            }
            "براکیوسور غول‌پیکر" -> {
                val neck = kotlin.math.sin(tick.toDouble()*0.7).toFloat()*5f
                color(Color.rgb(137,101,70))
                canvas.drawLine(18f,-17f,22f,-37f+neck,p)
                canvas.drawCircle(22f,-39f+neck,7f,p)
            }
            "آنکیلوسور طلایی" -> {
                val tail = kotlin.math.sin(tick.toDouble()*2.6).toFloat()*9f
                color(Color.rgb(245,207,93))
                canvas.drawCircle(-48f+tail,-7f,7f,p)
                canvas.drawCircle(-48f+tail,-7f,3f,p)
            }
        }
        canvas.restore()

        // Friendly encounter: the local dinosaur approaches Sorena, pauses, then
        // trots back into its habitat. A heart bubble appears at the closest point.
        if (encounter > 0.78f) {
            val bubbleAlpha = ((encounter-0.78f)/0.22f*230f).toInt().coerceIn(0,230)
            val pulse = kotlin.math.sin(tick.toDouble()*5.0).toFloat()*1.5f
            color(Color.argb(bubbleAlpha,255,248,220))
            canvas.drawRoundRect(habitatX-10f,139f+pulse,habitatX+13f,156f+pulse,7f,7f,p)
            color(Color.argb(bubbleAlpha,219,83,91))
            p.textAlign = Paint.Align.CENTER
            p.textSize = 12f
            p.typeface = Typeface.create("sans-serif-bold",Typeface.BOLD)
            canvas.drawText("♥",habitatX+1f,152f+pulse,p)
            p.textAlign = Paint.Align.LEFT
        } else if (encounter < 0.18f) {
            color(Color.argb(150,255,231,165))
            canvas.drawCircle(habitatX+17f,153f,1.8f,p)
            canvas.drawCircle(habitatX+24f,148f,1.2f,p)
        }

        // A right-side tap invites the habitat dinosaur to greet Sorena.
        if (dinoFriendFrames > 0) {
            val friendProgress = 1f - dinoFriendFrames / 58f
            val friendPulse = kotlin.math.sin(tick.toDouble()*7.0).toFloat()
            val alpha = (255f * (1f - friendProgress*0.18f)).toInt().coerceIn(0,255)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = Color.argb(alpha,255,224,132)
            canvas.drawCircle(habitatX+4f,145f,12f+friendProgress*9f+friendPulse*2f,p)
            p.style = Paint.Style.FILL
            color(Color.argb(alpha,255,244,204))
            p.textAlign = Paint.Align.CENTER
            p.textSize = 10f
            p.typeface = Typeface.create("sans-serif-bold",Typeface.BOLD)
            canvas.drawText("سلام دوست من!",habitatX+4f,126f-friendPulse*2f,p)
            p.textAlign = Paint.Align.LEFT
            color(Color.argb(alpha,245,190,75))
            canvas.drawCircle(habitatX-10f,137f,2.2f,p)
            canvas.drawCircle(habitatX+18f,133f,1.8f,p)
            dinoFriendFrames--
            invalidate()
        }

        // Sorena's young explorer avatar: richer silhouette, layered outfit and lively scarf.
        val run = kotlin.math.sin(tick.toDouble()*1.7).toFloat()*4f
        val idleJump = kotlin.math.max(0f, kotlin.math.sin(tick.toDouble()*0.72).toFloat()) * 4f
        val actionProgress = if (heroActionFrames > 0) 1f - heroActionFrames / (if (heroAction == 1) 34f else 42f) else 0f
        val actionJump = if (heroAction == 1 && heroActionFrames > 0)
            kotlin.math.sin(actionProgress * Math.PI).toFloat() * 43f else 0f
        val jump = idleJump + actionJump
        val stride = kotlin.math.sin(tick.toDouble()*2.2*motionSpeed).toFloat()*
            (if (heroAction == 1 && heroActionFrames > 0) 19f else 13f)
        canvas.save(); canvas.translate(95f, 145f+run-jump)
        color(Color.argb(65,18,28,30)); canvas.drawOval(-25f,38f,27f,48f,p)
        // Backpack, straps and rolled expedition bedroll
        color(Color.rgb(151,82,39)); canvas.drawRoundRect(-27f,-25f,-13f,13f,6f,6f,p)
        color(Color.rgb(218,151,76)); canvas.drawRoundRect(-29f,-28f,-12f,-18f,4f,4f,p)
        color(Color.rgb(245,174,52)); canvas.drawRoundRect(-15f,-25f,14f,-18f,3f,3f,p)
        // Face and hair
        color(Color.rgb(244,190,142)); canvas.drawCircle(0f,-49f,19f,p)
        color(Color.rgb(70,47,35)); canvas.drawOval(-19f,-69f,18f,-49f,p)
        canvas.drawOval(-19f,-57f,-13f,-39f,p)
        // Explorer cap with bright front badge
        color(Color.rgb(36,78,91)); canvas.drawArc(-21f,-74f,21f,-47f,180f,180f,true,p)
        canvas.drawRoundRect(-22f,-61f,20f,-55f,4f,4f,p)
        color(Color.rgb(255,195,66)); canvas.drawCircle(0f,-63f,4f,p)
        // Eyes, smile and cheek highlight
        color(Color.rgb(53,42,37)); canvas.drawCircle(-7f,-49f,2f,p); canvas.drawCircle(7f,-49f,2f,p)
        p.color=Color.rgb(135,72,61); p.style=Paint.Style.STROKE; p.strokeWidth=1.5f
        canvas.drawArc(-6f,-46f,7f,-38f,15f,145f,false,p); p.style=Paint.Style.FILL
        color(Color.argb(90,255,126,112)); canvas.drawCircle(-12f,-42f,3f,p)
        // Layered blue expedition jacket with gold piping
        color(Color.rgb(23,75,126)); canvas.drawRoundRect(-18f,-30f,18f,18f,9f,9f,p)
        color(Color.rgb(70,151,204)); canvas.drawRoundRect(-13f,-28f,13f,13f,6f,6f,p)
        color(Color.rgb(255,190,65)); canvas.drawRect(-2f,-26f,2f,11f,p)
        canvas.drawCircle(0f,-12f,2f,p); canvas.drawCircle(0f,-2f,2f,p)
        // Fluttering scarf tail
        color(Color.rgb(236,91,58))
        val scarf = android.graphics.Path().apply {
            moveTo(10f,-27f); lineTo(27f,-22f); lineTo(35f,-12f + kotlin.math.sin(tick.toDouble()*2.5).toFloat()*5f)
            lineTo(22f,-15f); lineTo(13f,-18f); close()
        }
        canvas.drawPath(scarf,p)
        // Arms swing with the running cycle
        p.color=Color.rgb(244,190,142); p.style=Paint.Style.STROKE; p.strokeWidth=7f; p.strokeCap=Paint.Cap.ROUND
        val waving = heroAction == 2 && heroActionFrames > 0
        val waveAngle = if (waving) kotlin.math.sin(tick.toDouble()*1.25).toFloat()*15f else 0f
        canvas.drawLine(-15f,-17f,-25f+stride*0.45f,-2f,p)
        if (waving) {
            canvas.save()
            canvas.rotate(-125f + waveAngle,15f,-17f)
            canvas.drawLine(15f,-17f,15f,-39f,p)
            canvas.restore()
        } else {
            canvas.drawLine(15f,-17f,27f-stride*0.45f,-4f,p)
        }
        // Gloves
        p.style=Paint.Style.FILL; color(Color.rgb(255,190,65))
        canvas.drawCircle(-25f+stride*0.45f,-2f,4f,p)
        if (waving) canvas.drawCircle(15f,-39f,4.5f,p) else canvas.drawCircle(27f-stride*0.45f,-4f,4f,p)
        // Trousers, articulated legs and sturdy explorer boots
        p.color=Color.rgb(35,55,72); p.style=Paint.Style.STROKE; p.strokeWidth=8f
        canvas.drawLine(-7f,13f,-9f+stride,37f,p); canvas.drawLine(7f,13f,9f-stride,37f,p)
        p.style=Paint.Style.FILL; color(Color.rgb(28,38,48))
        canvas.drawRoundRect(-18f,34f+stride*0.18f,-3f,44f+stride*0.18f,4f,4f,p)
        canvas.drawRoundRect(3f,34f-stride*0.18f,18f,44f-stride*0.18f,4f,4f,p)
        color(Color.rgb(255,190,65))
        canvas.drawRect(-17f,37f+stride*0.18f,-4f,40f+stride*0.18f,p)
        canvas.drawRect(4f,37f-stride*0.18f,17f,40f-stride*0.18f,p)
        canvas.restore()
        if (heroActionFrames > 0) {
            val fade = (heroActionFrames / 42f).coerceIn(0f,1f)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = Color.argb((175f*fade).toInt(),255,220,117)
            if (heroAction == 1) canvas.drawOval(62f,176f,128f,190f,p)
            else {
                canvas.drawCircle(95f,88f,35f+(1f-fade)*13f,p)
                p.style = Paint.Style.FILL
                p.textAlign = Paint.Align.CENTER
                p.textSize = 11f
                p.color = Color.argb((230f*fade).toInt(),255,238,172)
                canvas.drawText("سلام! 👋",95f,54f,p)
                p.textAlign = Paint.Align.LEFT
            }
            p.style = Paint.Style.FILL
            heroActionFrames--
        }
        // Selected dinosaur reveal: a radiant spotlight, orbiting sparks and title plate.
        if (selectionFrames > 0) {
            val elapsed = (52 - selectionFrames).toFloat()
            val pulse = kotlin.math.sin(tick.toDouble()*0.55).toFloat()
            val alpha = (150 * (selectionFrames / 52f)).toInt().coerceIn(0,150)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = Color.argb(alpha, 255, 218, 112)
            canvas.drawCircle(235f, 126f, 38f + pulse*5f, p)
            p.strokeWidth = 1.6f
            canvas.drawCircle(235f, 126f, 48f + pulse*4f, p)
            p.style = Paint.Style.FILL
            for (i in 0..7) {
                val angle = tick*0.16 + i*(Math.PI/4.0)
                val radius = 43f + (i%2)*7f
                val x = 235f + kotlin.math.cos(angle).toFloat()*radius
                val y = 126f + kotlin.math.sin(angle).toFloat()*radius*0.72f
                color(Color.argb(alpha, 255, 224, 128))
                canvas.drawCircle(x,y,2.1f+(i%3)*0.6f,p)
            }
            color(Color.argb(alpha, 17, 35, 44))
            canvas.drawRoundRect(174f, 164f, 296f, 187f, 10f, 10f, p)
            p.color = Color.argb(alpha, 255, 235, 169)
            p.textSize = 11f
            p.typeface = Typeface.create("sans-serif-bold",Typeface.BOLD)
            canvas.drawText("همراه تازه سورنا!", 183f, 179f, p)
            selectionFrames--
        }
        // brief feedback burst: hit the dinosaur or shield the explorer
        // Species signature particles: sparks, icy glints and shadow wisps
        when (dinosaur) {
            "تی‌رکس آتشین" -> {
                color(Color.rgb(255, 145, 55))
                for (i in 0..4) {
                    val x = 211f + ((i * 19f + tick * 31f) % 54f)
                    val y = 93f - ((i * 13f + tick * 27f) % 28f)
                    canvas.drawCircle(x, y, 2f + (i % 2), p)
                }
            }
            "تریسراتوپس یخی" -> {
                color(Color.argb(190, 225, 250, 255))
                for (i in 0..4) {
                    val x = 205f + ((i * 23f + tick * 17f) % 60f)
                    val y = 82f + ((i * 11f + tick * 12f) % 42f)
                    canvas.drawCircle(x, y, 2.2f, p)
                }
            }
            "رپتور سایه" -> {
                color(Color.argb(55, 30, 25, 55))
                for (i in 0..2) canvas.drawOval(198f+i*18f, 145f+i*2f, 235f+i*18f, 154f+i*2f, p)
            }
            "استگوسور برگ‌تیغ" -> {
                color(Color.rgb(139, 190, 86))
                for (i in 0..4) {
                    val x = 205f + ((i * 17f + tick * 19f) % 70f)
                    val y = 75f + ((i * 13f + tick * 11f) % 48f)
                    canvas.drawOval(x,y,x+5f,y+9f,p)
                }
            }
            "پتروسور آسمانی" -> {
                color(Color.argb(190, 230, 225, 255))
                for (i in 0..4) {
                    val x = 200f + ((i * 21f + tick * 24f) % 75f)
                    val y = 70f + ((i * 9f + tick * 15f) % 50f)
                    canvas.drawCircle(x,y,2.1f,p)
                }
            }
            "براکیوسور غول‌پیکر" -> {
                color(Color.argb(75, 120, 88, 55))
                for (i in 0..3) {
                    val x = 194f + ((i * 19f + tick * 8f) % 72f)
                    canvas.drawCircle(x,151f-(i%2)*5f,3f,p)
                }
            }
        }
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
        // Treasure chest reward burst: lid opens and gold coins arc upward.
        if (rewardFrames > 0) {
            val elapsed = (42 - rewardFrames).toFloat()
            val lift = kotlin.math.sin((elapsed / 42f) * Math.PI).toFloat()
            color(Color.argb((90 + lift*80).toInt(), 255, 202, 65))
            canvas.drawCircle(178f, 115f, 23f + lift*16f, p)
            color(Color.rgb(112, 65, 34))
            canvas.drawRoundRect(157f,108f,199f,139f,6f,6f,p)
            color(Color.rgb(190, 105, 39))
            canvas.drawRoundRect(154f,100f,202f,116f,7f,7f,p)
            color(Color.rgb(255, 205, 72))
            canvas.drawRect(175f,101f,181f,138f,p)
            canvas.drawRoundRect(173f,115f,183f,126f,3f,3f,p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 2f
            p.color = Color.rgb(255, 225, 125)
            canvas.drawArc(154f,91f,202f,116f,180f,180f,false,p)
            p.style = Paint.Style.FILL
            for (i in 0..5) {
                val progress = (elapsed / 42f).coerceIn(0f,1f)
                val angle = -Math.PI + i * (Math.PI / 5.0)
                val distance = 10f + progress*43f
                val x = 178f + kotlin.math.cos(angle).toFloat()*distance
                val y = 104f + kotlin.math.sin(angle).toFloat()*distance - progress*9f
                color(Color.rgb(255, 211, 65))
                canvas.drawCircle(x,y,3.2f,p)
                color(Color.rgb(255, 244, 173))
                canvas.drawCircle(x-1f,y-1f,1.1f,p)
            }
            p.color = Color.rgb(255, 240, 177); p.textSize = 12f
            p.typeface = Typeface.create("sans-serif-bold",Typeface.BOLD)
            canvas.drawText("گنج سورنا!",151f,157f,p)
            rewardFrames--
        }
        // Cinematic victory moment: radiant medal banner, confetti and expanding starburst.
        if (victoryFrames > 0) {
            val elapsed = (70 - victoryFrames).toFloat()
            val pulse = kotlin.math.sin(tick.toDouble()*0.8).toFloat()
            color(Color.argb(42, 255, 220, 90))
            canvas.drawCircle(95f, 91f, 35f + (elapsed % 18f), p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 2.2f
            p.color = Color.argb(190, 255, 222, 104)
            canvas.drawCircle(95f, 91f, 27f + pulse*3f, p)
            p.style = Paint.Style.FILL
            color(Color.rgb(255, 214, 75))
            for (i in 0..11) {
                val angle = i * (Math.PI / 6.0) + tick*0.12
                val radius = 20f + (elapsed % 22f) * 1.35f
                val x = 95f + kotlin.math.cos(angle).toFloat() * radius
                val y = 91f + kotlin.math.sin(angle).toFloat() * radius
                canvas.drawCircle(x, y, 2.2f + (victoryFrames % 3), p)
            }
            // Gold medal with ribbon
            color(Color.rgb(184, 69, 47))
            val ribbon = android.graphics.Path().apply {
                moveTo(83f,48f); lineTo(94f,48f); lineTo(91f,70f); lineTo(82f,64f); close()
            }
            canvas.drawPath(ribbon,p)
            color(Color.rgb(224, 78, 55))
            val ribbon2 = android.graphics.Path().apply {
                moveTo(95f,48f); lineTo(106f,48f); lineTo(106f,64f); lineTo(96f,70f); close()
            }
            canvas.drawPath(ribbon2,p)
            color(Color.rgb(255, 205, 55)); canvas.drawCircle(94f,79f,14f,p)
            color(Color.rgb(255, 244, 181)); canvas.drawCircle(94f,79f,9f,p)
            color(Color.rgb(211, 151, 34))
            val star = android.graphics.Path().apply {
                moveTo(94f,70f); lineTo(96.5f,76f); lineTo(103f,76f); lineTo(98f,80f)
                lineTo(100f,87f); lineTo(94f,83f); lineTo(88f,87f); lineTo(90f,80f)
                lineTo(85f,76f); lineTo(92f,76f); close()
            }
            canvas.drawPath(star,p)
            // Dark translucent plaque improves title contrast.
            color(Color.argb(205, 25, 38, 48))
            canvas.drawRoundRect(34f, 12f, 157f, 39f, 13f, 13f, p)
            p.color = Color.rgb(255, 239, 177)
            p.textSize = 16f
            p.typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
            canvas.drawText("پیروزی سورنا!", 47f, 31f, p)
            // Tiny confetti falls around the explorer.
            for (i in 0..9) {
                val x = (18f + i*37f + (i%3)*elapsed*0.7f) % 350f
                val y = (elapsed*2.7f + i*17f) % 145f
                color(when (i%4) {
                    0 -> Color.rgb(255, 218, 82)
                    1 -> Color.rgb(107, 218, 184)
                    2 -> Color.rgb(255, 132, 98)
                    else -> Color.rgb(170, 207, 255)
                })
                canvas.save(); canvas.rotate(elapsed*5f+i*23f,x,y)
                canvas.drawRoundRect(x-2f,y-4f,x+2f,y+4f,1.5f,1.5f,p)
                canvas.restore()
            }
            victoryFrames--
        }

        // Boss defeat finale: expanding golden shockwave, falling sparks and reward coins.
        if (bossDefeatFrames > 0) {
            val elapsed = (70 - bossDefeatFrames).toFloat()
            val progress = elapsed / 70f
            val alpha = (230f * (1f-progress)).toInt().coerceIn(0,230)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 4f - progress*2f
            p.color = Color.argb(alpha,255,214,92)
            canvas.drawCircle(178f,132f,18f+progress*100f,p)
            p.strokeWidth = 1.8f
            canvas.drawCircle(178f,132f,27f+progress*118f,p)
            p.style = Paint.Style.FILL
            for (i in 0..13) {
                val angle = i*(Math.PI*2/14.0)
                val distance = 18f + progress*92f
                val x = 178f + kotlin.math.cos(angle).toFloat()*distance
                val y = 132f + kotlin.math.sin(angle).toFloat()*distance*0.62f
                color(Color.argb(alpha,255,190,67))
                canvas.drawCircle(x,y,2.2f+(i%3),p)
            }
            for (i in 0..2) {
                val t = (progress + i*0.12f).coerceIn(0f,1f)
                val x = 178f - t*75f + i*9f
                val y = 117f - kotlin.math.sin(t*Math.PI).toFloat()*48f + i*7f
                color(Color.argb(alpha,255,204,62))
                canvas.drawCircle(x,y,5.5f,p)
                color(Color.argb(alpha,255,245,177))
                canvas.drawCircle(x-1.5f,y-1.5f,1.8f,p)
            }
            color(Color.argb(alpha,24,34,39))
            canvas.drawRoundRect(102f,14f,254f,43f,11f,11f,p)
            p.color = Color.argb(alpha,255,232,153)
            p.textAlign = Paint.Align.CENTER
            p.textSize = 15f
            p.typeface = Typeface.create("sans-serif-black",Typeface.BOLD)
            canvas.drawText("رئیس شکست خورد!",178f,34f,p)
            p.textAlign = Paint.Align.LEFT
            bossDefeatFrames--
        }
        // Boss arrival cinematic: short camera shake, warning flash and name reveal.
        if (bossIntroFrames > 0) {
            val elapsed = (64 - bossIntroFrames).toFloat()
            val fade = (bossIntroFrames / 64f).coerceIn(0f,1f)
            color(Color.argb((70 * fade).toInt(), 30, 8, 15))
            canvas.drawRect(0f,0f,360f,230f,p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2.5f
            p.color = Color.argb((210 * fade).toInt(), 255, 91, 67)
            val ring = 28f + (elapsed % 18f)*1.3f
            canvas.drawCircle(270f,112f,ring,p)
            canvas.drawCircle(270f,112f,ring+10f,p)
            p.style = Paint.Style.FILL
            color(Color.argb((225 * fade).toInt(), 28, 17, 26))
            canvas.drawRoundRect(76f,18f,284f,58f,12f,12f,p)
            p.color = Color.argb((255 * fade).toInt(), 255, 205, 157)
            p.textAlign = Paint.Align.CENTER
            p.textSize = 12f
            p.typeface = Typeface.create("sans-serif-bold",Typeface.BOLD)
            canvas.drawText("⚠ ورود رئیس مرحله",180f,34f,p)
            p.textSize = 16f
            p.color = Color.argb((255 * fade).toInt(), 255, 104, 83)
            canvas.drawText(bossTitle,180f,51f,p)
            p.textAlign = Paint.Align.LEFT
            bossIntroFrames--
        }

        // Boss health bar and special-hit slash respond to every correct answer.
        if (bossMode) {
            color(Color.argb(190, 22, 24, 35))
            canvas.drawRoundRect(205f, 12f, 347f, 31f, 9f, 9f, p)
            color(Color.rgb(85, 39, 43))
            canvas.drawRoundRect(211f, 18f, 341f, 25f, 4f, 4f, p)
            if (bossHealthDisplay > 0) {
                color(if (bossHealthDisplay == 1) Color.rgb(255, 170, 61) else Color.rgb(239, 76, 65))
                canvas.drawRoundRect(211f,18f,211f+130f*(bossHealthDisplay/2f),25f,4f,4f,p)
            }
            p.color = Color.rgb(255, 235, 201)
            p.textSize = 9f
            p.typeface = Typeface.create("sans-serif-bold",Typeface.BOLD)
            canvas.drawText(if (bossHealthDisplay == 0) "رئیس شکست خورد!" else "سلامت رئیس", 213f, 10f, p)
        }
        if (bossHitFrames > 0) {
            val progress = (24 - bossHitFrames).toFloat()
            val alpha = (255 * (bossHitFrames/24f)).toInt().coerceIn(0,255)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 4f
            p.color = Color.argb(alpha, 255, 231, 125)
            val slashX = 230f + progress*1.1f
            canvas.drawLine(slashX-18f,76f+progress*0.4f,slashX+20f,116f+progress*0.4f,p)
            p.strokeWidth = 2f
            canvas.drawCircle(250f,111f,12f+progress*1.7f,p)
            p.style = Paint.Style.FILL
            color(Color.argb(alpha,255,190,69))
            for (i in 0..5) {
                val angle = i*Math.PI/3.0
                val x = 250f+kotlin.math.cos(angle).toFloat()*(14f+progress*2f)
                val y = 111f+kotlin.math.sin(angle).toFloat()*(14f+progress*2f)
                canvas.drawCircle(x,y,2.4f,p)
            }
            p.color = Color.argb(alpha,255,244,184)
            p.textSize = 14f
            p.typeface = Typeface.create("sans-serif-black",Typeface.BOLD)
            canvas.drawText(if (bossHealthDisplay == 0) "ضربه نهایی!" else "ضربه ویژه!", 207f, 151f, p)
            bossHitFrames--
        }
        // Ancient world gate cinematic: glowing portal, sliding stone doors and energy motes.
        if (gateFrames > 0) {
            val elapsed = (112 - gateFrames).toFloat()
            val progress = (elapsed / 112f).coerceIn(0f, 1f)
            val opening = ((progress - 0.16f) / 0.48f).coerceIn(0f, 1f)
            val fade = if (progress < 0.82f) 1f else ((1f-progress)/0.18f).coerceIn(0f,1f)
            val pulse = kotlin.math.sin(tick.toDouble()*0.7).toFloat()
            color(Color.argb((92f*fade).toInt(), 5, 15, 25))
            canvas.drawRect(0f,0f,360f,230f,p)
            // Portal halo and concentric runes
            p.style = Paint.Style.STROKE
            p.strokeWidth = 5f
            p.color = Color.argb((210f*fade).toInt(), 255, 205, 91)
            canvas.drawOval(112f,31f,248f,205f,p)
            p.strokeWidth = 2f
            p.color = Color.argb((180f*fade).toInt(), 112, 225, 222)
            canvas.drawOval(121f,39f,239f,197f,p)
            canvas.drawOval(130f,48f,230f,188f,p)
            p.style = Paint.Style.FILL
            color(Color.argb((105f*fade).toInt(), 77, 195, 220))
            canvas.drawOval(137f,53f,223f,188f,p)
            // Two heavy doors slide away from the center as the portal opens.
            val doorTravel = 63f*opening
            color(Color.argb((235f*fade).toInt(), 54, 75, 76))
            canvas.drawRoundRect(133f-doorTravel,72f,180f-doorTravel,184f,9f,9f,p)
            canvas.drawRoundRect(180f+doorTravel,72f,227f+doorTravel,184f,9f,9f,p)
            color(Color.argb((235f*fade).toInt(), 193, 157, 83))
            canvas.drawRoundRect(139f-doorTravel,80f,144f-doorTravel,176f,2f,2f,p)
            canvas.drawRoundRect(216f+doorTravel,80f,221f+doorTravel,176f,2f,2f,p)
            color(Color.argb((230f*fade).toInt(), 255, 218, 119))
            canvas.drawCircle(180f,128f,7f+opening*10f+pulse*2f,p)
            for (i in 0..11) {
                val angle = tick*0.12 + i*(Math.PI/6.0)
                val radius = 72f + (i%3)*7f
                val x = 180f+kotlin.math.cos(angle).toFloat()*radius
                val y = 119f+kotlin.math.sin(angle).toFloat()*radius*1.12f
                color(Color.argb((220f*fade).toInt(),255,220,126))
                canvas.drawCircle(x,y,2f+(i%3)*0.7f,p)
            }
            color(Color.argb((220f*fade).toInt(), 17, 31, 39))
            canvas.drawRoundRect(72f,12f,288f,38f,12f,12f,p)
            p.color = Color.argb((255f*fade).toInt(),255,232,164)
            p.textAlign = Paint.Align.CENTER
            p.textSize = 14f
            p.typeface = Typeface.create("sans-serif-bold",Typeface.BOLD)
            canvas.drawText("دروازه سرزمین تازه",180f,30f,p)
            p.textSize = 12f
            p.color = Color.argb((245f*fade).toInt(),220,245,236)
            canvas.drawText(gateWorldTitle,180f,218f,p)
            // Sorena's explorer walks forward and disappears into the portal.
            if (progress > 0.30f && progress < 0.96f) {
                val approach = ((progress-0.30f)/0.66f).coerceIn(0f,1f)
                val heroScale = 1f - approach*0.68f
                val heroY = 177f - approach*52f
                val heroAlpha = (255f*(1f-approach*0.72f)*fade).toInt().coerceIn(0,255)
                canvas.save()
                canvas.translate(180f,heroY)
                canvas.scale(heroScale,heroScale)
                color(Color.argb(heroAlpha,31,43,48))
                canvas.drawOval(-13f,20f,13f,25f,p)
                canvas.drawRoundRect(-10f,-5f,10f,17f,5f,5f,p)
                canvas.drawCircle(0f,-13f,8f,p)
                color(Color.argb(heroAlpha,190,67,53))
                canvas.drawRoundRect(-12f,-3f,12f,2f,3f,3f,p)
                color(Color.argb(heroAlpha,29,53,75))
                canvas.drawRoundRect(-9f,-2f,9f,15f,4f,4f,p)
                color(Color.argb(heroAlpha,205,170,113))
                canvas.drawLine(-5f,14f,-10f,23f,p)
                canvas.drawLine(5f,14f,10f,23f,p)
                val stride = kotlin.math.sin(tick.toDouble()*2.2).toFloat()*5f
                canvas.drawLine(-5f,2f,-13f+stride,11f,p)
                canvas.drawLine(5f,2f,13f-stride,11f,p)
                canvas.restore()
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.5f
                p.color = Color.argb((130f*fade*(1f-approach*0.5f)).toInt(),255,205,112)
                for (i in 0..4) {
                    val y = 185f + i*7f
                    canvas.drawLine(125f+i*8f,y,150f+i*4f,y+2f,p)
                    canvas.drawLine(210f-i*8f,y,190f-i*4f,y+2f,p)
                }
                p.style = Paint.Style.FILL
            }
            p.textAlign = Paint.Align.LEFT
            gateFrames--
            if (gateFrames == 0) landingFrames = 72
        }

        // Landing moment after the portal: Sorena touches down in the new biome.
        if (landingFrames > 0) {
            val elapsed = (72 - landingFrames).toFloat()
            val progress = (elapsed / 72f).coerceIn(0f,1f)
            val alpha = (255f * if (progress < 0.72f) 1f else (1f-progress)/0.28f).toInt().coerceIn(0,255)
            val ring = 12f + progress*105f
            p.style = Paint.Style.STROKE
            p.strokeWidth = 4f*(1f-progress)+1f
            p.color = Color.argb(alpha,255,214,105)
            canvas.drawOval(180f-ring,185f-ring*0.22f,180f+ring,185f+ring*0.22f,p)
            p.strokeWidth = 2f
            p.color = Color.argb((alpha*0.72f).toInt(),116,224,210)
            canvas.drawOval(180f-ring*0.72f,185f-ring*0.15f,180f+ring*0.72f,185f+ring*0.15f,p)
            p.style = Paint.Style.FILL
            for (i in 0..11) {
                val angle = i*Math.PI/6.0
                val distance = 15f + progress*75f
                val x = 180f+kotlin.math.cos(angle).toFloat()*distance
                val y = 183f+kotlin.math.sin(angle).toFloat()*distance*0.32f
                color(Color.argb(alpha,255,204,105))
                canvas.drawCircle(x,y,2.5f+(i%3),p)
            }
            val rise = (1f-progress*2.2f).coerceAtLeast(0f)
            canvas.save()
            canvas.translate(180f,174f+rise*12f)
            color(Color.argb(alpha,31,43,48))
            canvas.drawOval(-13f,18f,13f,23f,p)
            canvas.drawRoundRect(-10f,-7f,10f,13f,5f,5f,p)
            canvas.drawCircle(0f,-15f,8f,p)
            color(Color.argb(alpha,190,67,53))
            canvas.drawRoundRect(-12f,-5f,12f,0f,3f,3f,p)
            color(Color.argb(alpha,29,53,75))
            canvas.drawRoundRect(-9f,-4f,9f,11f,4f,4f,p)
            color(Color.argb(alpha,205,170,113))
            canvas.drawLine(-5f,10f,-10f,20f,p)
            canvas.drawLine(5f,10f,10f,20f,p)
            canvas.restore()
            color(Color.argb(alpha,18,35,42))
            canvas.drawRoundRect(87f,18f,273f,47f,12f,12f,p)
            p.color = Color.argb(alpha,255,226,145)
            p.textAlign = Paint.Align.CENTER
            p.textSize = 14f
            p.typeface = Typeface.create("sans-serif-bold",Typeface.BOLD)
            canvas.drawText("سورنا وارد سرزمین شد!",180f,38f,p)
            p.textAlign = Paint.Align.LEFT
            landingFrames--
        }

        // floating stars
        color(Color.rgb(255,244,170))
        for (i in 0..3) { val x=35f+i*78f; val y=25f+(kotlin.math.sin(tick.toDouble()+i).toFloat()*5f); canvas.drawCircle(x,y,3.5f,p) }
        p.color=Color.WHITE; p.textSize=13f; p.typeface=Typeface.create("sans-serif-bold",Typeface.BOLD)
        canvas.drawText("ماجراجویی سورنا",14f,213f,p)
        p.textAlign = Paint.Align.RIGHT
        p.textSize = 10f
        p.color = Color.argb(190,245,238,205)
        canvas.drawText("برای پرش لمس چپ  •  برای سلام لمس راست",348f,225f,p)
        p.textAlign = Paint.Align.LEFT
        canvas.restore()
        tick += 0.12f
        postInvalidateDelayed(40)
    }
}
