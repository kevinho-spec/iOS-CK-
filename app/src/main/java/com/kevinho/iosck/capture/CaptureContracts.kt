package com.kevinho.iosck.capture

/** Deliberately a contract only until capture requests and MediaStore persistence are implemented. */
sealed interface CaptureResult {
    data object NotImplemented : CaptureResult
}
