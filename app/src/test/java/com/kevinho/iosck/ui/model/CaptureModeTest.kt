package com.kevinho.iosck.ui.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CaptureModeTest {
    @Test
    fun initialModeIsPhoto() {
        assertEquals(CaptureMode.PHOTO, CameraUiState().mode)
    }

    @Test
    fun modesExposeStableLabels() {
        assertEquals(listOf("VIDEO", "PHOTO", "PORTRAIT"), CaptureMode.entries.map { it.label })
    }
}
