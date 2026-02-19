// ui/screens/requests/RequestsViewModel.kt
// Loads incoming unlock requests for the current user to vote on.

package com.vouch.app.ui.screens.requests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.UnlockRequestDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RequestsUiState(
    val requests: List<UnlockRequestDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val votingRequestId: String? = null // which request is currently being voted on
)

@HiltViewModel
class RequestsViewModel @Inject constructor(
    private val apiService: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(RequestsUiState(isLoading = true))
    val uiState: StateFlow<RequestsUiState> = _uiState

    init { loadRequests() }

    // Load all incoming requests that need a vote
    fun loadRequests() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val response = apiService.getIncomingRequests()
                _uiState.value = RequestsUiState(
                    requests = response.body()?.data ?: emptyList(),
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    // Cast a vote on a request (approve or deny)
    fun vote(requestId: String, approve: Boolean, grantedSeconds: Int = 1800, comment: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(votingRequestId = requestId)
            try {
                apiService.castVote(
                    requestId,
                    com.vouch.app.core.network.CastVoteRequest(
                        vote = if (approve) "approve" else "deny",
                        time_granted_seconds = grantedSeconds,
                        comment = comment
                    )
                )
                // Remove the voted request from the list
                _uiState.value = _uiState.value.copy(
                    requests = _uiState.value.requests.filter { it.id != requestId },
                    votingRequestId = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    votingRequestId = null,
                    error = e.message
                )
            }
        }
    }
}
