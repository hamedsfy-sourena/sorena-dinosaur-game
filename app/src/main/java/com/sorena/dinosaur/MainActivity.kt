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
    private lateinit var scoreView: TextView
    private lateinit var questionView: TextView
    private lateinit var feedbackView: TextView
    private lateinit var answers: LinearLayout
    private var current: Question? = null
    private val questions = listOf(
        Question("دایناسورها در چه زمانی زندگی می‌کردند؟", listOf("میلیون‌ها سال پیش", "هفته پیش", "همین امروز"), 0, "دایناسورها میلیون‌ها سال پیش روی زمین زندگی می‌کردند."),
        Question("کدام دایناسور گردن بسیار بلندی داشت؟", listOf("تیرانوسور", "براکیوسور", "تریسراتوپس"), 1, "براکیوسور گردن بلندی داشت تا به برگ درختان برسد."),
        Question("تریسراتوپس چند شاخ روی سرش داشت؟", listOf("یک شاخ", "دو شاخ", "سه شاخ"), 2, "تریسراتوپس سه شاخ روی سرش داشت."),
        Question("غذای تیرانوسور بیشتر چه بود؟", listOf("گوشت", "علف", "سنگ"), 0, "تیرانوسور یک شکارچی گوشت‌خوار بود."),
        Question("کدام جانور امروزی از خویشاوندان نزدیک دایناسورهاست؟", listOf("گربه", "پرندگان", "ماهی قرمز"), 1, "پرندگان امروزی از نسل دایناسورهای پردار هستند.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(16, 45, 37)
        window.navigationBarColor = Color.rgb(16, 45, 37)
        buildScreen()
        nextQuestion()
    }

    private fun makeText(value: String, size: Float, color: Int = Color.rgb(30, 45, 38)) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(18, 12, 18, 12)
        }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(20, 24, 20, 28)
            setBackgroundColor(Color.rgb(239, 248, 226))
        }
        scroll.addView(root)
        setContentView(scroll)
        root.addView(makeText("🦖", 66f))
        root.addView(makeText("ماجراجویی سورنا", 30f, Color.rgb(20, 91, 62)))
        root.addView(makeText("قهرمان کوچولوی دنیای دایناسورها!", 17f))
        scoreView = makeText("⭐ امتیاز: ۰     🏆 مرحله: ۱", 19f, Color.rgb(151, 92, 0))
        root.addView(scoreView)
        root.addView(makeText("به اردوگاه دایناسورها خوش اومدی سورنا!", 20f, Color.rgb(20, 91, 62)))
        root.addView(makeText("به سؤال‌ها جواب بده و دانسته‌هات رو بیشتر کن.", 16f))
        questionView = makeText("", 22f)
        root.addView(questionView)
        answers = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(answers)
        feedbackView = makeText("", 17f, Color.rgb(20, 91, 62))
        root.addView(feedbackView)
        root.addView(Button(this).apply {
            text = "سؤال بعدی 🚀"
            textSize = 18f
            setOnClickListener { nextQuestion() }
        })
        root.addView(makeText("هر پاسخ درست = یک ستاره برای سورنا ⭐", 14f))
    }

    private fun nextQuestion() {
        current = questions.random()
        questionView.text = current!!.title
        feedbackView.text = "یکی از جواب‌ها رو انتخاب کن!"
        feedbackView.tag = null
        answers.removeAllViews()
        current!!.options.forEachIndexed { index, option ->
            answers.addView(Button(this).apply {
                text = option
                textSize = 17f
                setOnClickListener { checkAnswer(index) }
            })
        }
    }

    private fun checkAnswer(index: Int) {
        val q = current ?: return
        if (feedbackView.tag == q.title) return
        feedbackView.tag = q.title
        if (index == q.correct) {
            score++
            if (score % 3 == 0) level++
            feedbackView.text = "آفرین قهرمان! 🌟\n${q.explanation}"
        } else {
            feedbackView.text = "تلاش خوبی بود! 💚\n${q.explanation}"
        }
        val digits = "۰۱۲۳۴۵۶۷۸۹"
        val s = score.toString().map { digits[it.digitToInt()] }.joinToString("")
        val l = level.toString().map { digits[it.digitToInt()] }.joinToString("")
        scoreView.text = "⭐ امتیاز: $s     🏆 مرحله: $l"
        for (i in 0 until answers.childCount) answers.getChildAt(i).isEnabled = false
    }

    data class Question(val title: String, val options: List<String>, val correct: Int, val explanation: String)
}
