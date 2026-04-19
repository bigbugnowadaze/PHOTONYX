package com.harrowhaus.smartcam.score

data class FrameScore(
    val frameId: Long,
    val sharpness: Double,
    val motionRisk: Double,
    val clippingRisk: Double,
    val exposureFitness: Double,
) {
    val combinedScore: Double
        get() = sharpness * 0.45 +
            (1.0 - motionRisk) * 0.25 +
            (1.0 - clippingRisk) * 0.15 +
            exposureFitness * 0.15
}
