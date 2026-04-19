package com.harrowhaus.smartcam.score

import com.harrowhaus.smartcam.camera.FrameFormat
import com.harrowhaus.smartcam.camera.FramePacket
import org.junit.Assert.assertEquals
import org.junit.Test

class FrameScorerTest {

    @Test
    fun testScoreFrame_metadataOverrides() {
        val scorer = FrameScorer()
        val packet = FramePacket(
            sequenceId = 1L,
            frameId = 0L,
            timestampNs = 0L,
            width = 100,
            height = 100,
            format = FrameFormat.YUV_420_888,
            planeData = emptyList(),
            metadata = mapOf(
                "sharpness" to "0.8",
                "motionRisk" to "0.1",
                "clippingRisk" to "0.0",
                "exposureFitness" to "1.0"
            )
        )

        val score = scorer.scoreFrame(packet)
        assertEquals(0.8, score.sharpness, 0.001)
        assertEquals(0.1, score.motionRisk, 0.001)
        
        assertEquals(0.885, score.combinedScore, 0.001)
    }

    @Test
    fun testScoreFrame_fallbackToDeterministicId() {
        val scorer = FrameScorer()
        val packet1 = FramePacket(
            sequenceId = 1L,
            frameId = 5L,
            timestampNs = 0L,
            width = 100,
            height = 100,
            format = FrameFormat.YUV_420_888,
            planeData = emptyList(),
            metadata = emptyMap()
        )

        val score1 = scorer.scoreFrame(packet1)
        assertEquals(0.5, score1.sharpness, 0.001)
        assertEquals(0.8, score1.motionRisk, 0.001)
    }
}
