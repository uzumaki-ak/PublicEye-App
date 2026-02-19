// ui/screens/auth/AuthViewModel.kt
// Handles authentication with Supabase and exchanges the token for our app JWT.

package com.vouch.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vouch.app.core.data.prefs.SessionManager
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.LoginRequest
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
                    ?: throw Exception("No Supabase session after signup")

                val response = apiService.login(LoginRequest(supabaseToken))
                val body = response.body()

                if (response.isSuccessful && body?.success == true && body.data != null) {
                    val loginData = body.data
                    sessionManager.saveSession(
                        token = loginData.token,
                        userId = loginData.user.id,
                        displayName = displayName.ifBlank { loginData.user.display_name },
                        email = loginData.user.email,
                        avatarUrl = loginData.user.avatar_url
                    )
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
                    sessionManager.saveSession(
                        token = loginData.token,
                        userId = loginData.user.id,
                        displayName = loginData.user.display_name,
                        email = loginData.user.email,
                        avatarUrl = loginData.user.avatar_url
                    )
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
