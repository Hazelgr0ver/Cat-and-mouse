package com.example.cat_and_mise.game_objects

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.*

class Cat (
    var x: Float,
    var y: Float,
    val radius: Float,
    private val image: Bitmap? = null,
    var speed: Float = 5f
) {
    private var directionX = (Math.random() * 2 - 1).toFloat()
    private var directionY = (Math.random() * 2 - 1).toFloat()
    private var targetDirectionX = directionX
    private var targetDirectionY = directionY
    private var changeDirectionCounter = 0
    private val changeDirectionInterval = 180
    private var movementPattern = (0..4).random()
    private var patternCounter = 0
    private var initialX = x
    private var initialY = y
    private var smoothFactor = 0.1f

    init {
        normalizeDirection()
        targetDirectionX = directionX
        targetDirectionY = directionY
    }

    fun update(width: Int, height: Int) {
        changeDirectionCounter++
        patternCounter++

        directionX += (targetDirectionX - directionX) * smoothFactor
        directionY += (targetDirectionY - directionY) * smoothFactor
        normalizeCurrentDirection()

        when (movementPattern) {
            0 -> randomMovement()
            1 -> circularMovement()
            2 -> zigzagMovement()
            3 -> horizontalMovement()
            4 -> verticalMovement()
        }

        if (patternCounter > 240) {
            movementPattern = (0..4).random()
            patternCounter = 0
        }

        x += directionX * speed
        y += directionY * speed

        // Обрабатываем границы с отскоком
        handleBoundaries(width, height)
    }

    private fun randomMovement() {
        // Случайное изменение направления
        if (changeDirectionCounter >= changeDirectionInterval) {
            directionX = (Math.random() * 2 - 1).toFloat()
            directionY = (Math.random() * 2 - 1).toFloat()
            normalizeTargetDirection()
            changeDirectionCounter = 0
        }
    }

    private fun circularMovement() {
        // Круговое движение вокруг начальной позиции
        val angle = patternCounter * 0.02f
        val circleRadius = 120f

        val targetX = initialX + cos(angle) * circleRadius
        val targetY = initialY + sin(angle) * circleRadius

        val dx = targetX - x
        val dy = targetY - y
        val distance = sqrt(dx * dx + dy * dy)

        if (distance > 5f) {
            targetDirectionX = dx / distance
            targetDirectionY = dy / distance
        }
    }

    private fun zigzagMovement() {
        // Зигзагообразное движение
        if (changeDirectionCounter >= 90) {
            targetDirectionX = -targetDirectionX
            targetDirectionY = (Math.random() * 2 - 1).toFloat()
            normalizeTargetDirection()
            changeDirectionCounter = 0
        }
    }

    private fun horizontalMovement() {
        // Горизонтальное движение туда-обратно
        targetDirectionY = 0f
        if (changeDirectionCounter >= changeDirectionInterval) {
            targetDirectionX = -targetDirectionX
            changeDirectionCounter = 0
        }
    }

    private fun verticalMovement() {
        // Вертикальное движение туда-обратно
        targetDirectionX = 0f
        if (changeDirectionCounter >= changeDirectionInterval) {
            targetDirectionY = -targetDirectionY
            changeDirectionCounter = 0
        }
    }

    private fun normalizeCurrentDirection() {
        val length = sqrt(directionX * directionX + directionY * directionY)
        if (length > 0) {
            directionX /= length
            directionY /= length
        }
    }

    private fun normalizeTargetDirection() {
        val length = sqrt(targetDirectionX * targetDirectionX + targetDirectionY * targetDirectionY)
        if (length > 0) {
            targetDirectionX /= length
            targetDirectionY /= length
        }
    }

    private fun normalizeDirection() {
        val length = sqrt(directionX * directionX + directionY * directionY)
        if (length > 0) {
            directionX /= length
            directionY /= length
        } else {
            directionX = (Math.random() * 2 - 1).toFloat()
            directionY = (Math.random() * 2 - 1).toFloat()
            normalizeDirection()
        }
    }

    private fun handleBoundaries(width: Int, height: Int) {
        var bounced = false

        if (x < radius) {
            x = radius
            targetDirectionX = abs(targetDirectionX)
            bounced = true
        }
        if (x > width - radius) {
            x = width - radius
            targetDirectionX = -abs(targetDirectionX)
            bounced = true
        }
        if (y < radius) {
            y = radius
            targetDirectionY = abs(targetDirectionY)
            bounced = true
        }
        if (y > height - radius) {
            y = height - radius
            targetDirectionY = -abs(targetDirectionY)
            bounced = true
        }

        if (bounced) {
            targetDirectionX += (Math.random() * 0.3 - 0.15).toFloat()
            targetDirectionY += (Math.random() * 0.3 - 0.15).toFloat()
            normalizeTargetDirection()
        }
    }

    fun draw(canvas: Canvas, paint: Paint) {
        if (image != null) {
            // Если изображение загружено, рисуем его
            canvas.drawBitmap(
                image,
                x - radius,
                y - radius,
                paint
            )
        } else {
            // --- Рисуем нового, более детального кота ---

            // 1. Голова (Основной круг, Коралловый/Оранжевый)
            paint.color = Color.rgb(255, 127, 80)
            canvas.drawCircle(x, y, radius, paint)

            // 2. Внешние уши (Темно-оранжевые круги, прилегающие к голове)
            paint.color = Color.rgb(220, 100, 60)
            val earSize = radius * 0.45f
            val earOffset = radius * 0.8f
            val earY = y - radius * 0.8f

            // Левое ухо
            canvas.drawCircle(x - earOffset, earY, earSize, paint)
            // Правое ухо
            canvas.drawCircle(x + earOffset, earY, earSize, paint)

            // 3. Внутренние уши (Розовые)
            paint.color = Color.rgb(255, 192, 203)
            val innerEarSize = radius * 0.2f
            val innerEarY = earY + radius * 0.1f

            // Левое внутреннее ухо
            canvas.drawCircle(x - earOffset, innerEarY, innerEarSize, paint)
            // Правое внутреннее ухо
            canvas.drawCircle(x + earOffset, innerEarY, innerEarSize, paint)

            // 4. Глаза (Желтые овалы)
            paint.color = Color.YELLOW
            val eyeWidth = radius * 0.3f
            val eyeHeight = radius * 0.4f
            val eyeXOffset = radius * 0.35f
            val eyeYOffset = y - radius * 0.2f

            // Левый глаз
            canvas.drawOval(x - eyeXOffset - eyeWidth/2, eyeYOffset - eyeHeight/2,
                x - eyeXOffset + eyeWidth/2, eyeYOffset + eyeHeight/2, paint)
            // Правый глаз
            canvas.drawOval(x + eyeXOffset - eyeWidth/2, eyeYOffset - eyeHeight/2,
                x + eyeXOffset + eyeWidth/2, eyeYOffset + eyeHeight/2, paint)

            // 5. Зрачки (Черные круги)
            paint.color = Color.BLACK
            val pupilSize = radius * 0.08f
            canvas.drawCircle(x - eyeXOffset, eyeYOffset, pupilSize, paint)
            canvas.drawCircle(x + eyeXOffset, eyeYOffset, pupilSize, paint)

            // 6. Нос (Маленький розовый круг)
            paint.color = Color.rgb(255, 105, 180)
            canvas.drawCircle(x, y + radius * 0.1f, radius * 0.1f, paint)

            // 7. Усы (Серые линии)
            paint.color = Color.GRAY
            paint.strokeWidth = 3f

            // Левые усы
            canvas.drawLine(x, y + radius * 0.1f, x - radius * 1.2f, y + radius * 0.2f, paint)
            canvas.drawLine(x, y + radius * 0.1f, x - radius * 1.2f, y + radius * 0.4f, paint)

            // Правые усы
            canvas.drawLine(x, y + radius * 0.1f, x + radius * 1.2f, y + radius * 0.2f, paint)
            canvas.drawLine(x, y + radius * 0.1f, x + radius * 1.2f, y + radius * 0.4f, paint)
        }
    }

    fun checkCollision(mouseX: Float, mouseY: Float, mouseRadius: Float): Boolean {
        val dx = x - mouseX
        val dy = y - mouseY
        val distance = sqrt(dx * dx + dy * dy)
        return distance < (radius + mouseRadius)
    }
}