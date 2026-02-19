// ui/screens/feed/FeedViewModel.kt
// Loads the user's own unlock request history for the Walk of Shame feed.

package com.vouch.app.ui.screens.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.UnlockRequestDto
import com.vouch.app.core.network.UsageEventDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(private val apiService: ApiService) : ViewModel() {
    private val _requests = MutableStateFlow<List<UnlockRequestDto>>(emptyList())
    val requests: StateFlow<List<UnlockRequestDto>> = _requests
    private val _usageEvents = MutableStateFlow<List<UsageEventDto>>(emptyList())
    val usageEvents: StateFlow<List<UsageEventDto>> = _usageEvents
    private val _period = MutableStateFlow("month")
    val period: StateFlow<String> = _period
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { load(_period.value) }

    fun load(period: String = "month") {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _requests.value = apiService.getMyRequests(period).body()?.data ?: emptyList()
                _usageEvents.value = apiService.getMyUsageEvents(period).body()?.data ?: emptyList()
            }
            catch (_: Exception) { }
            _isLoading.value = false
        }
    }

    fun setPeriod(newPeriod: String) {
        if (_period.value == newPeriod) return
        _period.value = newPeriod
        load(newPeriod)
    }
}
