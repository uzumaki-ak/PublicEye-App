package com.vouch.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.LimitDto
import com.vouch.app.core.network.ProfileDto
import com.vouch.app.core.network.TodayStatsDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val profile: ProfileDto? = null,
    val limits: List<LimitDto> = emptyList(),
    val todayStats: TodayStatsDto? = null,
    val incomingRequestCount: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val apiService: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val profileResp = apiService.getMe()
                val limitsResp = apiService.getActiveLimits()
                val requestsResp = apiService.getIncomingRequests()
                val statsResp = apiService.getTodayStats()

                _uiState.value = HomeUiState(
                    profile = profileResp.body()?.data,
                    limits = limitsResp.body()?.data ?: emptyList(),
                    todayStats = statsResp.body()?.data,
                    incomingRequestCount = requestsResp.body()?.data?.size ?: 0,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }
}
