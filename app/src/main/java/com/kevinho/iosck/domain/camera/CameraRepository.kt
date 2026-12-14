package com.kevinho.iosck.domain.camera

/** Boundary for camera discovery and capture use cases; real capture flows are added in later phases. */
interface CameraRepository {
    suspend fun availableCameras(): Result<List<CameraCapabilities>>
}
