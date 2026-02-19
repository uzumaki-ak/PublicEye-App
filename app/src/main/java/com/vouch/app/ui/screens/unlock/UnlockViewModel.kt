// ui/screens/unlock/UnlockViewModel.kt
// Manages the unlock request creation flow: photo capture + message submission.

package com.vouch.app.ui.screens.unlock

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vouch.app.core.network.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

sealed class UnlockState {
    object Idle : UnlockState()
    object Loading : UnlockState()
    object Success : UnlockState()
    data class Error(val message: String) : UnlockState()
}

@HiltViewModel
class UnlockViewModel @Inject constructor(
    private val apiService: ApiService
) : ViewModel() {

    private val _state = MutableStateFlow<UnlockState>(UnlockState.Idle)
    val state: StateFlow<UnlockState> = _state

    // Submit an unlock request with a photo file and message
    fun submitRequest(
        context: Context,
        photoUri: Uri,
        message: String,
        tags: List<String> = emptyList(),
        isEmergency: Boolean = false
    ) {
        viewModelScope.launch {
            _state.value = UnlockState.Loading
            try {
                // Convert URI to a temp file for upload
                val inputStream = context.contentResolver.openInputStream(photoUri)
                    ?: throw Exception("Could not open photo")
                val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
                tempFile.outputStream().use { inputStream.copyTo(it) }

                val photoPart = MultipartBody.Part.createFormData(
                    "photo",
                    tempFile.name,
                    tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                )
                val messagePart = message.toRequestBody("text/plain".toMediaTypeOrNull())
                val tagsPart = "[${tags.joinToString(",") { "\"$it\"" }}]"
                    .toRequestBody("text/plain".toMediaTypeOrNull())
                val emergencyPart = isEmergency.toString()
                    .toRequestBody("text/plain".toMediaTypeOrNull())

                val response = apiService.createUnlockRequest(photoPart, messagePart, tagsPart, emergencyPart)
                tempFile.delete()

                if (response.isSuccessful && response.body()?.success == true) {
                    _state.value = UnlockState.Success
                } else {
                    _state.value = UnlockState.Error(response.body()?.error ?: "Request failed")
                }
            } catch (e: Exception) {
                _state.value = UnlockState.Error(e.message ?: "Upload failed")
            }
        }
    }

    fun resetState() { _state.value = UnlockState.Idle }
}
