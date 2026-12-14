package com.kevinho.iosck.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat

/** Camera2 live preview only. Still capture and all camera controls are intentionally future work. */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    hasPermission: Boolean,
    useFrontCamera: Boolean,
    onCameraError: (String) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val textureView = remember(context) { TextureView(context) }
    val controller = remember(textureView, useFrontCamera) {
        Camera2PreviewController(context, textureView, useFrontCamera, onCameraError)
    }

    AndroidView(
        modifier = modifier,
        factory = { textureView },
        update = { controller.updateTransform() },
    )

    DisposableEffect(controller, hasPermission) {
        if (hasPermission) controller.resume() else controller.pause()
        onDispose { controller.pause() }
    }
}

private class Camera2PreviewController(
    private val context: Context,
    private val view: TextureView,
    private val front: Boolean,
    private val onError: (String) -> Unit,
) : TextureView.SurfaceTextureListener {
    private val cameraManager = context.getSystemService(CameraManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var cameraThread: HandlerThread? = null
    private var cameraHandler: Handler? = null
    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private var previewSurface: Surface? = null
    private var previewSize: android.util.Size? = null
    private var active = false

    init {
        view.surfaceTextureListener = this
    }

    fun resume() {
        active = true
        if (cameraThread == null) {
            cameraThread = HandlerThread("ios-ck-camera").also { it.start() }
            cameraHandler = Handler(cameraThread!!.looper)
        }
        if (view.isAvailable) openCamera()
    }

    fun pause() {
        active = false
        closeCamera()
        cameraThread?.quitSafely()
        cameraThread = null
        cameraHandler = null
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        if (active) openCamera()
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        updateTransform()
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        closeCamera()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

    private fun openCamera() {
        if (!active || cameraDevice != null ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
        ) return

        try {
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                val facing = cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING)
                if (front) facing == CameraCharacteristics.LENS_FACING_FRONT
                else facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cameraManager.cameraIdList.firstOrNull()
                ?: run {
                    reportError("No camera is available on this device.")
                    return
                }

            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            val map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            val sizes = map?.getOutputSizes(SurfaceTexture::class.java).orEmpty()
            if (sizes.isEmpty()) {
                reportError("This camera does not expose a preview size.")
                return
            }
            val viewRatio = if (view.width > 0 && view.height > 0) {
                view.height.toFloat() / view.width.toFloat()
            } else {
                4f / 3f
            }
            previewSize = sizes.minByOrNull { size ->
                kotlin.math.abs(size.width.toFloat() / size.height.toFloat() - viewRatio)
            } ?: sizes.first()
            val size = previewSize!!
            view.surfaceTexture?.setDefaultBufferSize(size.width, size.height)
            updateTransform()

            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) return
            cameraManager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    if (!active) {
                        camera.close()
                        return
                    }
                    cameraDevice = camera
                    createPreviewSession(camera)
                }

                override fun onDisconnected(camera: CameraDevice) {
                    camera.close()
                    if (cameraDevice === camera) cameraDevice = null
                }

                override fun onError(camera: CameraDevice, error: Int) {
                    camera.close()
                    if (cameraDevice === camera) cameraDevice = null
                    reportError("Camera could not start (error $error).")
                }
            }, cameraHandler)
        } catch (security: SecurityException) {
            reportError("Camera permission is required to show the preview.")
        } catch (failure: Exception) {
            reportError(failure.localizedMessage ?: "Unable to open the camera.")
        }
    }

    private fun createPreviewSession(camera: CameraDevice) {
        val texture = view.surfaceTexture ?: return
        val size = previewSize ?: return
        texture.setDefaultBufferSize(size.width, size.height)
        val surface = Surface(texture)
        previewSurface = surface
        try {
            val request = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                addTarget(surface)
                set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO)
                set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
            }
            camera.createCaptureSession(listOf(surface), object : CameraCaptureSession.StateCallback() {
                override fun onConfigured(session: CameraCaptureSession) {
                    if (!active) {
                        session.close()
                        releasePreviewSurface(surface)
                        return
                    }
                    captureSession = session
                    try {
                        session.setRepeatingRequest(request.build(), null, cameraHandler)
                    } catch (failure: Exception) {
                        reportError(failure.localizedMessage ?: "Unable to start camera preview.")
                    }
                }

                override fun onConfigureFailed(session: CameraCaptureSession) {
                    session.close()
                    releasePreviewSurface(surface)
                    reportError("Camera preview configuration failed.")
                }
            }, cameraHandler)
        } catch (failure: Exception) {
            releasePreviewSurface(surface)
            reportError(failure.localizedMessage ?: "Unable to create camera preview.")
        }
    }

    fun updateTransform() {
        val size = previewSize ?: return
        if (view.width == 0 || view.height == 0) return
        val matrix = Matrix()
        val viewRect = RectF(0f, 0f, view.width.toFloat(), view.height.toFloat())
        val bufferRect = RectF(0f, 0f, size.height.toFloat(), size.width.toFloat())
        val centerX = viewRect.centerX()
        val centerY = viewRect.centerY()
        bufferRect.offset(centerX - bufferRect.centerX(), centerY - bufferRect.centerY())
        matrix.setRectToRect(viewRect, bufferRect, Matrix.ScaleToFit.FILL)
        val scale = maxOf(
            view.height.toFloat() / size.height.toFloat(),
            view.width.toFloat() / size.width.toFloat(),
        )
        matrix.postScale(scale, scale, centerX, centerY)
        matrix.postRotate(90f, centerX, centerY)
        view.setTransform(matrix)
    }

    private fun reportError(message: String) {
        mainHandler.post {
            android.util.Log.e("IOSCKCamera", message)
            onError(message)
        }
    }

    private fun releasePreviewSurface(surface: Surface) {
        if (previewSurface === surface) previewSurface = null
        runCatching { surface.release() }
    }

    private fun closeCamera() {
        runCatching { captureSession?.stopRepeating() }
        runCatching { captureSession?.close() }
        captureSession = null
        previewSurface?.let(::releasePreviewSurface)
        runCatching { cameraDevice?.close() }
        cameraDevice = null
    }
}
