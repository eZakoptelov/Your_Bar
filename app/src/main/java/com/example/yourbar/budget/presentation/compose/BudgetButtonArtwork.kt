package com.example.yourbar.budget.presentation.compose

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.BlurMaskFilter
import android.graphics.Color
import android.graphics.Typeface

/** Original ButtonGeneral drawing algorithm, independent of View and its lifecycle. */
internal class BudgetButtonArtwork(
    private val width: Int,
    private val height: Int,
    private val density: Float,
    private val buttonText: String,
    private val isActive: Boolean,
    private val neonColor: Int,
    private val buttonTextColor: Int,
    private val buttonTextSize: Float
) {
    private val showArrow = true
    private fun dp(value: Float): Float = value * density

    private val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val neonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(0.8f)
    }
    private val neonGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = 0x665149C9
        maskFilter = BlurMaskFilter(
            dp(3f),
            BlurMaskFilter.Blur.NORMAL
        )
    }

    private val metalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
    }

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private fun drawButtonText(canvas: Canvas) {

        val lines = buttonText.split("\n")

        val leftPadding = dp(25f)
        val rightPadding = if (showArrow) dp(55f) else dp(25f)

        val availableWidth = (width - leftPadding - rightPadding).coerceAtLeast(1f)
        val centerX = leftPadding + availableWidth / 2f

        val lineSpacing = dp(5f)

        val paints = lines.map { line ->
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = buttonTextColor
                textSize = buttonTextSize
                typeface = Typeface.create(
                    "sans-serif-medium",
                    Typeface.NORMAL
                )
                textAlign = Paint.Align.CENTER
                style = Paint.Style.FILL

                val textWidth = measureText(line)

                if (textWidth > availableWidth) {
                    textSize *= availableWidth / textWidth
                }
            }
        }

        val totalHeight = paints.sumOf {
            (it.fontMetrics.descent - it.fontMetrics.ascent).toDouble()
        }.toFloat() + lineSpacing * (lines.size - 1)

        var top = (height - totalHeight) / 2f

        lines.forEachIndexed { index, line ->

            val paint = paints[index]
            val metrics = paint.fontMetrics

            val baseline = top - metrics.ascent

            canvas.drawText(
                line,
                centerX,
                baseline,
                paint
            )

            top += metrics.descent - metrics.ascent + lineSpacing
        }
    }
    private fun drawArrow(canvas: Canvas) {

        if (!showArrow) return

        val centerX = width - dp(28f)
        val centerY = height / 2f
        val size = dp(10f)
        val gap = dp(7f)

        // Цвет стрелок зависит от состояния кнопки
        arrowPaint.color = if (neonColor == 0xFF32CD65.toInt()) {
            0xFF16833B.toInt() // Тёмно-зелёный
        } else {
            0xFF252A32.toInt() // Тёмный графит
        }

        for (i in 0..1) {

            val x = centerX - i * gap

            val path = Path().apply {
                moveTo(x - size, centerY - size)
                lineTo(x, centerY)
                lineTo(x - size, centerY + size)
            }

            canvas.drawPath(path, arrowPaint)
        }
    }

    private fun createButtonPath(
        rect: RectF,
        corner: Float
    ): Path {

        return Path().apply {
            moveTo(rect.left + corner, rect.top)

            lineTo(rect.right - corner, rect.top)
            lineTo(rect.right, rect.top + corner)

            lineTo(rect.right, rect.bottom - corner)
            lineTo(rect.right - corner, rect.bottom)

            lineTo(rect.left + corner, rect.bottom)
            lineTo(rect.left, rect.bottom - corner)

            lineTo(rect.left, rect.top + corner)

            close()
        }
    }

    fun draw(canvas: Canvas) {

        val width = this.width.toFloat()
        val height = this.height.toFloat()

        if (width <= 0f || height <= 0f) return

        // 1. Внешний тёмный металлический корпус
        val outerRect = RectF(
            dp(4.5f),
            dp(4.5f),
            width - dp(4.5f),
            height - dp(4.5f)
        )

        val outerPath = createButtonPath(outerRect, dp(14f))

        framePaint.shader = LinearGradient(
            0f, 0f, 0f, height,
            intArrayOf(
                0xFF858B95.toInt(),
                0xFF454B56.toInt(),
                0xFF737A85.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawPath(outerPath, framePaint)
        framePaint.shader = null

        // 2. Тонкая неоновая нить
        val neonRect = RectF(
            dp(7f),
            dp(7f),
            width - dp(7f),
            height - dp(7f)
        )

        val neonPath = createButtonPath(neonRect, dp(11f))

        // Мягкое свечение — цвет зависит от состояния кнопки
        neonGlowPaint.color = android.graphics.Color.argb(
            90,
            android.graphics.Color.red(neonColor),
            android.graphics.Color.green(neonColor),
            android.graphics.Color.blue(neonColor)
        )
        neonGlowPaint.strokeWidth = dp(2f)

        canvas.drawPath(neonPath, neonGlowPaint)

        // Яркая тонкая линия неона
        neonPaint.color = neonColor
        neonPaint.strokeWidth = dp(0.8f)

        canvas.drawPath(neonPath, neonPaint)

        // 3. Внутренняя поверхность кнопки

        val metalRect = RectF(
            dp(9f),
            dp(9f),
            width - dp(9f),
            height - dp(9f)
        )

        metalPaint.shader = if (isActive) {
            LinearGradient(
                0f, 0f, 0f, height,
                intArrayOf(
                    0xFFB9FFD2.toInt(),
                    0xFF20D96B.toInt(),
                    0xFF00B956.toInt(),
                    0xFF008B43.toInt()
                ),
                null,
                Shader.TileMode.CLAMP
            )
        } else {
            LinearGradient(
                0f, 0f, 0f, height,
                intArrayOf(
                    0xFFE5E7EA.toInt(),
                    0xFF9DA3AC.toInt(),
                    0xFFD8DCE0.toInt(),
                    0xFF858C96.toInt()
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }

        canvas.drawPath(
            createButtonPath(metalRect, dp(10f)),
            metalPaint
        )

        metalPaint.shader = null

// Рамка выбранного изделия
        if (isActive) {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = dp(2.5f)
                color = 0xFF006B35.toInt()
            }

            canvas.drawPath(
                createButtonPath(metalRect, dp(10f)),
                borderPaint
            )
        }
        // 4. Верхний светлый металлический кант
        val highlightRect = RectF(
            dp(10f),
            dp(10f),
            width - dp(10f),
            height - dp(10f)
        )

        highlightPaint.shader = LinearGradient(
            0f, 0f, 0f, height,
            intArrayOf(
                0xFFFFFFFF.toInt(),
                0x669FA5AD,
                0x00FFFFFF
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawPath(
            createButtonPath(highlightRect, dp(9f)),
            highlightPaint
        )

        highlightPaint.shader = null


// 5. Нижняя светящаяся полоска
        val bottomPath = Path().apply {
            moveTo(dp(20f), height - dp(12f))
            lineTo(width - dp(20f), height - dp(12f))
        }

// Мягкое свечение
        neonGlowPaint.color = android.graphics.Color.argb(
            110,
            android.graphics.Color.red(neonColor),
            android.graphics.Color.green(neonColor),
            android.graphics.Color.blue(neonColor)
        )
        neonGlowPaint.strokeWidth = dp(2.5f)

        canvas.drawPath(bottomPath, neonGlowPaint)

// Яркая центральная линия
        neonPaint.color = neonColor
        neonPaint.strokeWidth = dp(1.2f)

        canvas.drawPath(bottomPath, neonPaint)

        // 6. Линии шлифованного металла
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x22FFFFFF
            strokeWidth = dp(1.3f)
        }

        var y = dp(16f)

        while (y < height - dp(16f)) {
            canvas.drawLine(
                dp(20f),
                y,
                width - dp(20f),
                y,
                linePaint
            )

            y += dp(3f)
        }

        // 7. Объёмная надпись
        drawButtonText(canvas)

        if (isActive) {
            drawSelectedCheck(canvas)
        } else {
            drawArrow(canvas)
        }
    }
    private fun drawSelectedCheck(canvas: Canvas) {
        val cx = width - dp(28f)
        val cy = height / 2f

        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF006B35.toInt()
            style = Paint.Style.FILL
        }

        val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = dp(2.8f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        canvas.drawCircle(cx, cy, dp(12f), circlePaint)

        val path = Path().apply {
            moveTo(cx - dp(5f), cy)
            lineTo(cx - dp(1f), cy + dp(4f))
            lineTo(cx + dp(6f), cy - dp(5f))
        }

        canvas.drawPath(path, checkPaint)
    }

}
