package com.kevinho.iosck

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun applicationIdIsConfigured() {
        assertEquals("com.kevinho.iosck.debug", BuildConfig.APPLICATION_ID)
    }
}
