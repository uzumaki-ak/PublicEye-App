// ui/screens/onboarding/OnboardingViewModel.kt
// Manages the onboarding flow: checks permissions and tracks which steps are done.

package com.vouch.app.ui.screens.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.vouch.app.core.utils.PermissionHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    private val _hasUsagePermission = MutableStateFlow(false)
    val hasUsagePermission: StateFlow<Boolean> = _hasUsagePermission

    private val _hasAccessibilityPermission = MutableStateFlow(false)
    val hasAccessibilityPermission: StateFlow<Boolean> = _hasAccessibilityPermission
    private val _hasOverlayPermission = MutableStateFlow(false)
    val hasOverlayPermission: StateFlow<Boolean> = _hasOverlayPermission

    // Check current permission state (call on resume)
    fun checkPermissions() {
        val ctx = getApplication<Application>()
        _hasUsagePermission.value = PermissionHelper.hasUsageStatsPermission(ctx)
        _hasAccessibilityPermission.value = PermissionHelper.hasAccessibilityPermission(ctx)
        _hasOverlayPermission.value = PermissionHelper.hasOverlayPermission(ctx)
    }

    fun openUsageSettings() = PermissionHelper.openUsageAccessSettings(getApplication())
    fun openAccessibilitySettings() = PermissionHelper.openAccessibilitySettings(getApplication())
    fun openOverlaySettings() = PermissionHelper.openOverlaySettings(getApplication())
    fun allGranted() = _hasUsagePermission.value && _hasAccessibilityPermission.value
}
