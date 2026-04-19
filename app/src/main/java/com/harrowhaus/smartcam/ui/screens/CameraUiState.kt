package com.harrowhaus.smartcam.ui.screens

import android.net.Uri

sealed interface CameraUiState {
    data class Ready(
        val capturePolicyName: String,
        val canCapture: Boolean = true
    ) : CameraUiState

    data class Capturing(
        val progress: Float
    ) : CameraUiState

    data class Processing(
        val statusMessage: String
    ) : CameraUiState

    data class Success(
        val message: String,
        val thumbnailUri: Uri? = null
    ) : CameraUiState

    data class RecoverableError(
        val message: String
    ) : CameraUiState
}
