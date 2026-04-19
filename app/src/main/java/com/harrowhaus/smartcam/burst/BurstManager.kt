package com.harrowhaus.smartcam.burst

import com.harrowhaus.smartcam.camera.FrameFormat
import com.harrowhaus.smartcam.camera.FramePacket
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

interface BurstManager {
    suspend fun captureBurst(policy: BurstPolicy, onProgress: (current: Int, total: Int) -> Unit = { _, _ -> }): List<FramePacket>
}

class FakeBurstManager : BurstManager {
    override suspend fun captureBurst(policy: BurstPolicy, onProgress: (Int, Int) -> Unit): List<FramePacket> {
        val frames = mutableListOf<FramePacket>()
        for (i in 0 until policy.targetFrameCount) {
            onProgress(i + 1, policy.targetFrameCount)
            frames.add(
                FramePacket(
                    sequenceId = 1L,
                    frameId = i.toLong(),
                    timestampNs = System.nanoTime(),
                    width = 1920,
                    height = 1080,
                    format = FrameFormat.YUV_420_888,
                    planeData = emptyList(),
                    metadata = mapOf("mock" to "true", "gyroPitch" to "0.0", "gyroYaw" to "0.0")
                )
            )
        }
        return frames
    }
}

class CameraXBurstManager(
    private val imageCapture: ImageCapture,
    private val cameraControl: androidx.camera.core.CameraControl,
    private val gyroManager: com.harrowhaus.smartcam.sensor.GyroManager?,
    private val executor: Executor
) : BurstManager {

    override suspend fun captureBurst(policy: BurstPolicy, onProgress: (Int, Int) -> Unit): List<FramePacket> = withContext(Dispatchers.Default) {
        val frames = mutableListOf<FramePacket>()
        var firstFrameTimestamp = 0L
        try {
            for (i in 0 until policy.targetFrameCount) {
                onProgress(i + 1, policy.targetFrameCount)
                
                if (policy.bracketedExposure) {
                    val evIndex = when(i % 3) {
                        0 -> 0
                        1 -> -4 // Underexposed
                        2 -> 4  // Overexposed
                        else -> 0
                    }
                    withContext(Dispatchers.Main) {
                        cameraControl.setExposureCompensationIndex(evIndex)
                    }
                    kotlinx.coroutines.delay(150)
                }

                val imageProxy = takeSinglePicture()
                val timestamp = imageProxy.imageInfo.timestamp
                if (i == 0) firstFrameTimestamp = timestamp
                
                val rotation = gyroManager?.getIntegratedRotation(firstFrameTimestamp, timestamp) 
                    ?: Triple(0f, 0f, 0f)
                
                frames.add(imageProxyToFramePacket(imageProxy, sequenceId = 1L, frameId = i.toLong(), gyroRotation = rotation))
                imageProxy.close()
            }
        } finally {
            if (policy.bracketedExposure) {
                withContext(Dispatchers.Main) {
                    cameraControl.setExposureCompensationIndex(0)
                }
            }
        }
        frames
    }

    private suspend fun takeSinglePicture(): ImageProxy = suspendCancellableCoroutine { cont ->
        imageCapture.takePicture(
            executor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    cont.resume(image)
                }

                override fun onError(exception: ImageCaptureException) {
                    cont.resumeWithException(exception)
                }
            }
        )
    }

    private fun imageProxyToFramePacket(
        image: ImageProxy, 
        sequenceId: Long, 
        frameId: Long,
        gyroRotation: Triple<Float, Float, Float>
    ): FramePacket {
        val planes = image.planes
        val planeData = mutableListOf<ByteArray>()
        for (plane in planes) {
            val buffer = plane.buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)
            planeData.add(bytes)
        }

        return FramePacket(
            sequenceId = sequenceId,
            frameId = frameId,
            timestampNs = image.imageInfo.timestamp,
            width = image.width,
            height = image.height,
            format = if (image.format == android.graphics.ImageFormat.RAW_SENSOR) FrameFormat.RAW_SENSOR else FrameFormat.YUV_420_888,
            planeData = planeData,
            metadata = mutableMapOf(
                "yRowStride" to planes[0].rowStride.toString(),
                "gyroPitch" to gyroRotation.first.toString(),
                "gyroYaw" to gyroRotation.second.toString(),
                "rotation" to image.imageInfo.rotationDegrees.toString()
            ).apply {
                if (planes.size >= 3) {
                    put("uRowStride", planes[1].rowStride.toString())
                    put("vRowStride", planes[2].rowStride.toString())
                    put("uPixelStride", planes[1].pixelStride.toString())
                    put("vPixelStride", planes[2].pixelStride.toString())
                }
            }
        )
    }
}
