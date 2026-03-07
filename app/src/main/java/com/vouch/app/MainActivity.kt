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
import com.google.firebase.FirebaseApp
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
        
        // Ensure Firebase is initialized
        FirebaseApp.initializeApp(this)
        
        enableEdgeToEdge()

        // Handle Deep Link if present
        handleIntent(intent)

        setContent {
            VouchTheme {
                val token by sessionManager.tokenFlow.collectAsState(initial = null)
                
                // Start the monitor service once the user is logged in
                LaunchedEffect(token) {
                    if (token != null) {
                        syncFcmToken()
                        // Ensure service is running
                        val serviceIntent = Intent(this@MainActivity, UsageMonitorService::class.java)
                        startForegroundService(serviceIntent)
                    }
                }

                NavGraph(isLoggedIn = token != null)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val appLinkAction = intent?.action
        val appLinkData = intent?.data
        if (Intent.ACTION_VIEW == appLinkAction && appLinkData != null) {
            val inviteToken = appLinkData.lastPathSegment
            if (inviteToken != null) {
                // Here we could trigger a deep link navigation in NavGraph
                // For now, let's just log it or save it to sessionManager
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        apiService.redeemInviteLink(inviteToken)
                    } catch (_: Exception) { }
                }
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
