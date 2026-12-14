package com.kevinho.iosck.settings

/** User-facing options will move here when each setting is backed by a Camera2 request. */
data class CameraPreferences(
    val compositionGrid: Boolean = true,
    val preferredFormat: String = "JPEG",
)
