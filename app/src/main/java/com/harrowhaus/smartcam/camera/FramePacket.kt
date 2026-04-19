package com.harrowhaus.smartcam.camera

data class FramePacket(
    val sequenceId: Long,
    val frameId: Long,
    val timestampNs: Long,
    val width: Int,
    val height: Int,
    val format: FrameFormat,
    val planeData: List<ByteArray>,
    val metadata: Map<String, String> = emptyMap(),
)

enum class FrameFormat {
    YUV_420_888,
    JPEG,
    RAW_SENSOR,
    UNKNOWN,
}
