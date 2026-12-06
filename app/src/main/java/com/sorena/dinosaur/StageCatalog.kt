package com.sorena.dinosaur

data class StageInfo(val title: String, val mission: String, val biome: String, val boss: String, val difficulty: String)

object StageCatalog {
    private val biomes = listOf("جنگل زمردی", "دره آتشفشان", "غار بلورین", "دشت فسیل‌ها", "جزیره گمشده", "قله یخی", "باتلاق مه‌آلود", "بیابان استخوان‌ها", "سرزمین رعد", "قلمرو باستانی")
    private val missions = listOf("رد پای دایناسورهای گیاه‌خوار را پیدا کن", "از مسیر گدازه‌ها عبور کن و دانشت را به کار ببر", "راز فسیل‌های پنهان را کشف کن", "تخم‌های گمشده را به لانه برگردان", "از گله دایناسورها در برابر شکارچیان محافظت کن", "راه امنی از میان صخره‌ها پیدا کن", "نشانه‌های جانوران باستانی را شناسایی کن", "گنجینه سکه‌های دره را به دست بیاور", "از تله‌های طبیعی عبور کن", "برای نبرد نگهبان این سرزمین آماده شو")
    private val bosses = listOf("تی‌رکس آتشین", "تریسراتوپس سنگی", "رپتور سایه", "آنکیلوسور زره‌پوش", "اژدهای آتشفشان", "نگهبان یخی", "غول باتلاق", "شکارچی استخوانی", "سلطان رعد", "فرمانروای باستانی")
    fun get(level: Int): StageInfo {
        val safe = (level - 1).coerceAtLeast(0)
        val zone = (safe / 10) % biomes.size
        val step = safe % 10
        val difficulty = when { level < 10 -> "آموزشی"; level < 30 -> "ماجراجو"; level < 60 -> "حرفه‌ای"; else -> "افسانه‌ای" }
        val cycle = safe / 100
        val cycleText = if (cycle == 0) "" else " • دور ${"$"}{cycle + 1}
        return StageInfo("${"$"}{biomes[zone]} • مرحله ${"$"}{step + 1}${"$"}cycleText", missions[(step + zone) % missions.size], biomes[zone], bosses[zone], difficulty)
    }
}