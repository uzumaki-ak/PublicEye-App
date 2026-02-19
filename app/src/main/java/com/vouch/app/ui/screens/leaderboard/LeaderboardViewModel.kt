// ui/screens/leaderboard/LeaderboardViewModel.kt
// Fetches the weekly leaderboard for the user's friend group.

package com.vouch.app.ui.screens.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.LeaderboardEntryDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(private val apiService: ApiService) : ViewModel() {

    private val _entries = MutableStateFlow<List<LeaderboardEntryDto>>(emptyList())
    val entries: StateFlow<List<LeaderboardEntryDto>> = _entries
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { load() }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _entries.value = apiService.getLeaderboard().body()?.data ?: emptyList()
            } catch (_: Exception) { }
            _isLoading.value = false
        }
    }
}
