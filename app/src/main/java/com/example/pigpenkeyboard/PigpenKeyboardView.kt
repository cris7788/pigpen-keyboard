package com.example.pigpenkeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class PigpenKeyboardView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    interface KeyListener {
        fun onKeyCommit(text: String)
        fun onBackspace()
        fun onSwitchKeyboard()
    }

    var keyListener: KeyListener? = null

    // When true, keys are drawn as pigpen glyphs and commit the pigpen
    // Private-Use-Area character. When false, they act as a normal ABC keyboard.
    private var pigpenMode = true

    private val pigpenTypeface: Typeface = Typeface.createFromAsset(context.assets, "pigpen.ttf")

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textAlign = Paint.Align.CENTER
    }
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EDEAE2")
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.parseColor("#C9C2B2")
    }

    private val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

    private data class Key(val rect: RectF, val label: String, val codePoint: Int?, val action: String? = null)

    private val keys = mutableListOf<Key>()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        layoutKeys(w, h)
    }

    private fun layoutKeys(w: Int, h: Int) {
        keys.clear()
        val rowCount = rows.size + 1
        val rowH = h.toFloat() / rowCount
        rows.forEachIndexed { r, row ->
            val keyW = w.toFloat() / row.length
            row.forEachIndexed { c, ch ->
                val left = c * keyW
                val top = r * rowH
                val rect = RectF(left + 3, top + 3, left + keyW - 3, top + rowH - 3)
                val codePoint = 0xE000 + (ch - 'A')
                keys.add(Key(rect, ch.toString(), codePoint))
            }
        }
        val bottomTop = rows.size * rowH
        val bw = w.toFloat()
        keys.add(Key(RectF(3f, bottomTop + 3, bw * 0.18f - 3, h - 3f), if (pigpenMode) "ABC" else "PIG", null, "toggle"))
        keys.add(Key(RectF(bw * 0.18f + 3, bottomTop + 3, bw * 0.68f - 3, h - 3f), "space", null, "space"))
        keys.add(Key(RectF(bw * 0.68f + 3, bottomTop + 3, bw * 0.84f - 3, h - 3f), "del", null, "backspace"))
        keys.add(Key(RectF(bw * 0.84f + 3, bottomTop + 3, bw - 3, h - 3f), "\u2295", null, "switch"))
    }

    override fun onDraw(canvas: Canvas) {
        for (key in keys) {
            canvas.drawRoundRect(key.rect, 10f, 10f, keyPaint)
            canvas.drawRoundRect(key.rect, 10f, 10f, borderPaint)
            val cx = key.rect.centerX()
            val cy = key.rect.centerY()
            if (key.codePoint != null) {
                labelPaint.typeface = if (pigpenMode) pigpenTypeface else Typeface.DEFAULT
                labelPaint.textSize = key.rect.height() * 0.55f
                val label = if (pigpenMode) String(Character.toChars(key.codePoint)) else key.label
                val fm = labelPaint.fontMetrics
                canvas.drawText(label, cx, cy - (fm.ascent + fm.descent) / 2, labelPaint)
            } else {
                labelPaint.typeface = Typeface.DEFAULT
                labelPaint.textSize = key.rect.height() * 0.30f
                val fm = labelPaint.fontMetrics
                canvas.drawText(key.label, cx, cy - (fm.ascent + fm.descent) / 2, labelPaint)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val key = keys.firstOrNull { it.rect.contains(event.x, event.y) } ?: return true
            when (key.action) {
                "toggle" -> {
                    pigpenMode = !pigpenMode
                    layoutKeys(width, height)
                    invalidate()
                }
                "space" -> keyListener?.onKeyCommit(" ")
                "backspace" -> keyListener?.onBackspace()
                "switch" -> keyListener?.onSwitchKeyboard()
                else -> {
                    val cp = key.codePoint ?: return true
                    val text = if (pigpenMode) String(Character.toChars(cp)) else key.label.lowercase()
                    keyListener?.onKeyCommit(text)
                }
            }
            return true
        }
        return true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = (w * 0.42f).toInt().coerceAtLeast(500)
        setMeasuredDimension(w, h)
    }
}
