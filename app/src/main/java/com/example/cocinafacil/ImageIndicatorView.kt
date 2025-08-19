package com.example.cocinafacil

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class ImageIndicatorView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var count = 0
    private var selectedPosition = 0

    private val paintActive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFFFFFFF.toInt() // blanco (activo)
    }

    private val paintInactive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFBDBDBD.toInt() // gris claro (inactivo)
    }

    private fun dpToPx(dp: Float): Float {
        return dp * resources.displayMetrics.density
    }

    private val dotRadius = dpToPx(6f)
    private val dotSpacing = dpToPx(18f)

    fun setCount(total: Int) {
        count = total
        invalidate()
    }

    fun setSelected(position: Int) {
        selectedPosition = position
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (count <= 1) return

        val totalWidth = (count - 1) * dotSpacing
        val startX = (width - totalWidth) / 2f
        val centerY = height / 2f

        for (i in 0 until count) {
            val cx = startX + i * dotSpacing
            val paint = if (i == selectedPosition) paintActive else paintInactive
            canvas.drawCircle(cx, centerY, dotRadius, paint)
        }
    }
}