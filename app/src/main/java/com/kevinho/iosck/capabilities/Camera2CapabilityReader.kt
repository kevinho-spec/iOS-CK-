package com.kevinho.iosck.capabilities

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.os.Build
import androidx.annotation.RequiresApi
import com.kevinho.iosck.domain.camera.CameraCapabilities

/** Reads declared Camera2 metadata without assuming a specific Xiaomi model or sensor configuration. */
class Camera2CapabilityReader(context: Context) {
    private val manager = context.getSystemService(CameraManager::class.java)

    @RequiresApi(Build.VERSION_CODES.M)
    fun read(): List<CameraCapabilities> = manager.cameraIdList.mapNotNull { id ->
        runCatching {
            val characteristics = manager.getCameraCharacteristics(id)
            val zoom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                characteristics.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE)
            } else {
                null
            }
            CameraCapabilities(
                cameraId = id,
                hardwareLevel = characteristics.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)
                    ?: CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED,
                supportsRaw = characteristics.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
                    ?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW) == true,
                supportsFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true,
                zoomRatioRange = zoom?.let { it.lower..it.upper },
            )
        }.getOrNull()
    }
}
