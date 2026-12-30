package com.expressivetv.launcher

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import com.expressivetv.launcher.input.AnalogAxisNavigator
import com.expressivetv.launcher.input.GlobalInputCommand
import com.expressivetv.launcher.input.UniversalKeyMapper
import com.expressivetv.launcher.ui.LauncherRoot
import com.expressivetv.launcher.ui.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()
    private val analogNavigator = AnalogAxisNavigator()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContent {
            LauncherRoot(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        analogNavigator.reset()
        viewModel.refreshSystemStatuses()
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (UniversalKeyMapper.mapKeyCode(event.keyCode)) {
                GlobalInputCommand.PREVIOUS_TAB -> {
                    viewModel.cycleTab(-1)
                    return true
                }
                GlobalInputCommand.NEXT_TAB -> {
                    viewModel.cycleTab(1)
                    return true
                }
                GlobalInputCommand.FOCUS_SEARCH -> {
                    viewModel.requestSearchFocus()
                    return true
                }
                GlobalInputCommand.OPEN_CONTEXT_MENU -> {
                    if (viewModel.uiState.value.contextMenu == null) {
                        val handledByCompose = super.dispatchKeyEvent(event)
                        if (!handledByCompose) {
                            viewModel.openContextMenuForFocusedApp()
                        }
                        return true
                    }
                }
                GlobalInputCommand.BACK -> {
                    if (viewModel.handleBackPressed()) {
                        return true
                    }
                    // Consume back on Home screen so the launcher stays active instead of exiting.
                    return true
                }
                else -> Unit
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        val directionKey = analogNavigator.processMotionEvent(event)
        if (directionKey != null) {
            val now = SystemClock.uptimeMillis()
            val down = KeyEvent(now, now, KeyEvent.ACTION_DOWN, directionKey, 0)
            val up = KeyEvent(now, now, KeyEvent.ACTION_UP, directionKey, 0)
            dispatchKeyEvent(down)
            dispatchKeyEvent(up)
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }
}
