package com.harrowhaus.smartcam.nativebridge

import com.harrowhaus.smartcam.score.FrameScore

object NativeBridge {
    init {
        System.loadLibrary("smartcam_native")
    }

    external fun nativeGetVersion(): String
    
    external fun nativeScoreFrame(
        frameId: Long,
        width: Int,
        height: Int,
        stride: Int,
        yPlaneData: ByteArray
    ): FrameScore

    external fun nativeProcessBurst(
        mode: Int,
        format: Int,
        cfaPattern: Int,
        width: Int,
        height: Int,
        yStride: Int,
        uStride: Int,
        vStride: Int,
        uPixelStride: Int,
        vPixelStride: Int,
        targetFramesY: Array<ByteArray>,
        targetFramesU: Array<ByteArray>,
        targetFramesV: Array<ByteArray>,
        targetGyroPitch: FloatArray,
        targetGyroYaw: FloatArray
    ): ByteArray?
    
    external fun nativeGetLastProcessMetadata(): String
}
