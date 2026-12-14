package com.oneplusisland.app

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.PathInterpolator

/** A decorative version of the launcher mark, confined to the activity. */
class IslandMark(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var progress = 0f
    private var target = 0f
    private var animation: ValueAnimator? = null

    fun setActive(active: Boolean, animate: Boolean) {
        animation?.cancel()
        target = if (active) 1f else 0f
        if (!animate || !ValueAnimator.areAnimatorsEnabled() || progress == target) {
            progress = target
            invalidate()
            return
        }
        animation = ValueAnimator.ofFloat(progress, target).apply {
            duration = if (active) 540L else 320L
            interpolator = PathInterpolator(0.25f, 0f, 0.18f, 1f)
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val unit = minOf(width / 140f, height / 52f)
        canvas.save()
        canvas.scale(unit, unit)
        val p = progress
        val end = 52f + 88f * p
        val radius = 15f + 11f * p
        paint.color = 0xff79e1ce.toInt()
        canvas.drawRoundRect(0f, 0f, end, 52f, radius, radius, paint)
        paint.color = 0xff101413.toInt()
        val r = 8f + 10f * p
        canvas.drawRoundRect(8f, 26f - r, end - 8f, 26f + r, r, r, paint)
        paint.color = 0xff79e1ce.toInt()
        val x = end - 17f - 10f * p
        val dot = 3.5f + 2f * p
        canvas.drawCircle(x, 26f, dot, paint)
        // A single expanding ripple fades away as the capsule settles.
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.alpha = (720f * p * (1f - p)).toInt()
        canvas.drawCircle(x, 26f, dot + 9f * p, paint)
        paint.style = Paint.Style.FILL
        canvas.restore()
    }

    override fun onDetachedFromWindow() {
        animation?.cancel()
        progress = target
        super.onDetachedFromWindow()
    }
}
