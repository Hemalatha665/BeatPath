package com.example.beatpath.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import android.animation.ValueAnimator
import kotlin.math.sin

class ECGGraphView(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private val paint = Paint().apply {
        color = Color.GREEN
        strokeWidth = 5f
        style = Paint.Style.STROKE
    }

    private val path = Path()
    private var widthSize = 0
    private var heightSize = 0
    private var offsetX = 0f  // Used for animation

    init {
        startAnimation()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        widthSize = w
        heightSize = h
    }

    private fun generateECGPath() {
        path.reset()
        val amplitude = heightSize / 4f
        val frequency = 0.05f
        for (x in 0 until widthSize step 5) {
            val y = (amplitude * sin(frequency * (x + offsetX)) + heightSize / 2).toFloat()
            if (x == 0) path.moveTo(x.toFloat(), y)
            else path.lineTo(x.toFloat(), y)
        }
    }

    private fun startAnimation() {
        val animator = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 2000  // Animation duration (adjust for speed)
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                offsetX = it.animatedValue as Float
                generateECGPath()
                invalidate()  // Redraw view
            }
        }
        animator.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawPath(path, paint)
    }
}
