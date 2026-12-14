package com.kevinho.iosck.ui.model

enum class CaptureMode(val label: String) {
    VIDEO("VIDEO"), PHOTO("PHOTO"), SIRI("SIRI"),
}

data class CameraUiState(
    val mode: CaptureMode = CaptureMode.PHOTO,
    val settingsExpanded: Boolean = false,
    val gridEnabled: Boolean = true,
    val zoom: String = "1×",
    val message: String? = null,
)
