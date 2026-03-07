// ui/screens/auth/AuthViewModel.kt
// Handles authentication with Supabase and exchanges the token for our app JWT.

package com.vouch.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vouch.app.core.data.prefs.SessionManager
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.LoginRequest
import com.vouch.app.core.network.UpdateProfileRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class EmailConfirmationRequired(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
    private val supabaseAuth: Auth
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    // Sign up with email and password using Supabase, then get our app JWT
    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                supabaseAuth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }

                val supabaseToken = supabaseAuth.currentSessionOrNull()?.accessToken
                if (supabaseToken == null) {
                    if (displayName.isNotBlank()) {
                        sessionManager.savePendingDisplayName(displayName)
                    }
                    _state.value = AuthState.EmailConfirmationRequired(
                        "Account created. Check your email, confirm the signup, then come back and sign in."
                    )
                    return@launch
                }

                val response = apiService.login(LoginRequest(supabaseToken))
                val body = response.body()

                if (response.isSuccessful && body?.success == true && body.data != null) {
                    val loginData = body.data
                    val resolvedDisplayName = displayName.ifBlank { loginData.user.display_name }
                    sessionManager.saveSession(
                        token = loginData.token,
                        userId = loginData.user.id,
                        displayName = resolvedDisplayName,
                        email = loginData.user.email,
                        avatarUrl = loginData.user.avatar_url
                    )
                    if (displayName.isNotBlank() && displayName != loginData.user.display_name) {
                        try {
                            apiService.updateMe(UpdateProfileRequest(display_name = displayName))
                        } catch (_: Exception) { }
                    }
                    sessionManager.clearPendingDisplayName()
                    _state.value = AuthState.Success
                } else {
                    _state.value = AuthState.Error(body?.error ?: "Signup failed")
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    // Sign in with email and password
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                supabaseAuth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }

                val supabaseToken = supabaseAuth.currentSessionOrNull()?.accessToken
                    ?: throw Exception("No session after login")

                val response = apiService.login(LoginRequest(supabaseToken))
                val body = response.body()

                if (response.isSuccessful && body?.success == true && body.data != null) {
                    val loginData = body.data
                    val pendingDisplayName = sessionManager.getPendingDisplayName()?.trim().orEmpty()
                    val resolvedDisplayName = pendingDisplayName.ifBlank { loginData.user.display_name }
                    sessionManager.saveSession(
                        token = loginData.token,
                        userId = loginData.user.id,
                        displayName = resolvedDisplayName,
                        email = loginData.user.email,
                        avatarUrl = loginData.user.avatar_url
                    )
                    if (pendingDisplayName.isNotBlank() && pendingDisplayName != loginData.user.display_name) {
                        try {
                            apiService.updateMe(UpdateProfileRequest(display_name = pendingDisplayName))
                        } catch (_: Exception) { }
                    }
                    sessionManager.clearPendingDisplayName()
                    _state.value = AuthState.Success
                } else {
                    _state.value = AuthState.Error(body?.error ?: "Login failed")
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun resetState() { _state.value = AuthState.Idle }
}
