package com.vouch.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.google.firebase.messaging.FirebaseMessaging
import com.vouch.app.core.data.prefs.SessionManager
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.FcmTokenRequest
import com.vouch.app.core.service.UsageMonitorService
import com.vouch.app.ui.navigation.NavGraph
import com.vouch.app.ui.theme.VouchTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var sessionManager: SessionManager
    @Inject lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VouchTheme {
                val token by sessionManager.tokenFlow.collectAsState(initial = null)
                
                // Start the monitor service once the user is logged in
                LaunchedEffect(token) {
                    if (token != null) {
                        syncFcmToken()
                        startForegroundService(Intent(this@MainActivity, UsageMonitorService::class.java))
                    }
                }

                NavGraph(isLoggedIn = token != null)
            }
        }
    }

    private fun syncFcmToken() {
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { fcmToken ->
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        apiService.updateFcmToken(FcmTokenRequest(fcmToken))
                    } catch (_: Exception) { }
                }
            }
    }
}
