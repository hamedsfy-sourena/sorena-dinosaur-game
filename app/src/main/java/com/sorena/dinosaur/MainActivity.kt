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
        root.addView(DinoSceneView(this), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 230))
        root.addView(makeText("🦖🌿", 42f))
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
        highScoreView.text = "🥇 بهترین امتیاز: ${fa(highScore)}     🪙 سکه: ${fa(coins)}"
    }
    private fun nextQuestion() {
        if (usedQuestions.size == 3) {
            usedQuestions.clear()
            level++
            answered = 0
            getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("stage", level).apply()
            feedbackView.text = if (level % 10 == 1) "🏆 رئیس قبلی شکست خورد! مرحله تازه باز شد!" else "🎉 سه چالش تمام شد؛ مرحله تازه باز شد!"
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
            getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("high_score", highScore).putInt("coins", coins).putInt("stage", level).apply()
        } else feedbackView.text = "اشکالی نداره، دوباره یاد می‌گیری! 💚\n${q.explanation}"
        updateScore()
        for (i in 0 until answers.childCount) answers.getChildAt(i).isEnabled = false
        nextButton.isEnabled = true
    }
    private fun restartGame() {
        score = 0; level = 1; coins = 0; answered = 0; usedQuestions.clear()
        getSharedPreferences("sorena_game", MODE_PRIVATE).edit().putInt("stage", 1).putInt("coins", 0).apply()
        updateScore(); nextQuestion()
    }
    data class Question(val title: String, val options: List<String>, val correct: Int, val explanation: String)
}


/** Animated hand-drawn adventure scene. Sorena's personalized face will replace
 * the temporary hero design after the family photo is supplied. */
private class DinoSceneView(context: android.content.Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var tick = 0f
    private fun color(value: Int) { p.color = value; p.style = Paint.Style.FILL }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        canvas.save()
        canvas.scale(w / 360f, h / 230f)
        color(Color.rgb(113, 190, 196)); canvas.drawRoundRect(0f,0f,360f,230f,26f,26f,p)
        color(Color.rgb(247,205,105)); canvas.drawCircle(300f,42f,23f,p)
        color(Color.rgb(64,126,91)); canvas.drawOval(-35f,118f,230f,260f,p)
        color(Color.rgb(42,103,76)); canvas.drawOval(115f,130f,405f,265f,p)
        // distant volcano
        color(Color.rgb(105,75,73)); val mountain=android.graphics.Path().apply { moveTo(210f,145f); lineTo(270f,45f); lineTo(330f,145f); close() }; canvas.drawPath(mountain,p)
        color(Color.rgb(235,105,66)); canvas.drawOval(255f,38f,285f,58f,p)
        // animated dinosaur
        val bob = kotlin.math.sin(tick.toDouble()).toFloat()*5f
        canvas.save(); canvas.translate(235f, 130f+bob)
        color(Color.rgb(49,117,67)); canvas.drawOval(-42f,-30f,38f,25f,p)
        canvas.drawCircle(27f,-28f,19f,p); canvas.drawOval(27f,-17f,65f,-4f,p)
        color(Color.WHITE); canvas.drawCircle(34f,-33f,5f,p); color(Color.BLACK); canvas.drawCircle(36f,-33f,2f,p)
        color(Color.rgb(36,88,54)); canvas.drawRoundRect(-27f,8f,-15f,43f,6f,6f,p); canvas.drawRoundRect(12f,8f,24f,43f,6f,6f,p)
        val tail=android.graphics.Path().apply { moveTo(-38f,-15f); lineTo(-68f,-30f); lineTo(-52f,0f); close() }; canvas.drawPath(tail,p)
        canvas.restore()
        // young explorer hero (temporary generic design)
        val run = kotlin.math.sin(tick.toDouble()*1.7).toFloat()*4f
        canvas.save(); canvas.translate(95f, 145f+run)
        color(Color.rgb(244,190,142)); canvas.drawCircle(0f,-48f,19f,p)
        color(Color.rgb(70,47,35)); canvas.drawArc(-19f,-68f,19f,-34f,180f,180f,true,p)
        color(Color.rgb(37,111,173)); canvas.drawRoundRect(-17f,-28f,17f,18f,9f,9f,p)
        color(Color.rgb(35,55,72)); canvas.drawRoundRect(-15f,12f,-4f,48f,5f,5f,p); canvas.drawRoundRect(4f,12f,15f,48f,5f,5f,p)
        color(Color.rgb(244,190,142)); canvas.drawLine(15f,-18f,30f,-2f,p); p.strokeWidth=5f
        canvas.restore()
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
