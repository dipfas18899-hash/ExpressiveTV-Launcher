package com.expressivetv.launcher

import android.view.KeyEvent
import com.expressivetv.launcher.data.NavTab
import com.expressivetv.launcher.input.AnalogAxisNavigator
import com.expressivetv.launcher.input.GlobalInputCommand
import com.expressivetv.launcher.input.UniversalKeyMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InputMappingTest {

    @Test
    fun mapsUniversalRemoteAndGamepadKeys() {
        assertEquals(GlobalInputCommand.PREVIOUS_TAB, UniversalKeyMapper.mapKeyCode(KeyEvent.KEYCODE_BUTTON_L1))
        assertEquals(GlobalInputCommand.NEXT_TAB, UniversalKeyMapper.mapKeyCode(KeyEvent.KEYCODE_BUTTON_R1))
        assertEquals(GlobalInputCommand.OPEN_CONTEXT_MENU, UniversalKeyMapper.mapKeyCode(KeyEvent.KEYCODE_MENU))
        assertEquals(GlobalInputCommand.OPEN_CONTEXT_MENU, UniversalKeyMapper.mapKeyCode(KeyEvent.KEYCODE_BUTTON_X))
        assertEquals(GlobalInputCommand.FOCUS_SEARCH, UniversalKeyMapper.mapKeyCode(KeyEvent.KEYCODE_SEARCH))
        assertEquals(GlobalInputCommand.FOCUS_SEARCH, UniversalKeyMapper.mapKeyCode(KeyEvent.KEYCODE_BUTTON_Y))
        assertEquals(GlobalInputCommand.BACK, UniversalKeyMapper.mapKeyCode(KeyEvent.KEYCODE_BUTTON_B))
        assertEquals(GlobalInputCommand.CONFIRM, UniversalKeyMapper.mapKeyCode(KeyEvent.KEYCODE_BUTTON_A))
        assertEquals(GlobalInputCommand.CONFIRM, UniversalKeyMapper.mapKeyCode(KeyEvent.KEYCODE_DPAD_CENTER))
    }

    @Test
    fun cyclesTabsWithWrapAround() {
        assertEquals(NavTab.SETTINGS, UniversalKeyMapper.cycleTab(NavTab.HOME, -1))
        assertEquals(NavTab.ALL_APPS, UniversalKeyMapper.cycleTab(NavTab.HOME, 1))
        assertEquals(NavTab.HOME, UniversalKeyMapper.cycleTab(NavTab.SETTINGS, 1))
    }

    @Test
    fun analogAxisRespectsDeadzoneAndRepeatTiming() {
        val nav = AnalogAxisNavigator(
            activationThreshold = 0.45f,
            releaseThreshold = 0.25f,
            initialRepeatMs = 300L,
            repeatIntervalMs = 150L
        )
        assertEquals(KeyEvent.KEYCODE_UNKNOWN, nav.resolveDirectionKey(0.1f, -0.2f, 0f, 0f))
        val first = nav.step(nav.resolveDirectionKey(0.8f, 0.1f, 0f, 0f), nowMs = 1000L)
        assertEquals(KeyEvent.KEYCODE_DPAD_RIGHT, first)

        // Too soon to repeat
        assertNull(nav.step(KeyEvent.KEYCODE_DPAD_RIGHT, nowMs = 1150L))

        // First repeat after initial delay
        assertEquals(KeyEvent.KEYCODE_DPAD_RIGHT, nav.step(KeyEvent.KEYCODE_DPAD_RIGHT, nowMs = 1320L))

        // Subsequent repeat after shorter interval
        assertNull(nav.step(KeyEvent.KEYCODE_DPAD_RIGHT, nowMs = 1400L))
        assertEquals(KeyEvent.KEYCODE_DPAD_RIGHT, nav.step(KeyEvent.KEYCODE_DPAD_RIGHT, nowMs = 1480L))

        // Return to neutral resets state
        assertNull(nav.step(KeyEvent.KEYCODE_UNKNOWN, nowMs = 1500L))
        assertEquals(KeyEvent.KEYCODE_DPAD_LEFT, nav.step(KeyEvent.KEYCODE_DPAD_LEFT, nowMs = 1520L))
    }
}
