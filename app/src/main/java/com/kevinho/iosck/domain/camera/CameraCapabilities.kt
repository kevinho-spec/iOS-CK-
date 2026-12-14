package com.kevinho.iosck.domain.camera

/** Device-independent description of capabilities discovered from Camera2 metadata. */
data class CameraCapabilities(
    val cameraId: String,
    val hardwareLevel: Int,
    val supportsRaw: Boolean,
    val supportsFlash: Boolean,
    val zoomRatioRange: ClosedFloatingPointRange<Float>?,
)
