package com.kevinho.iosck.data.camera

import android.content.Context
import com.kevinho.iosck.capabilities.Camera2CapabilityReader
import com.kevinho.iosck.domain.camera.CameraCapabilities
import com.kevinho.iosck.domain.camera.CameraRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class Camera2CameraRepository(context: Context) : CameraRepository {
    private val reader = Camera2CapabilityReader(context.applicationContext)

    override suspend fun availableCameras(): Result<List<CameraCapabilities>> = withContext(Dispatchers.IO) {
        runCatching { reader.read() }
    }
}
