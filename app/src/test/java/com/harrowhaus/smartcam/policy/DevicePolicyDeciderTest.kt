package com.harrowhaus.smartcam.policy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DevicePolicyDeciderTest {

    @Test
    fun choosesRawBurstWhenCapabilitiesAreStrong() {
        val result = DevicePolicyDecider.decide(
            DeviceCapability(
                rawSupported = true,
                gyroSupported = true,
                hardwareLevel = "FULL",
                maxBurstFrames = 8,
            )
        )

        assertEquals(CapturePolicy.RAW_BURST, result.capturePolicy)
        assertTrue(result.rationale.contains("RAW"))
    }

    @Test
    fun choosesYuvBurstForMidTierDevices() {
        val result = DevicePolicyDecider.decide(
            DeviceCapability(
                rawSupported = false,
                gyroSupported = false,
                hardwareLevel = "LIMITED",
                maxBurstFrames = 4,
            )
        )

        assertEquals(CapturePolicy.YUV_BURST, result.capturePolicy)
    }

    @Test
    fun fallsBackWhenBurstDepthIsWeak() {
        val result = DevicePolicyDecider.decide(
            DeviceCapability(
                rawSupported = false,
                gyroSupported = false,
                hardwareLevel = "LEGACY",
                maxBurstFrames = 2,
            )
        )

        assertEquals(CapturePolicy.SINGLE_FRAME_FALLBACK, result.capturePolicy)
    }
}
