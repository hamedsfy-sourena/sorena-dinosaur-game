package com.sorena.dinosaur
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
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
    private val usedQuestions = mutableSetOf<Int>()
    private lateinit var scoreView: TextView
    private lateinit var highScoreView: TextView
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
        Question("بیشتر دایناسورهای گیاه‌خوار چه می‌خوردند؟", listOf("برگ و گیاه", "ماهی", "گوشت"), 0, "دایناسورهای گیاه‌خوار از برگ‌ها و گیاهان تغذیه می‌کردند.")
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        highScore = getSharedPreferences("sorena_game", MODE_PRIVATE).getInt("high_score", 0)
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
        root.addView(makeText("🦖🌿", 58f))
        root.addView(makeText("ماجراجویی سورنا", 30f, Color.rgb(20, 91, 62)))
        root.addView(makeText("قهرمان دره دایناسورها | بیش از ۱۰۰ مرحله!", 17f))
        scoreView = makeText("", 19f, Color.rgb(151, 92, 0)); root.addView(scoreView)
        highScoreView = makeText("", 16f, Color.rgb(20, 91, 62)); root.addView(highScoreView)
        root.addView(makeText("به اردوگاه دایناسورها خوش اومدی سورنا!", 20f, Color.rgb(20, 91, 62)))
        root.addView(makeText("هر ۱۰ مرحله یک چالش ویژه؛ هرچه جلوتر بروی سخت‌تر می‌شود! 👑", 16f))
        questionView = makeText("", 22f); root.addView(questionView)
        answers = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }; root.addView(answers)
        feedbackView = makeText("", 17f, Color.rgb(20, 91, 62)); root.addView(feedbackView)
        nextButton = Button(this).apply { text = "سؤال بعدی 🚀"; textSize = 18f; setOnClickListener { nextQuestion() } }; root.addView(nextButton)
        root.addView(Button(this).apply { text = "شروع دوباره 🔄"; textSize = 16f; setOnClickListener { restartGame() } })
        root.addView(makeText("⭐ پاسخ درست = ستاره و پیشرفت | 👑 هر ۱۰ مرحله: نبرد رئیس", 14f))
    }
    private fun updateScore() {
        val digits = "۰۱۲۳۴۵۶۷۸۹"
        fun fa(n: Int) = n.toString().map { digits[it.digitToInt()] }.joinToString("")
        scoreView.text = "⭐ امتیاز: ${fa(score)}     🏆 مرحله: ${fa(level)}"
        highScoreView.text = "🥇 بهترین امتیاز: ${fa(highScore)}"
    }
    private fun nextQuestion() {
        if (usedQuestions.size == questions.size) {
            usedQuestions.clear()
            level++
            answered = 0
            feedbackView.text = "🎉 همه چالش‌های این بخش تمام شد؛ مرحله تازه باز شد!"
        }
        var index: Int
        do { index = questions.indices.random() } while (usedQuestions.contains(index))
        usedQuestions.add(index); current = questions[index]; answered++
        questionView.text = (if (level % 10 == 0) "👑 نبرد رئیس مرحله $level\\n" else "🧭 مرحله $level از ۱۰۰+\\n") + current!!.title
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
            score++; if (score % 3 == 0) level++
            feedbackView.text = "آفرین قهرمان! 🌟\n${q.explanation}"
            if (score > highScore) highScore = score
            getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("high_score", highScore).putInt("stage", level).apply()
        } else feedbackView.text = "اشکالی نداره، دوباره یاد می‌گیری! 💚\n${q.explanation}"
        updateScore()
        for (i in 0 until answers.childCount) answers.getChildAt(i).isEnabled = false
        nextButton.isEnabled = true
    }
    private fun restartGame() {
        score = 0; level = 1; answered = 0; usedQuestions.clear()
        getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("stage", 1).apply()
        updateScore(); nextQuestion()
    }
    data class Question(val title: String, val options: List<String>, val correct: Int, val explanation: String)
}
