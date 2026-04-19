package com.harrowhaus.smartcam.policy
 
import com.harrowhaus.smartcam.burst.BurstPolicy

data class DeviceCapability(
    val rawSupported: Boolean,
    val gyroSupported: Boolean,
    val hardwareLevel: String,
    val maxBurstFrames: Int,
    val cfaPattern: Int,
)

enum class CapturePolicy {
    RAW_BURST,
    YUV_BURST,
    SINGLE_FRAME_FALLBACK,
}

data class SceneMetadata(
    val iso: Int,
    val exposureTimeNs: Long,
    val clippingRatio: Float, // 0.0 to 1.0 (clipping pixels / total)
    val motionJitter: Float, // from Gyro (rad/s)
)

data class PolicyDecision(
    val capturePolicy: CapturePolicy,
    val burstPolicy: BurstPolicy,
    val rationale: String,
)

object DevicePolicyDecider {
    fun decide(capability: DeviceCapability, scene: SceneMetadata? = null): PolicyDecision {
        // Default to Auto if no scene data
        val baseBurstPolicy = com.harrowhaus.smartcam.burst.BurstPolicies.Auto
        
        return when {
            // High dynamic range detected -> HDR Burst
            scene != null && scene.clippingRatio > 0.05f -> {
                PolicyDecision(
                    capturePolicy = if (capability.rawSupported) CapturePolicy.RAW_BURST else CapturePolicy.YUV_BURST,
                    burstPolicy = com.harrowhaus.smartcam.burst.BurstPolicies.Hdr,
                    rationale = "High highlight clipping detected (${(scene.clippingRatio * 100).toInt()}%); triggering HDR bracketed burst."
                )
            }
            // Low light detected (High ISO or long exposure) -> Low Light Burst
            scene != null && (scene.iso > 800 || scene.exposureTimeNs > 33_333_333L) -> {
                PolicyDecision(
                    capturePolicy = if (capability.rawSupported) CapturePolicy.RAW_BURST else CapturePolicy.YUV_BURST,
                    burstPolicy = com.harrowhaus.smartcam.burst.BurstPolicies.LowLight,
                    rationale = "Low light conditions detected (ISO ${scene.iso}); triggering deep denoise burst."
                )
            }
            // Steady device + capable hardware -> RAW Quality
            capability.rawSupported && (scene == null || scene.motionJitter < 0.1f) -> {
                PolicyDecision(
                    capturePolicy = CapturePolicy.RAW_BURST,
                    burstPolicy = baseBurstPolicy,
                    rationale = "Hardware supports RAW and device is steady; using premium quality path."
                )
            }
            capability.maxBurstFrames >= 4 -> {
                PolicyDecision(
                    capturePolicy = CapturePolicy.YUV_BURST,
                    burstPolicy = baseBurstPolicy,
                    rationale = "Standard YUV burst path."
                )
            }
            else -> {
                PolicyDecision(
                    capturePolicy = CapturePolicy.SINGLE_FRAME_FALLBACK,
                    burstPolicy = baseBurstPolicy,
                    rationale = "Limited hardware capabilities; falling back to single frame."
                )
            }
        }
    }
}
