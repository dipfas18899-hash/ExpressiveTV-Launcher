package com.expressivetv.launcher.input

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import com.expressivetv.launcher.data.NavTab

enum class GlobalInputCommand {
    PREVIOUS_TAB,
    NEXT_TAB,
    FOCUS_SEARCH,
    OPEN_CONTEXT_MENU,
    BACK,
    CONFIRM
}

object UniversalKeyMapper {

    fun mapKeyCode(keyCode: Int): GlobalInputCommand? = when (keyCode) {
        KeyEvent.KEYCODE_BUTTON_L1,
        KeyEvent.KEYCODE_PAGE_UP -> GlobalInputCommand.PREVIOUS_TAB

        KeyEvent.KEYCODE_BUTTON_R1,
        KeyEvent.KEYCODE_PAGE_DOWN -> GlobalInputCommand.NEXT_TAB

        KeyEvent.KEYCODE_SEARCH,
        KeyEvent.KEYCODE_BUTTON_Y -> GlobalInputCommand.FOCUS_SEARCH

        KeyEvent.KEYCODE_MENU,
        KeyEvent.KEYCODE_BUTTON_X -> GlobalInputCommand.OPEN_CONTEXT_MENU

        KeyEvent.KEYCODE_BACK,
        KeyEvent.KEYCODE_BUTTON_B,
        KeyEvent.KEYCODE_ESCAPE -> GlobalInputCommand.BACK

        KeyEvent.KEYCODE_DPAD_CENTER,
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_NUMPAD_ENTER,
        KeyEvent.KEYCODE_BUTTON_A -> GlobalInputCommand.CONFIRM

        else -> null
    }

    fun isConfirmKey(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_CENTER,
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_NUMPAD_ENTER,
        KeyEvent.KEYCODE_BUTTON_A -> true
        else -> false
    }

    fun cycleTab(current: NavTab, delta: Int): NavTab {
        val values = NavTab.entries
        val next = (current.ordinal + delta).mod(values.size)
        return values[next]
    }
}

/**
 * Converts gamepad analog stick and hat axes (Xbox, DualSense/DualShock, Switch Pro,
 * generic HID/XInput/DirectInput controllers) into clean D-pad direction events with
 * deadzone hysteresis and repeat throttling.
 */
class AnalogAxisNavigator(
    private val activationThreshold: Float = 0.45f,
    private val releaseThreshold: Float = 0.25f,
    private val initialRepeatMs: Long = 340L,
    private val repeatIntervalMs: Long = 140L
) {
    private var activeDirection: Int = KeyEvent.KEYCODE_UNKNOWN
    private var lastEmitMs: Long = 0L
    private var hasRepeated: Boolean = false

    fun resolveDirectionKey(
        x: Float,
        y: Float,
        hatX: Float,
        hatY: Float
    ): Int {
        val effectiveX = if (kotlin.math.abs(hatX) > kotlin.math.abs(x)) hatX else x
        val effectiveY = if (kotlin.math.abs(hatY) > kotlin.math.abs(y)) hatY else y
        val absX = kotlin.math.abs(effectiveX)
        val absY = kotlin.math.abs(effectiveY)
        val maxAxis = maxOf(absX, absY)

        val threshold = if (activeDirection != KeyEvent.KEYCODE_UNKNOWN) {
            releaseThreshold
        } else {
            activationThreshold
        }

        if (maxAxis < threshold) return KeyEvent.KEYCODE_UNKNOWN

        return if (absX >= absY) {
            if (effectiveX > 0f) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT
        } else {
            if (effectiveY > 0f) KeyEvent.KEYCODE_DPAD_DOWN else KeyEvent.KEYCODE_DPAD_UP
        }
    }

    fun processMotionEvent(event: MotionEvent, nowMs: Long = event.eventTime): Int? {
        val isJoystick = (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
            (event.source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (event.source and InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD
        if (!isJoystick || event.action != MotionEvent.ACTION_MOVE) return null

        val x = event.getAxisValue(MotionEvent.AXIS_X)
        val y = event.getAxisValue(MotionEvent.AXIS_Y)
        val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
        val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)

        return step(resolveDirectionKey(x, y, hatX, hatY), nowMs)
    }

    fun step(directionKey: Int, nowMs: Long): Int? {
        if (directionKey == KeyEvent.KEYCODE_UNKNOWN) {
            activeDirection = KeyEvent.KEYCODE_UNKNOWN
            hasRepeated = false
            return null
        }

        if (directionKey != activeDirection) {
            activeDirection = directionKey
            lastEmitMs = nowMs
            hasRepeated = false
            return directionKey
        }

        val waitMs = if (hasRepeated) repeatIntervalMs else initialRepeatMs
        if (nowMs - lastEmitMs >= waitMs) {
            lastEmitMs = nowMs
            hasRepeated = true
            return directionKey
        }
        return null
    }

    fun reset() {
        activeDirection = KeyEvent.KEYCODE_UNKNOWN
        hasRepeated = false
        lastEmitMs = 0L
    }
}
