// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.TypedValue
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import androidx.core.graphics.ColorUtils
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.common.ColorType
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.brighten
import helium314.keyboard.latin.utils.prefs
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.pow

/**
 * Exact Windows 10 Mobile "Virtual Pointing Stick" (cursor trackpoint):
 * - Positioned at the authentic W10M 4-corner intersection between Z, X, and the bottom row (Emoji / Comma).
 * - Rendered as a dark charcoal circular medallion with a vibrant electric-blue center dot.
 * - Zero-lag direction reversal: changing direction immediately emits a step on the touch frame.
 * - Pure FIFO DPAD dispatch: never mixes setSelection with sendKeyEvent, eliminating jump-to-start bugs.
 */
class W10MPointingStickController(private val view: MainKeyboardView) {

    private val dm = view.resources.displayMetrics
    private fun dp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, dm)

    // Authentic Windows 10 Mobile medallion proportions (~19.6dp dark disc + ~7dp bright center dot)
    private val medallionOuterRadiusPx = dp(10.4f)
    private val medallionInnerRadiusPx = dp(9.5f)
    private val centerDotRadiusPx = dp(3.5f)

    private val activeRingRadiusPx = dp(16.5f)
    private val activeKnobRadiusPx = dp(5.4f)
    private val maxVisualDeflectionPx = dp(14.5f)

    private val hitRadiusPx = dp(14.5f)
    private val deadZonePx = dp(3.2f)
    private val maxSpeedDeflectionPx = dp(21f)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())

    private var isVisible = false
    private var anchorX = 0f
    private var anchorY = 0f

    private var activePointerId = MotionEvent.INVALID_POINTER_ID
    private var currentDx = 0f
    private var currentDy = 0f
    private var activeDirection = 0
    private var stepAccumulator = 0f
    private var lastFrameTimeMs = 0L
    private var lastHapticTimeMs = 0L

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (activePointerId == MotionEvent.INVALID_POINTER_ID) return
            val now = SystemClock.uptimeMillis()
            val dtSec = ((now - lastFrameTimeMs).coerceIn(1L, 40L)) / 1000f
            lastFrameTimeMs = now

            val dist = hypot(currentDx, currentDy)
            if (dist >= deadZonePx && activeDirection != 0) {
                val normalized = ((dist - deadZonePx) / (maxSpeedDeflectionPx - deadZonePx)).coerceIn(0f, 1f)
                val isVertical = activeDirection == KeyCode.ARROW_UP || activeDirection == KeyCode.ARROW_DOWN
                val minRate = if (isVertical) 3.0f else 5.5f
                val maxRate = if (isVertical) 13.5f else 30.0f
                val curve = normalized.pow(1.3f)
                val stepsPerSec = minRate + (maxRate - minRate) * curve

                stepAccumulator += stepsPerSec * dtSec
                while (stepAccumulator >= 1f) {
                    stepAccumulator -= 1f
                    dispatchArrow(activeDirection)
                }
            }
            handler.postDelayed(this, 16L)
        }
    }

    fun onKeyboardChanged(keyboard: Keyboard?) {
        if (keyboard == null) {
            cancel()
            isVisible = false
            return
        }
        val enabled = view.context.prefs().getBoolean(
            Settings.PREF_W10M_POINTING_STICK,
            Defaults.PREF_W10M_POINTING_STICK
        )
        if (!enabled || !keyboard.mId.element.isAlphabet) {
            cancel()
            isVisible = false
            return
        }

        val leftShift = keyboard.mShiftKeys.minByOrNull { it.drawX }
        if (leftShift == null) {
            isVisible = false
            return
        }

        val shiftRight = leftShift.drawX + leftShift.drawWidth
        // Find letter keys on the Z-M row sorted left-to-right (Z is index 0, X is index 1)
        val zRowLetters = keyboard.sortedKeys
            .filter {
                !it.isSpacer &&
                abs(it.y - leftShift.y) < leftShift.height / 2 &&
                it.drawX >= shiftRight - 4 &&
                it.code > 0
            }
            .sortedBy { it.drawX }

        val seamX = if (zRowLetters.size >= 2) {
            val zKey = zRowLetters[0]
            val xKey = zRowLetters[1]
            // Exact Windows 10 Mobile X position: vertical seam between Z and X
            (zKey.drawX + zKey.drawWidth + xKey.drawX) * 0.5f
        } else if (zRowLetters.size == 1) {
            (shiftRight + zRowLetters[0].drawX) * 0.5f
        } else {
            shiftRight.toFloat()
        }

        val refRowBottom = (zRowLetters.firstOrNull() ?: leftShift).let { it.y + it.height }
        val bottomRowTop = keyboard.sortedKeys
            .filter { !it.isSpacer && it.y >= refRowBottom - 4 }
            .minOfOrNull { it.y }

        val seamY = if (bottomRowTop != null) {
            // Exact Windows 10 Mobile Y position: horizontal seam between Z-row and Spacebar/Emoji row
            (refRowBottom + bottomRowTop) * 0.5f
        } else {
            refRowBottom.toFloat()
        }

        anchorX = seamX + view.paddingLeft
        anchorY = seamY + view.paddingTop
        isVisible = true
    }

    fun cancel() {
        if (activePointerId != MotionEvent.INVALID_POINTER_ID) {
            activePointerId = MotionEvent.INVALID_POINTER_ID
            currentDx = 0f
            currentDy = 0f
            activeDirection = 0
            stepAccumulator = 0f
            handler.removeCallbacks(tickRunnable)
            view.dispatchPointingStickEnd()
            view.invalidate()
        }
    }

    fun isActive(): Boolean = activePointerId != MotionEvent.INVALID_POINTER_ID

    fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isVisible) return false

        val action = event.actionMasked
        val actionIndex = event.actionIndex

        if (activePointerId == MotionEvent.INVALID_POINTER_ID) {
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                val x = event.getX(actionIndex)
                val y = event.getY(actionIndex)
                if (hypot(x - anchorX, y - anchorY) <= hitRadiusPx) {
                    activePointerId = event.getPointerId(actionIndex)
                    currentDx = 0f
                    currentDy = 0f
                    activeDirection = 0
                    stepAccumulator = 0f
                    lastFrameTimeMs = SystemClock.uptimeMillis()
                    view.dispatchPointingStickStart()
                    performMicroTick(force = true)
                    handler.removeCallbacks(tickRunnable)
                    handler.postDelayed(tickRunnable, 16L)
                    view.invalidate()
                    return true
                }
            }
            return false
        }

        when (action) {
            MotionEvent.ACTION_MOVE -> {
                val pointerIndex = event.findPointerIndex(activePointerId)
                if (pointerIndex >= 0) {
                    currentDx = event.getX(pointerIndex) - anchorX
                    currentDy = event.getY(pointerIndex) - anchorY
                    val dist = hypot(currentDx, currentDy)

                    if (dist < deadZonePx) {
                        activeDirection = 0
                        stepAccumulator = 0f
                    } else {
                        val newDirection = resolveDirection(currentDx, currentDy, activeDirection)
                        if (newDirection != activeDirection) {
                            // Instant 0ms response on initial tilt AND on any direction change!
                            activeDirection = newDirection
                            // Brief repeat delay (-0.30 step ~= 50-80ms) so quick micro-tilts move exactly 1 char
                            stepAccumulator = -0.30f
                            dispatchArrow(newDirection)
                        }
                    }
                    view.invalidate()
                }
                return event.pointerCount == 1
            }
            MotionEvent.ACTION_POINTER_UP -> {
                val pointerId = event.getPointerId(actionIndex)
                if (pointerId == activePointerId) {
                    cancel()
                    return true
                }
                return false
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                cancel()
                return true
            }
        }
        return event.pointerCount == 1
    }

    private fun resolveDirection(dx: Float, dy: Float, currentDir: Int): Int {
        val absX = abs(dx)
        val absY = abs(dy)
        // Small axis hysteresis prevents jitter when thumb moves at ~45° diagonal
        val wasVertical = currentDir == KeyCode.ARROW_UP || currentDir == KeyCode.ARROW_DOWN
        val wasHorizontal = currentDir == KeyCode.ARROW_LEFT || currentDir == KeyCode.ARROW_RIGHT
        val isVertical = when {
            wasVertical -> absY >= absX * 0.85f
            wasHorizontal -> absY > absX * 1.18f
            else -> absY > absX * 1.05f
        }
        return if (isVertical) {
            if (dy < 0f) KeyCode.ARROW_UP else KeyCode.ARROW_DOWN
        } else {
            if (dx < 0f) KeyCode.ARROW_LEFT else KeyCode.ARROW_RIGHT
        }
    }

    private fun dispatchArrow(arrowCode: Int) {
        val keyboard = view.keyboard ?: return
        val selectText = keyboard.mId.element.isAlphabetShiftedManually
        view.dispatchPointingStickMove(arrowCode, selectText)
        performMicroTick(force = false)
    }

    private fun performMicroTick(force: Boolean) {
        if (Settings.getValues()?.mVibrateOn != true) return
        val now = SystemClock.uptimeMillis()
        if (!force && now - lastHapticTimeMs < 36L) return
        lastHapticTimeMs = now
        view.performHapticFeedback(
            HapticFeedbackConstants.CLOCK_TICK,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        )
    }

    fun onDraw(canvas: Canvas) {
        if (!isVisible) return
        val colors = Settings.getValues()?.mColors ?: return
        val rawAccent = colors.get(ColorType.ACTION_KEY_BACKGROUND)
        // Match the bright electric blue center dot (#2880F0) seen on Windows 10 Mobile dark keyboard
        val brightDotColor = if (rawAccent == -0xff8729 /* #0078D7 */) {
            0xFF2B88F5.toInt()
        } else {
            brighten(rawAccent)
        }
        val isShiftSelectMode = view.keyboard?.mId?.element?.isAlphabetShiftedManually == true

        if (activePointerId == MotionEvent.INVALID_POINTER_ID) {
            // 1. Dark outer border matching W10M key gap (#121212)
            paint.style = Paint.Style.FILL
            paint.color = 0xFF121212.toInt()
            canvas.drawCircle(anchorX, anchorY, medallionOuterRadiusPx, paint)

            // 2. Signature W10M circular charcoal medallion (#232323) nestled at Z / X / Emoji / Comma intersection
            paint.color = 0xFF232323.toInt()
            canvas.drawCircle(anchorX, anchorY, medallionInnerRadiusPx, paint)

            // 3. Crisp electric accent dot in the center
            paint.color = brightDotColor
            canvas.drawCircle(anchorX, anchorY, centerDotRadiusPx, paint)

            // 4. Selection indicator ring when Shift is active
            if (isShiftSelectMode) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(1.2f)
                paint.color = brightDotColor
                canvas.drawCircle(anchorX, anchorY, medallionInnerRadiusPx - dp(0.6f), paint)
            }
        } else {
            // Active analog thumbstick visual
            paint.style = Paint.Style.FILL
            paint.color = 0xDD1A1A1A.toInt()
            canvas.drawCircle(anchorX, anchorY, activeRingRadiusPx, paint)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(1.4f)
            paint.color = ColorUtils.setAlphaComponent(brightDotColor, 200)
            canvas.drawCircle(anchorX, anchorY, activeRingRadiusPx, paint)

            val dist = hypot(currentDx, currentDy)
            val scale = if (dist > maxVisualDeflectionPx && dist > 0f) maxVisualDeflectionPx / dist else 1f
            val knobX = anchorX + currentDx * scale
            val knobY = anchorY + currentDy * scale

            paint.style = Paint.Style.FILL
            paint.color = brightDotColor
            canvas.drawCircle(knobX, knobY, activeKnobRadiusPx, paint)

            if (isShiftSelectMode) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(1.3f)
                paint.color = Color.WHITE
                canvas.drawCircle(knobX, knobY, activeKnobRadiusPx, paint)
            }
        }
    }
}
