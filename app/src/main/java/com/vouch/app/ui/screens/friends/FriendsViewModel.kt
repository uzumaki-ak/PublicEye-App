// ui/screens/friends/FriendsViewModel.kt
// Manages friends list, pending requests, and invite link generation.

package com.vouch.app.ui.screens.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.FriendshipDto
import com.vouch.app.core.network.PendingRequestDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FriendsUiState(
    val friends: List<FriendshipDto> = emptyList(),
    val pending: List<PendingRequestDto> = emptyList(),
    val inviteUrl: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class FriendsViewModel @Inject constructor(private val apiService: ApiService) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendsUiState(isLoading = true))
    val uiState: StateFlow<FriendsUiState> = _uiState

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val friends = apiService.getFriends().body()?.data ?: emptyList()
                val pending = apiService.getPendingRequests().body()?.data ?: emptyList()
                _uiState.value = FriendsUiState(friends = friends, pending = pending, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun generateInviteLink() {
        viewModelScope.launch {
            try {
                val resp = apiService.createInviteLink().body()?.data
                _uiState.value = _uiState.value.copy(inviteUrl = resp?.invite_url)
            } catch (e: Exception) { }
        }
    }

    fun respondToRequest(friendshipId: String, accept: Boolean) {
        viewModelScope.launch {
            try {
                apiService.respondToFriendRequest(friendshipId, com.vouch.app.core.network.RespondFriendRequest(if (accept) "accept" else "reject"))
                load()
            } catch (e: Exception) { }
        }
    }
}
