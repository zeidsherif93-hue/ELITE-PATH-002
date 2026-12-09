package com.elitepath.academy

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.min

/**
 * Fully local visual demo. This screen deliberately does not load a website,
 * YouTube search, remote iframe, or any other external media.
 */
class ExerciseDemoActivity : androidx.activity.ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = intent.getStringExtra("exercise_title") ?: "محاكاة حركة كروية"
        window.statusBarColor = Color.rgb(4, 9, 12)
        window.navigationBarColor = Color.rgb(4, 9, 12)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(16))
            setBackgroundColor(Color.rgb(4, 9, 12))
        }
        val back = TextView(this).apply {
            text = "‹   رجوع إلى الأكاديمية"
            textSize = 15f
            setTextColor(Color.rgb(255, 200, 87))
            setPadding(0, dp(4), 0, dp(16))
            setOnClickListener { finish() }
        }
        root.addView(back)
        root.addView(TextView(this).apply {
            text = title
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "ELITE PATH  •  OFFLINE MOVEMENT LAB"
            textSize = 9f
            letterSpacing = .12f
            setTextColor(Color.rgb(32, 217, 154))
            setPadding(0, dp(6), 0, dp(14))
        })
        root.addView(OfflineFootballDemoView(this, title), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(270)
        ))
        root.addView(TextView(this).apply {
            text = "محاكاة مرئية أصلية تعمل من داخل التطبيق دون إنترنت. راقب مسار اللاعب والكرة، ثم طبّق الفكرة تدريجيًا في مساحة آمنة ومع زميل أو مدرب."
            textSize = 13f
            setTextColor(Color.rgb(194, 210, 204))
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(0, dp(16), 0, dp(12))
        })
        root.addView(TextView(this).apply {
            text = "ملاحظة: هذا رسم تكتيكي متحرك للتوضيح، وليس تسجيل فيديو حقيقيًا لأداء لاعب."
            textSize = 11f
            setTextColor(Color.rgb(255, 210, 115))
        })
        setContentView(root)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

private class OfflineFootballDemoView(context: Context, private val title: String) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 2400L
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.REVERSE
        interpolator = AccelerateDecelerateInterpolator()
        addUpdateListener {
            phase = it.animatedValue as Float
            invalidate()
        }
    }

    private val home = Color.rgb(45, 220, 157)
    private val away = Color.rgb(255, 105, 126)
    private val gold = Color.rgb(255, 205, 105)
    private val white = Color.rgb(236, 247, 241)

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val field = RectF(2f, 2f, w - 2f, h - 2f)
        paint.color = Color.rgb(9, 63, 43)
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(field, 22f, 22f, paint)
        paint.color = Color.argb(150, 225, 255, 236)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawRoundRect(RectF(14f, 14f, w - 14f, h - 14f), 12f, 12f, paint)
        canvas.drawLine(w / 2f, 14f, w / 2f, h - 14f, paint)
        canvas.drawCircle(w / 2f, h / 2f, min(w, h) * .13f, paint)

        val key = title.lowercase()
        val route = when {
            key.contains("عرض") || key.contains("cross") -> listOf(.12f to .72f, .36f to .58f, .68f to .38f, .88f to .24f)
            key.contains("تسديد") || key.contains("shoot") -> listOf(.18f to .70f, .45f to .54f, .72f to .34f)
            key.contains("دفاع") || key.contains("اعتراض") || key.contains("defend") -> listOf(.78f to .42f, .62f to .50f, .42f to .58f)
            key.contains("مراوغ") || key.contains("drib") -> listOf(.16f to .68f, .34f to .52f, .52f to .66f, .72f to .34f)
            else -> listOf(.16f to .68f, .42f to .48f, .70f to .62f, .84f to .30f)
        }
        val points = route.map { Offset2(it.first * w, it.second * h) }
        val path = Path().apply {
            points.forEachIndexed { index, p ->
                if (index == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
        }
        paint.color = gold
        paint.strokeWidth = 5f
        paint.style = Paint.Style.STROKE
        paint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(13f, 9f), 0f)
        canvas.drawPath(path, paint)
        paint.pathEffect = null

        val homePoints = listOf(.18f to .68f, .42f to .48f, .70f to .62f, .84f to .30f)
        val awayPoints = listOf(.34f to .26f, .56f to .24f, .74f to .42f)
        homePoints.forEach { drawPlayer(canvas, it.first * w, it.second * h, home) }
        awayPoints.forEach { drawPlayer(canvas, it.first * w, it.second * h, away) }

        val scaled = phase * (points.size - 1)
        val segment = scaled.toInt().coerceIn(0, points.size - 2)
        val fraction = (scaled - segment).coerceIn(0f, 1f)
        val a = points[segment]
        val b = points[segment + 1]
        val bx = a.x + (b.x - a.x) * fraction
        val by = a.y + (b.y - a.y) * fraction
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(bx, by, 10f, paint)
        paint.color = Color.rgb(16, 26, 24)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawCircle(bx, by, 10f, paint)
        paint.style = Paint.Style.FILL
        paint.color = white
        paint.textSize = 23f
        paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        canvas.drawText("ELITE PATH  •  VISUAL PLAY", 24f, h - 28f, paint)
    }

    private fun drawPlayer(canvas: Canvas, x: Float, y: Float, color: Int) {
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(110, 0, 0, 0)
        canvas.drawCircle(x, y + 3f, 16f, paint)
        paint.color = color
        canvas.drawCircle(x, y, 13f, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, 4f, paint)
    }

    private data class Offset2(val x: Float, val y: Float)
}
