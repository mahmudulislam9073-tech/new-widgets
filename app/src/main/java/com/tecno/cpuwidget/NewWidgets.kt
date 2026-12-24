package com.tecno.cpuwidget

import android.content.Context
import android.graphics.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.*

private val DARK = Color.rgb(28, 28, 28)
private val RED = Color.rgb(215, 25, 33)

private fun card(h: Int, draw: (Canvas, Paint) -> Unit): Bitmap {
    val b = Bitmap.createBitmap(664, h * 3 / 2, Bitmap.Config.ARGB_8888)
    val c = Canvas(b)
    c.scale(1.5f, 1.5f)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = DARK
    val r = if (h < 443) h / 2f else 60f
    c.drawRoundRect(0f, 0f, 443f, h.toFloat(), r, r, p)
    p.textAlign = Paint.Align.CENTER
    p.color = Color.WHITE
    draw(c, p)
    return b
}

private fun dotText(c: Canvas, p: Paint, text: String, cx: Float, y: Float, s: Float) {
    val left = cx - (text.length * 6 - 1) * s / 2
    text.forEachIndexed { n, ch ->
        glyphs[ch]?.split(" ")?.forEachIndexed { row, bits ->
            bits.forEachIndexed { col, b ->
                if (b == '1') c.drawCircle(left + (n * 6 + col + .5f) * s, y + row * s, s * .52f, p)
            }
        }
    }
}

private fun weekday() = LocalDate.now().dayOfWeek.getDisplayName(TextStyle.FULL, Locale.US).uppercase()

class ClockWidget : DotWidget() {
    override val title = "CLOCK"
    override fun render(context: Context) = card(443) { c, p ->
        val t = LocalTime.now()
        dotText(c, p, "%02d:%02d".format(Locale.US, t.hour, t.minute), 221f, 150f, 13f)
        dotText(c, p, weekday(), 221f, 310f, 7f)
        p.color = RED
        c.drawCircle(380f, 63f, 22f, p)
    }
}

class AnalogWidget : DotWidget() {
    override val title = "ANLG"
    override fun render(context: Context) = card(443) { c, p ->
        fun line(turn: Float, from: Float, to: Float, w: Float) {
            val a = turn * 2 * PI.toFloat()
            p.strokeWidth = w
            c.drawLine(221f + sin(a) * from, 221f - cos(a) * from, 221f + sin(a) * to, 221f - cos(a) * to, p)
        }
        p.strokeCap = Paint.Cap.ROUND
        for (i in 0 until 12) line(i / 12f, 170f, 195f, 7f)
        val t = LocalTime.now()
        line((t.hour % 12 + t.minute / 60f) / 12, 0f, 105f, 16f)
        line(t.minute / 60f, 0f, 160f, 11f)
        p.color = RED
        c.drawCircle(221f, 221f, 12f, p)
    }
}

class CalendarWidget : DotWidget() {
    override val title = "CAL"
    override fun render(context: Context) = card(443) { c, p ->
        val today = LocalDate.now()
        val first = today.withDayOfMonth(1)
        val month = today.month.getDisplayName(TextStyle.SHORT, Locale.US).uppercase()
        dotText(c, p, "$month ${today.year}", 221f, 34f, 7f)
        p.textSize = 24f
        "MTWTFSS".forEachIndexed { i, d -> c.drawText(d.toString(), 59f + i * 54, 120f, p) }
        for (day in 1..today.lengthOfMonth()) {
            val n = first.dayOfWeek.value - 2 + day
            val x = 59f + n % 7 * 54
            val y = 158f + n / 7 * 48
            p.color = if (day == today.dayOfMonth) RED else Color.rgb(45, 45, 45)
            c.drawRoundRect(x - 24, y - 21, x + 24, y + 21, 12f, 12f, p)
            p.color = Color.WHITE
            c.drawText(day.toString(), x, y + 8, p)
        }
    }
}

class DateWidget : DotWidget() {
    override val title = "DATE"
    override fun render(context: Context) = card(443) { c, p ->
        dotText(c, p, weekday(), 221f, 60f, 7f)
        p.typeface = Typeface.SERIF
        p.textSize = 250f
        c.drawText(LocalDate.now().dayOfMonth.toString(), 221f, 360f, p)
    }
}

class PillWidget : DotWidget() {
    override val title = "PILL"
    override fun render(context: Context): Bitmap {
        val level = BatteryWidget().read(context).percent
        return card(200) { c, p ->
            p.typeface = Typeface.SERIF
            p.textSize = 70f
            c.drawText("$level%", 130f, 124f, p)
            for (i in 0 until 3) {
                val x = 260f + i * 48
                p.color = Color.rgb(80, 80, 80)
                c.drawRoundRect(x, 45f, x + 34, 155f, 17f, 17f, p)
                val fill = (level * 3 / 100f - i).coerceIn(0f, 1f)
                c.save()
                c.clipRect(x, 155 - 110 * fill, x + 34, 155f)
                p.color = if (level <= 33) RED else Color.WHITE
                c.drawRoundRect(x, 45f, x + 34, 155f, 17f, 17f, p)
                c.restore()
            }
        }
    }
}
