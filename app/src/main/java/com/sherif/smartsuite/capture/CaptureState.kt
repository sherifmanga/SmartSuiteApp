package com.sherif.smartsuite.capture

import kotlinx.coroutines.flow.MutableStateFlow

object CaptureState {
    val isRecording = MutableStateFlow(false)
    val codec = MutableStateFlow<String?>(null)
    val lastSaved = MutableStateFlow<String?>(null)
    val error = MutableStateFlow<String?>(null)

    fun setError(message: String) {
        error.value = message
        isRecording.value = false
    }

    fun clearError() {
        error.value = null
    }
}
