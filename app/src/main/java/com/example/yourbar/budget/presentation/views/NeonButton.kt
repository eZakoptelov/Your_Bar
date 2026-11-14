package com.example.yourbar.budget.presentation.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.yourbar.R

class NeonButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var neonColor: Int = 0
        set(value) { field = value; invalidate() }

    var textColor: Int = ContextCompat.getColor(context, R.color.steel_dark)
        set(value) { field = value; invalidate() }

    var coreColor: Int = 0
        set(value) { field = value; invalidate() }

    var title: String = ""
        set(value) { field = value; invalidate() }

    // Высота кнопки в пикселях
    private var neonHeightPx: Int = (60 * resources.displayMetrics.density).toInt()
        set(value) { field = value; requestLayout() }

    // Размер текста в пикселях (из attrs)
    private var neonTextSizePx: Float = (18 * resources.displayMetrics.density)
        set(value) { field = value; invalidate() }

    var iconRes: Int = 0
        set(value) {
            field = value
            vectorIcon = if (value != 0) {
                val drawable = ContextCompat.getDrawable(context, value)?.mutate()
                drawable?.setFilterBitmap(true)  // <-- вот здесь, один раз
                drawable
            } else null
            invalidate()
        }


    private var vectorIcon: Drawable? = null

    var text: String
        get() = title
        set(value) { title = value }

    private val glowPaintOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val glowPaintInner = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 1.5f * resources.displayMetrics.density
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        color = textColor
        textSize = neonTextSizePx
    }

    // Тень и боковая грань металлических букв
    private val textDepthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        style = Paint.Style.FILL
        color = Color.rgb(85, 91, 101)
    }
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = textColor
        strokeWidth = 2.5f * resources.displayMetrics.density
    }
    private val surfacePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val neonCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 0.7f * resources.displayMetrics.density
    }

    private val textBounds = Rect()
    private val pathOuter = Path()
    private val pathInner = Path()
    private val coreRect = RectF()

    private var pressedGlow = 0f
    private var glowAnimator: ValueAnimator? = null
    private var lastClickTime = 0L

    init {
        readAttributes(attrs)
    }

    private fun readAttributes(set: AttributeSet?) {
        context.obtainStyledAttributes(set, R.styleable.NeonButton).apply {
            neonColor = getColor(
                R.styleable.NeonButton_neonColor,
                ContextCompat.getColor(context, R.color.neon_violet)
            )
            coreColor = getColor(
                R.styleable.NeonButton_neonCoreColor,
                ContextCompat.getColor(context, R.color.white)
            )
            title = getString(R.styleable.NeonButton_neonTitle) ?: ""
            val h = getDimensionPixelSize(
                R.styleable.NeonButton_neonHeight,
                (60 * resources.displayMetrics.density).toInt()
            )
            if (h > 0) neonHeightPx = h

            // Читаем размер текста
            val ts = getDimension(
                R.styleable.NeonButton_neonTextSize,
                18f * resources.displayMetrics.density
            )
            neonTextSizePx = ts

            recycle()
        }
        // Применяем сразу, чтобы textPaint был с правильным размером
        textPaint.textSize = neonTextSizePx
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            resolveSize(View.MEASURED_SIZE_MASK, widthMeasureSpec),
            neonHeightPx
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val d = resources.displayMetrics.density

        glowPaintOuter.color = neonColor
        glowPaintInner.color = neonColor
        strokePaint.color = neonColor
        corePaint.color = coreColor
        textPaint.color = textColor
        arrowPaint.color = textColor

        // Обновляем размер текста на случай, если его поменяли динамически
        textPaint.textSize = neonTextSizePx

        val insetOuter = 12f * d
        val insetInner = 8f * d
        val radius = (height - insetInner * 2f) / 2f

        val w = width.toFloat()
        val h = height.toFloat()

        // --- 1. Мягкое внешнее свечение ---

        glowPaintOuter.color = neonColor
        glowPaintOuter.strokeWidth = 3f * d

        glowPaintOuter.maskFilter = BlurMaskFilter(
            3f * d,
            BlurMaskFilter.Blur.NORMAL
        )

        pathOuter.reset()

        pathOuter.addRoundRect(
            insetOuter,
            insetOuter,
            w - insetOuter,
            h - insetOuter,
            radius + 4f * d,
            radius + 4f * d,
            Path.Direction.CW
        )
        canvas.drawPath(pathOuter, glowPaintOuter)


        // --- 2. Контур (прозрачная внутри) ---
        // --- 2. Светлая металлическая поверхность ---
        coreRect.set(insetInner, insetInner, w - insetInner, h - insetInner)

        surfacePaint.shader = LinearGradient(
            0f, insetInner,
            0f, h - insetInner,
            intArrayOf(
                Color.WHITE,
                Color.rgb(248, 249, 251),
                Color.rgb(232, 235, 240)
            ),
            null,
            Shader.TileMode.CLAMP
        )

        // --- Неоновая нить ---

        strokePaint.color = neonColor
        canvas.drawRoundRect(
            coreRect,
            radius,
            radius,
            strokePaint
        )

// --- Светлая сердцевина неона ---

        neonCorePaint.color = Color.rgb(190, 185, 255)

        canvas.drawRoundRect(
            coreRect,
            radius,
            radius,
            neonCorePaint
        )

        // --- 3. Внутреннее свечение по форме контура ---
        glowPaintInner.strokeWidth = (14f + 8f * pressedGlow) * d
        glowPaintInner.maskFilter = BlurMaskFilter(
            (6f + 6f * pressedGlow) * d,
            BlurMaskFilter.Blur.NORMAL
        )
        pathInner.reset()
        pathInner.addRoundRect(coreRect, radius, radius, Path.Direction.CW)
        canvas.save()
        canvas.clipPath(pathInner)
        canvas.drawRoundRect(coreRect, radius, radius, glowPaintInner)
        canvas.restore()

        // --- 4. Дополнительный контур ---
        canvas.drawRoundRect(coreRect, radius, radius, strokePaint)

        // --- 5. Объёмная металлическая надпись ---

        textPaint.getTextBounds(title, 0, title.length, textBounds)

        val textHeight = textBounds.height()

        val baselineY = h / 2f +
                textHeight / 2f -
                textBounds.bottom

        val centerX = w / 2f

// 1. Тёмная боковая грань и тень
        textDepthPaint.textSize = neonTextSizePx

        canvas.drawText(
            title,
            centerX + 1.2f * d,
            baselineY + 1.8f * d,
            textDepthPaint
        )

// 2. Металлическая поверхность букв
        textPaint.style = Paint.Style.FILL

        textPaint.shader = LinearGradient(
            0f,
            baselineY - textHeight,
            0f,
            baselineY + 2f * d,
            intArrayOf(
                Color.rgb(255, 255, 255),
                Color.rgb(190, 195, 203),
                Color.rgb(245, 247, 250),
                Color.rgb(125, 133, 145),
                Color.rgb(225, 228, 233)
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawText(
            title,
            centerX,
            baselineY,
            textPaint
        )

        textPaint.shader = null

        // --- 6. Иконка слева (ИСПРАВЛЕНО) ---
        vectorIcon?.let { icon ->
            val sizePx = 24f * d
            val marginPx = 22f * d

            if (sizePx > 0 && marginPx > 0) {
                 icon.setTint(textColor)  // раскомментируй при необходимости

                icon.setBounds(
                    marginPx.toInt(),
                    ((h - sizePx) / 2f).toInt(),
                    (marginPx + sizePx).toInt(),
                    ((h + sizePx) / 2f).toInt()
                )
                icon.draw(canvas)
            }
        }

        // --- 7. Шеврон справа ---
        val chevronSize = 9f * d
        val cx = w - insetOuter - 26f * d
        val cy = h / 2f
        canvas.drawLine(cx - chevronSize, cy - chevronSize, cx, cy, arrowPaint)
        canvas.drawLine(cx, cy, cx - chevronSize, cy + chevronSize, arrowPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isPressed = true
                animateGlow(1f)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                animateGlow(0f)
                if (event.actionMasked == MotionEvent.ACTION_UP) {
                    performClick()
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (now - lastClickTime < 600) return false
        lastClickTime = now
        super.performClick()
        return true
    }

    private fun animateGlow(target: Float) {
        glowAnimator?.cancel()
        glowAnimator = ValueAnimator.ofFloat(pressedGlow, target).apply {
            duration = 150
            addUpdateListener {
                pressedGlow = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        glowAnimator?.cancel()
        glowAnimator = null
    }
}
