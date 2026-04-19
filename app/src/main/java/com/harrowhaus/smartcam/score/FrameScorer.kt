package com.harrowhaus.smartcam.score

import com.harrowhaus.smartcam.camera.FramePacket
import kotlin.math.max
import kotlin.math.min

class FrameScorer {
    fun scoreFrame(packet: FramePacket): FrameScore {
        val sharpnessRaw = packet.metadata["sharpness"]?.toDoubleOrNull() ?: (packet.frameId * 0.1).coerceIn(0.0, 1.0)
        val motionRiskRaw = packet.metadata["motionRisk"]?.toDoubleOrNull() ?: if (packet.frameId % 2 == 0L) 0.2 else 0.8
        val clippingRiskRaw = packet.metadata["clippingRisk"]?.toDoubleOrNull() ?: 0.1
        val exposureFitnessRaw = packet.metadata["exposureFitness"]?.toDoubleOrNull() ?: 0.9

        return FrameScore(
            frameId = packet.frameId,
            sharpness = clamp(sharpnessRaw),
            motionRisk = clamp(motionRiskRaw),
            clippingRisk = clamp(clippingRiskRaw),
            exposureFitness = clamp(exposureFitnessRaw)
        )
    }

    private fun clamp(value: Double): Double = max(0.0, min(1.0, value))
}
