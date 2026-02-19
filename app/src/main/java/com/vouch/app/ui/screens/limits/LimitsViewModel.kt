package com.vouch.app.ui.screens.limits

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.CreateLimitRequest
import com.vouch.app.core.network.LimitDto
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LimitsViewModel @Inject constructor(
    private val apiService: ApiService,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _limits = MutableStateFlow<List<LimitDto>>(emptyList())
    val limits: StateFlow<List<LimitDto>> = _limits

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val installedApps: StateFlow<List<AppInfo>> = _installedApps

    init {
        load()
        fetchInstalledApps()
    }

    private fun fetchInstalledApps() {
        viewModelScope.launch {
            _isLoading.value = true
            withContext(Dispatchers.IO) {
                val pm = context.packageManager
                val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }
                val apps = pm.queryIntentActivities(mainIntent, 0)
                    .mapNotNull { AppInfo(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
                    .distinctBy { it.packageName } // Ensure unique packages
                    .sortedBy { it.name.lowercase() }
                _installedApps.value = apps
            }
            _isLoading.value = false
        }
    }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _limits.value = apiService.getLimits().body()?.data ?: emptyList()
            } catch (_: Exception) {}
            _isLoading.value = false
        }
    }

    fun createLimit(apps: List<String>, dailyLimitSeconds: Int, activeDays: List<Int>) {
        viewModelScope.launch {
            try {
                apiService.createLimit(CreateLimitRequest("app", apps, dailyLimitSeconds, activeDays))
                load()
            } catch (_: Exception) {}
        }
    }

    fun deleteLimit(limitId: String) {
        viewModelScope.launch {
            try {
                apiService.deleteLimit(limitId)
                load()
            } catch (_: Exception) {}
        }
    }
}

data class AppInfo(val name: String, val packageName: String)
