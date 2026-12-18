package com.klaver.commons.views

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.PathInterpolator
import androidx.core.animation.doOnEnd
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.withScale
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.klaver.commons.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Letter column used to jump through an alphabetical list.
 *
 * While the finger drags along the column, the letters around it bend to the left following a
 * raised-cosine (half sine period) bell centred on the finger, and the selected letter is shown
 * large in a bubble further left.
 *
 * The view is wider than the visible column so the wave and the bubble have room to be drawn:
 * only touches starting on the column itself are consumed, the others go to the views below.
 */
class WaveFastScroller @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var textColor = Color.BLACK
        set(value) {
            field = value
            invalidate()
        }

    var pressedTextColor = Color.BLACK
        set(value) {
            field = value
            invalidate()
        }

    var thumbColor = Color.BLACK
        set(value) {
            field = value
            invalidate()
        }

    var thumbTextColor = Color.WHITE
        set(value) {
            field = value
            invalidate()
        }

    /** drawn behind the letter column only, not behind the wave area */
    var columnBackgroundColor = Color.TRANSPARENT
        set(value) {
            field = value
            invalidate()
        }

    private val density = resources.displayMetrics.density
    private val columnWidth = 32 * density
    private val textPadding = resources.getDimension(R.dimen.ardoise_space_1)
    private val waveAmplitude = 56 * density
    private val thumbSize = resources.getDimension(R.dimen.ardoise_fab)
    private val thumbGap = resources.getDimension(R.dimen.ardoise_space_4)
    private val thumbEdgeMargin = resources.getDimension(R.dimen.ardoise_space_2)

    private val baseTypeface = ResourcesCompat.getFont(context, R.font.figtree) ?: Typeface.DEFAULT
    private val regularTypeface = Typeface.create(baseTypeface, 400, false)
    private val selectedTypeface = Typeface.create(baseTypeface, 700, false)

    private val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = resources.getDimension(R.dimen.ardoise_text_subtext)
        typeface = regularTypeface
    }
    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val thumbTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = resources.getDimension(R.dimen.ardoise_text_title)
        typeface = Typeface.create(baseTypeface, 600, false)
    }
    private val columnPaint = Paint()

    private val naturalLineHeight: Float
    private val letterBaselineShift: Float
    private val thumbBaselineShift: Float
    private val maxLetterHalfWidth: Float

    init {
        val letterMetrics = letterPaint.fontMetrics
        naturalLineHeight = letterMetrics.descent - letterMetrics.ascent + textPadding
        letterBaselineShift = -(letterMetrics.ascent + letterMetrics.descent) / 2
        val thumbMetrics = thumbTextPaint.fontMetrics
        thumbBaselineShift = -(thumbMetrics.ascent + thumbMetrics.descent) / 2
        letterPaint.typeface = selectedTypeface
        maxLetterHalfWidth = letterPaint.measureText("W") * (1 + MAX_EXTRA_SCALE) / 2
        letterPaint.typeface = regularTypeface
    }

    private var recyclerView: RecyclerView? = null
    private var letters = emptyList<String>()
    private var letterPositions = IntArray(0)

    // shrunk below its natural value when the column has less room than it needs
    private var lineHeight = naturalLineHeight

    private var isDragging = false
    private var touchY = 0f
    private var selectedIndex = -1

    // 0 = column at rest, 1 = wave and bubble fully shown
    private var progress = 0f
    private var progressAnimator: ValueAnimator? = null

    private val columnRight get() = (width - paddingRight).toFloat()
    private val columnLeft get() = columnRight - columnWidth
    private val columnCenterX get() = columnRight - columnWidth / 2

    /**
     * @param itemLetters the section letter of each adapter position; a blank letter is left out of the column
     */
    fun setupWithRecyclerView(recyclerView: RecyclerView, itemLetters: List<String>) {
        this.recyclerView = recyclerView

        // each letter points at its first item
        val firstPositions = LinkedHashMap<String, Int>()
        itemLetters.forEachIndexed { position, letter ->
            if (letter.isNotBlank()) {
                firstPositions.putIfAbsent(letter, position)
            }
        }

        val newLetters = firstPositions.keys.toList()
        val newPositions = firstPositions.values.toIntArray()
        if (newLetters == letters && newPositions.contentEquals(letterPositions)) {
            return
        }

        val lettersCountChanged = newLetters.size != letters.size
        letters = newLetters
        letterPositions = newPositions
        if (selectedIndex > letters.lastIndex) {
            selectedIndex = letters.lastIndex
        }

        if (lettersCountChanged) {
            // the size may stay the same, so the line height is updated right away too
            updateLineHeight()
            requestLayout()
        }
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredWidth = paddingLeft + paddingRight +
            (columnWidth / 2 + waveAmplitude + maxLetterHalfWidth + thumbGap + thumbSize + thumbEdgeMargin).roundToInt()
        val desiredHeight = paddingTop + paddingBottom + (letters.size * naturalLineHeight).roundToInt()
        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(max(desiredHeight, thumbSize.roundToInt()), heightMeasureSpec),
        )
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateLineHeight()
    }

    private fun updateLineHeight() {
        val available = (height - paddingTop - paddingBottom).toFloat()
        lineHeight = if (letters.isEmpty() || available <= 0f) {
            naturalLineHeight
        } else {
            min(naturalLineHeight, available / letters.size)
        }
    }

    private fun letterCenterY(index: Int) = paddingTop + lineHeight * (index + 0.5f)

    private fun letterIndexAt(y: Float) = ((y - paddingTop) / lineHeight).toInt().coerceIn(0, letters.lastIndex)

    /** bell of the wave at [y]: 1 at the finger, easing down to 0 [WAVE_RADIUS_LINES] lines away */
    private fun waveFactor(y: Float, waveCenterY: Float): Float {
        val distance = abs(y - waveCenterY) / (lineHeight * WAVE_RADIUS_LINES)
        return if (distance >= 1f) 0f else ((1 + cos(PI * distance)) / 2).toFloat()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (letters.isEmpty()) {
            return
        }

        if (Color.alpha(columnBackgroundColor) != 0) {
            columnPaint.color = columnBackgroundColor
            canvas.drawRect(columnLeft, 0f, columnRight, height.toFloat(), columnPaint)
        }

        // the wave stays on the first or last letter when the finger goes past the column
        val waveCenterY = touchY.coerceIn(letterCenterY(0), letterCenterY(letters.lastIndex))
        letters.forEachIndexed { index, letter ->
            val centerY = letterCenterY(index)
            val factor = if (progress > 0f) waveFactor(centerY, waveCenterY) * progress else 0f
            val centerX = columnCenterX - waveAmplitude * factor
            val scale = 1 + MAX_EXTRA_SCALE * factor
            val isSelected = index == selectedIndex && progress > 0f

            letterPaint.typeface = if (isSelected) selectedTypeface else regularTypeface
            letterPaint.color = if (isSelected) ColorUtils.blendARGB(textColor, pressedTextColor, progress) else textColor
            canvas.withScale(scale, scale, centerX, centerY) {
                drawText(letter, centerX, centerY + letterBaselineShift, letterPaint)
            }
        }

        if (progress > 0f && selectedIndex in letters.indices) {
            drawThumb(canvas, waveCenterY)
        }
    }

    private fun drawThumb(canvas: Canvas, waveCenterY: Float) {
        val radius = thumbSize / 2
        val centerX = columnCenterX - waveAmplitude - maxLetterHalfWidth - thumbGap - radius
        val centerY = waveCenterY.coerceIn(radius, max(radius, height - radius))
        val scale = THUMB_START_SCALE + (1 - THUMB_START_SCALE) * progress

        thumbPaint.color = thumbColor
        thumbPaint.alpha = (Color.alpha(thumbColor) * progress).roundToInt()
        thumbTextPaint.color = thumbTextColor
        thumbTextPaint.alpha = (Color.alpha(thumbTextColor) * progress).roundToInt()
        canvas.withScale(scale, scale, centerX, centerY) {
            drawCircle(centerX, centerY, radius, thumbPaint)
            drawText(letters[selectedIndex], centerX, centerY + thumbBaselineShift, thumbTextPaint)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val lettersBottom = paddingTop + lineHeight * letters.size
                val isOnColumn = event.x >= columnLeft && event.y >= paddingTop - lineHeight && event.y <= lettersBottom + lineHeight
                if (letters.isEmpty() || !isOnColumn) {
                    return false
                }

                // keeps the view pager and the list from taking over the gesture
                parent?.requestDisallowInterceptTouchEvent(true)
                isDragging = true
                isPressed = true
                onFingerMoved(event.y)
                animateProgressTo(1f)
            }

            MotionEvent.ACTION_MOVE -> if (isDragging) {
                onFingerMoved(event.y)
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (isDragging) {
                isDragging = false
                isPressed = false
                parent?.requestDisallowInterceptTouchEvent(false)
                animateProgressTo(0f)
            }
        }
        return isDragging
    }

    private fun onFingerMoved(y: Float) {
        touchY = y
        val index = letterIndexAt(y)
        if (index != selectedIndex) {
            selectedIndex = index
            scrollToPosition(letterPositions[index])
        }
        invalidate()
    }

    private fun scrollToPosition(position: Int) {
        val recyclerView = recyclerView ?: return
        val itemCount = recyclerView.adapter?.itemCount ?: return
        if (itemCount == 0) {
            return
        }

        recyclerView.stopScroll()
        (recyclerView.layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(position.coerceAtMost(itemCount - 1), 0)
    }

    private fun animateProgressTo(target: Float) {
        progressAnimator?.cancel()
        val isShowing = target > progress
        progressAnimator = ValueAnimator.ofFloat(progress, target).apply {
            duration = ((if (isShowing) SHOW_DURATION_MS else HIDE_DURATION_MS) * abs(target - progress)).toLong()
            interpolator = if (isShowing) showInterpolator else hideInterpolator
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            doOnEnd {
                if (!isDragging && progress == 0f) {
                    selectedIndex = -1
                    invalidate()
                }
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        progressAnimator?.cancel()
        isDragging = false
        progress = 0f
        selectedIndex = -1
    }

    private companion object {
        const val WAVE_RADIUS_LINES = 4.5f
        const val MAX_EXTRA_SCALE = 0.4f
        const val THUMB_START_SCALE = 0.6f
        const val SHOW_DURATION_MS = 180f
        const val HIDE_DURATION_MS = 260f

        // Material 3 emphasized decelerate and standard curves
        val showInterpolator = PathInterpolator(0.05f, 0.7f, 0.1f, 1f)
        val hideInterpolator = PathInterpolator(0.2f, 0f, 0f, 1f)
    }
}
