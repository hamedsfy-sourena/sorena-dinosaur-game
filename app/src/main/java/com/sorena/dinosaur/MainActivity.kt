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
        // پایه اول: شمارش، جمع و تفریق ساده، واژه و جمله
        Question("۲ + ۳ چند می‌شود؟", listOf("۴", "۵", "۶"), 1, "دو تا و سه تا روی هم می‌شود پنج."),
        Question("۷ - ۲ چند می‌شود؟", listOf("۴", "۵", "۶"), 1, "اگر از هفت تا، دو تا برداریم پنج تا می‌ماند."),
        Question("کدام عدد بزرگ‌تر است؟", listOf("۳", "۸", "۵"), 1, "هشت از سه و پنج بزرگ‌تر است."),
        Question("بعد از عدد ۹ چه عددی می‌آید؟", listOf("۸", "۱۰", "۱۱"), 1, "بعد از نه، عدد ده می‌آید."),
        Question("۵ + ۴ چند می‌شود؟", listOf("۸", "۹", "۱۰"), 1, "پنج به‌علاوه چهار برابر نه است."),
        Question("۱۰ - ۳ چند می‌شود؟", listOf("۶", "۷", "۸"), 1, "ده منهای سه می‌شود هفت."),
        Question("کدام واژه نام یک جانور است؟", listOf("مداد", "گربه", "کتاب"), 1, "گربه نام یک جانور است."),
        Question("کدام واژه نام یک رنگ است؟", listOf("آبی", "دویدن", "میز"), 0, "آبی نام یک رنگ است."),
        Question("جای خالی را پر کن: من ... می‌روم.", listOf("مدرسه", "زیبا", "خورد"), 0, "می‌گوییم: من به مدرسه می‌روم."),
        Question("کدام گزینه یک جمله کامل است؟", listOf("درخت سبز", "علی آب خورد.", "کتاب قرمز"), 1, "جمله کامل پیام روشنی دارد و می‌تواند با نقطه تمام شود."),
        Question("حاصل ۱ + ۶ چیست؟", listOf("۶", "۷", "۸"), 1, "یک به‌علاوه شش می‌شود هفت."),
        Question("عدد قبل از ۱۲ کدام است؟", listOf("۱۰", "۱۱", "۱۳"), 1, "عدد یازده درست پیش از دوازده است."),
        Question("کدام کلمه با «م» شروع می‌شود؟", listOf("سیب", "ماه", "نان"), 1, "ماه با حرف میم شروع می‌شود."),
        Question("کدام واژه کار را نشان می‌دهد؟", listOf("دویدن", "مداد", "آسمان"), 0, "دویدن نام یک کار یا انجام دادن کاری است."),
        Question("۳ + ۳ چند می‌شود؟", listOf("۵", "۶", "۷"), 1, "سه به‌علاوه سه می‌شود شش."),
        Question("کدام نشانه پایان جمله خبری است؟", listOf("،", ".", "؟"), 1, "در پایان جمله خبری معمولاً نقطه می‌گذاریم."),
        Question("۸ - ۵ چند می‌شود؟", listOf("۲", "۳", "۴"), 1, "هشت منهای پنج می‌شود سه."),
        Question("کدام واژه درست نوشته شده است؟", listOf("مدرسه", "مدرثه", "مذر‌سه"), 0, "شکل درست نوشتن این واژه مدرسه است."),
        Question("یک هفته چند روز دارد؟", listOf("۵", "۶", "۷"), 2, "هر هفته هفت روز دارد."),
        Question("کدام واژه مخالف «بزرگ» است؟", listOf("بلند", "کوچک", "سنگین"), 1, "مخالف بزرگ، کوچک است."),

        // پایه دوم: ده‌تایی‌ها، جمع و تفریق دو رقمی ساده، دستور زبان پایه
        Question("۱۲ + ۵ چند می‌شود؟", listOf("۱۶", "۱۷", "۱۸"), 1, "دوازده به‌علاوه پنج می‌شود هفده."),
        Question("۲۰ - ۶ چند می‌شود؟", listOf("۱۲", "۱۴", "۱۶"), 1, "بیست منهای شش می‌شود چهارده."),
        Question("عدد ۳۴ چند ده‌تایی و چند یکی دارد؟", listOf("۳ ده‌تایی و ۴ یکی", "۴ ده‌تایی و ۳ یکی", "۳ ده‌تایی و ۳ یکی"), 0, "در عدد سی‌وچهار، سه ده‌تایی و چهار یکی داریم."),
        Question("کدام عدد زوج است؟", listOf("۷", "۹", "۱۲"), 2, "دوازده را می‌توان به دو گروه مساوی تقسیم کرد."),
        Question("۵ + ۵ + ۵ چند می‌شود؟", listOf("۱۰", "۱۵", "۲۰"), 1, "سه گروه پنج‌تایی برابر پانزده است."),
        Question("۴۰ + ۲۰ چند می‌شود؟", listOf("۵۰", "۶۰", "۷۰"), 1, "چهار ده‌تایی به‌علاوه دو ده‌تایی می‌شود شش ده‌تایی."),
        Question("کدام واژه جمع است؟", listOf("کتاب", "کتاب‌ها", "کتابی"), 1, "پسوند ها در اینجا نشان می‌دهد بیش از یک کتاب داریم."),
        Question("در جمله «سارا می‌خندد» چه کسی کاری انجام می‌دهد؟", listOf("سارا", "می‌خندد", "هیچ‌کس"), 0, "سارا انجام‌دهنده کار در جمله است."),
        Question("کدام واژه صفت است؟", listOf("زیبا", "دوید", "مدرسه"), 0, "زیبا ویژگی یک چیز یا شخص را بیان می‌کند."),
        Question("جمله پرسشی با کدام نشانه تمام می‌شود؟", listOf("نقطه", "ویرگول", "علامت سؤال"), 2, "در پایان پرسش علامت سؤال می‌گذاریم."),
        Question("عدد ۵۸ به کدام عدد نزدیک‌تر است؟", listOf("۵۰", "۶۰", "۷۰"), 1, "۵۸ به ۶۰ نزدیک‌تر از ۵۰ است."),
        Question("۱۵ - ۷ چند می‌شود؟", listOf("۷", "۸", "۹"), 1, "پانزده منهای هفت برابر هشت است."),
        Question("اگر هر بسته ۲ مداد داشته باشد، ۳ بسته چند مداد دارد؟", listOf("۵", "۶", "۸"), 1, "دو مداد در سه بسته یعنی دو به‌علاوه دو به‌علاوه دو؛ شش مداد."),
        Question("کدام جمله درست و کامل است؟", listOf("پرنده پرواز می‌کند.", "پرنده آبی", "در آسمان زیبا"), 0, "این جمله انجام یک کار را به‌طور کامل بیان می‌کند."),
        Question("مخالف واژه «روشن» کدام است؟", listOf("نورانی", "تاریک", "سفید"), 1, "مخالف روشن، تاریک است."),

        // مرحله‌های پیشرفته‌تر: همچنان مناسب کودک، با چند گام فکر کردن
        Question("۲۵ + ۱۳ چند می‌شود؟", listOf("۳۶", "۳۸", "۴۰"), 1, "بیست‌وپنج به‌علاوه سیزده می‌شود سی‌وهشت."),
        Question("۴۲ - ۲۰ چند می‌شود؟", listOf("۲۲", "۲۴", "۳۲"), 0, "چهار ده‌تایی را از دو ده‌تایی کم کنیم، بیست‌ودو می‌ماند."),
        Question("اگر ۴ سیب داشته باشیم و ۳ سیب دیگر بگیریم، چند سیب داریم؟", listOf("۶", "۷", "۸"), 1, "چهار به‌علاوه سه برابر هفت است."),
        Question("کدام جمله گذشته را نشان می‌دهد؟", listOf("من بازی می‌کنم.", "من بازی کردم.", "من بازی خواهم کرد."), 1, "«کردم» نشان می‌دهد کار در گذشته انجام شده است."),
        Question("در جمله «پرنده کوچک آواز می‌خواند» کدام واژه ویژگی پرنده را می‌گوید؟", listOf("پرنده", "کوچک", "می‌خواند"), 1, "کوچک اندازه پرنده را توصیف می‌کند."),
        Question("عدد ۶۳ از چند ده‌تایی و چند یکی ساخته شده است؟", listOf("۶ ده‌تایی و ۳ یکی", "۳ ده‌تایی و ۶ یکی", "۶ ده‌تایی و ۶ یکی"), 0, "عدد شصت‌وسه یعنی شش ده‌تایی و سه یکی."),
        Question("۳۰ + ۳۰ + ۱۰ چند می‌شود؟", listOf("۶۰", "۷۰", "۸۰"), 1, "سه ده‌تایی به‌علاوه سه ده‌تایی و یک ده‌تایی می‌شود هفتاد."),
        Question("اگر ساعت ۳ باشد و یک ساعت بگذرد، ساعت چند می‌شود؟", listOf("۲", "۴", "۵"), 1, "یک ساعت بعد از سه، ساعت چهار است."),
        Question("کدام گزینه نشانه جمع بستن درست است؟", listOf("درخت‌ها", "درخت‌می", "درخت‌است"), 0, "برای جمع بستن بسیاری از اسم‌ها از «ها» استفاده می‌کنیم."),
        Question("در جمله «امروز هوا سرد است» کدام واژه زمان را نشان می‌دهد؟", listOf("امروز", "هوا", "سرد"), 0, "امروز زمان را نشان می‌دهد.")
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
