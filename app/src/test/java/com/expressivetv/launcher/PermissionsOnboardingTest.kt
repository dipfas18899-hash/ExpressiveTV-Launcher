package com.expressivetv.launcher

import com.expressivetv.launcher.data.OnboardingStep
import com.expressivetv.launcher.data.PermissionsSnapshot
import com.expressivetv.launcher.system.PermissionsHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionsOnboardingTest {

    @Test
    fun countsInteractivePermissionsSeparatelyFromOptionalAdb() {
        val partial = PermissionsSnapshot(
            notificationsGranted = true,
            mediaGranted = false,
            installUnknownAppsGranted = true,
            usageAccessGranted = false,
            writeSettingsGranted = false,
            defaultLauncherGranted = true,
            writeSecureSettingsGranted = true
        )
        assertEquals(3, partial.grantedCount)
        assertEquals(6, partial.requiredCount)
        assertFalse(partial.allInteractiveGranted)
        assertEquals(
            listOf(
                OnboardingStep.RUNTIME_PERMISSIONS,
                OnboardingStep.USAGE_ACCESS,
                OnboardingStep.WRITE_SETTINGS
            ),
            PermissionsHelper.missingOnboardingSteps(partial)
        )
    }

    @Test
    fun reportsAllInteractiveGrantedEvenWithoutAdbSecureSettings() {
        val allInteractive = PermissionsSnapshot(
            notificationsGranted = true,
            mediaGranted = true,
            installUnknownAppsGranted = true,
            usageAccessGranted = true,
            writeSettingsGranted = true,
            defaultLauncherGranted = true,
            writeSecureSettingsGranted = false
        )
        assertEquals(6, allInteractive.grantedCount)
        assertTrue(allInteractive.allInteractiveGranted)
        assertTrue(PermissionsHelper.missingOnboardingSteps(allInteractive).isEmpty())
    }
}
