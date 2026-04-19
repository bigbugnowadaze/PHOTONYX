package com.harrowhaus.smartcam.burst

data class BurstPolicy(
    val mode: BurstMode,
    val targetFrameCount: Int,
    val includePreShutterFrames: Int,
    val includePostShutterFrames: Int,
    val preferShortExposure: Boolean,
    val bracketedExposure: Boolean = false
)

enum class BurstMode {
    AUTO,
    HDR,
    LOW_LIGHT,
    QUICK_SHOT,
}

object BurstPolicies {
    val Auto = BurstPolicy(
        mode = BurstMode.AUTO,
        targetFrameCount = 4,
        includePreShutterFrames = 1,
        includePostShutterFrames = 3,
        preferShortExposure = true,
        bracketedExposure = false
    )

    val Hdr = BurstPolicy(
        mode = BurstMode.HDR,
        targetFrameCount = 3,
        includePreShutterFrames = 1,
        includePostShutterFrames = 2,
        preferShortExposure = false,
        bracketedExposure = true
    )

    val LowLight = BurstPolicy(
        mode = BurstMode.LOW_LIGHT,
        targetFrameCount = 6,
        includePreShutterFrames = 2,
        includePostShutterFrames = 4,
        preferShortExposure = true,
        bracketedExposure = false
    )

    val QuickShot = BurstPolicy(
        mode = BurstMode.QUICK_SHOT,
        targetFrameCount = 3,
        includePreShutterFrames = 1,
        includePostShutterFrames = 2,
        preferShortExposure = true,
        bracketedExposure = false
    )
}
