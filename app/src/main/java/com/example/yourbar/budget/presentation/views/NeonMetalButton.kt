package com.example.yourbar.budget.presentation.views

import android.R.attr.clipChildren
import android.R.attr.clipToPadding
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.animation.ValueAnimator
import android.view.animation.DecelerateInterpolator

class NeonMetalButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val BUTTON_HEIGHT_DP = 90f
        private const val TEXT_SIZE_SP = 18f
        private const val MIN_TEXT_SIZE_SP = 12f
    }

    private val density = resources.displayMetrics.density

    private val surfacePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    // Мягкое внешнее свечение
    private val neonGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
        color = 0xFF5149C9.toInt()
        maskFilter = BlurMaskFilter(
            5f * density,
            BlurMaskFilter.Blur.NORMAL
        )
        alpha = 100
    }
    // Основная неоновая нить
    private val neonCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
        color = 0xFF5149C9.toInt()
    }
    private val textShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF777D86.toInt()
        textSize = TEXT_SIZE_SP * resources.displayMetrics.scaledDensity
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = TEXT_SIZE_SP * resources.displayMetrics.scaledDensity
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }

    private var buttonTitle = "Параметры барной станции"
    fun setTitle(title: String) {
        buttonTitle = title
        invalidate()
    }

    private val neonRect = RectF()

    private val surfaceRect = RectF()

    private val cornerRadius = 14f * density
    private var isPressed = false
    private var pressProgress = 0f
    private var pressAnimator: ValueAnimator? = null

    override fun onMeasure(
        widthMeasureSpec: Int,
        heightMeasureSpec: Int
    ) {
        val desiredHeight = (BUTTON_HEIGHT_DP * density).toInt()

        val desiredWidth = (280f * density).toInt()

        val measuredWidth = resolveSize(
            desiredWidth,
            widthMeasureSpec
        )

        val measuredHeight = resolveSize(
            desiredHeight,
            heightMeasureSpec
        )

        setMeasuredDimension(
            measuredWidth,
            measuredHeight
        )
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pressOffset = 2f * density * pressProgress

        canvas.save()
        canvas.translate(0f, pressOffset)

        val w = width.toFloat()
        val h = height.toFloat()

        surfaceRect.set(
            8f * density,
            8f * density,
            w - 8f * density,
            h - 8f * density
        )

        // Светлая металлическая поверхность
        surfacePaint.shader = android.graphics.LinearGradient(
            0f,
            surfaceRect.top,
            0f,
            surfaceRect.bottom,
            intArrayOf(
                0xFFFFFFFF.toInt(),
                0xFFF8F9FB.toInt(),
                0xFFE8EBF0.toInt()
            ),
            null,
            android.graphics.Shader.TileMode.CLAMP
        )

        neonGlowPaint.alpha = (
                100 + 100 * pressProgress
                ).toInt().coerceIn(0, 255)

        neonGlowPaint.strokeWidth = (
                1.5f + 0.5f * pressProgress
                ) * density

        // Усиливаем яркость при нажатии
        neonCorePaint.alpha = (
                200 + 55 * pressProgress
                ).toInt().coerceIn(0, 255)

// Рисуем основную неоновую нить
        canvas.drawRoundRect(
            neonRect,
            cornerRadius,
            cornerRadius,
            neonCorePaint
        )
        surfacePaint.shader = null
        // Прямоугольник неоновой окантовки
        neonRect.set(
            surfaceRect.left + 1f * density,
            surfaceRect.top + 1f * density,
            surfaceRect.right - 1f * density,
            surfaceRect.bottom - 1f * density
        )

// Сначала мягкое свечение
        canvas.drawRoundRect(
            neonRect,
            cornerRadius,
            cornerRadius,
            neonGlowPaint
        )

// Затем сама тонкая неоновая линия
        canvas.drawRoundRect(
            neonRect,
            cornerRadius,
            cornerRadius,
            neonCorePaint
        )
        updateTextSize()
        // Центрируем текст по вертикали и горизонтали
        val textX = width / 2f
        val textY = height / 2f -
                (textPaint.ascent() + textPaint.descent()) / 2f

// Нижняя тень создаёт эффект объёма
        canvas.drawText(
            buttonTitle,
            textX + 1f * density,
            textY + 2f * density,
            textShadowPaint
        )

// Металлический градиент букв
        textPaint.shader = LinearGradient(
            0f,
            textY - 18f * density,
            0f,
            textY + 5f * density,
            intArrayOf(
                0xFFFFFFFF.toInt(),
                0xFF777F8A.toInt(),
                0xFFE8EBEF.toInt(),
                0xFF626A75.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawText(
            buttonTitle,
            textX,
            textY,
            textPaint
        )

        textPaint.shader = null
        canvas.restore()
    }

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)

        isClickable = true
        isFocusable = true
    }


    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {

            MotionEvent.ACTION_DOWN -> {
                isPressed = true
                animatePress(true)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val isInside = event.x >= 0 &&
                        event.x <= width &&
                        event.y >= 0 &&
                        event.y <= height

                if (isPressed != isInside) {
                    isPressed = isInside
                    animatePress(isPressed)
                }

                return true
            }

            MotionEvent.ACTION_UP -> {
                val shouldClick = isPressed

                isPressed = false
                animatePress(false)

                if (shouldClick) {
                    performClick()
                }

                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                animatePress(false)
                return true
            }
        }

        return true
    }
    private fun animatePress(pressed: Boolean) {
        pressAnimator?.cancel()

        pressAnimator = ValueAnimator.ofFloat(
            pressProgress,
            if (pressed) 1f else 0f
        ).apply {
            duration = 120L
            interpolator = DecelerateInterpolator()

            addUpdateListener { animator ->
                pressProgress = animator.animatedValue as Float
                invalidate()
            }

            start()
        }
    }
    private fun updateTextSize() {
        val availableWidth = width - 40f * density

        val maxTextSize = TEXT_SIZE_SP * resources.displayMetrics.scaledDensity
        val minTextSize = MIN_TEXT_SIZE_SP * resources.displayMetrics.scaledDensity

        textPaint.textSize = maxTextSize
        textShadowPaint.textSize = maxTextSize

        val textWidth = textPaint.measureText(buttonTitle)

        if (textWidth > availableWidth && availableWidth > 0f) {
            val scale = availableWidth / textWidth
            val newSize = (maxTextSize * scale).coerceAtLeast(minTextSize)

            textPaint.textSize = newSize
            textShadowPaint.textSize = newSize
        }
    }
    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

}