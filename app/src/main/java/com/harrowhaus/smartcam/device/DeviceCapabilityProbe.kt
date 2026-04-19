package com.harrowhaus.smartcam.device

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build

class DeviceCapabilityProbe(
    private val context: Context,
) {
    fun probe(): DeviceCapabilityReport {
        val cameraManager = context.getSystemService(CameraManager::class.java)
        val cameraIds = cameraManager.cameraIdList.toList()

        val cameras = cameraIds.map { id ->
            val c = cameraManager.getCameraCharacteristics(id)
            val capabilities = c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)?.toList().orEmpty()

            CameraCapabilitySummary(
                cameraId = id,
                lensFacing = when (c.get(CameraCharacteristics.LENS_FACING)) {
                    CameraCharacteristics.LENS_FACING_FRONT -> "front"
                    CameraCharacteristics.LENS_FACING_BACK -> "back"
                    CameraCharacteristics.LENS_FACING_EXTERNAL -> "external"
                    else -> "unknown"
                },
                rawSupported = capabilities.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW),
                burstSupported = capabilities.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_BURST_CAPTURE),
                level = when (c.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)) {
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "legacy"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "limited"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "full"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "level_3"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL -> "external"
                    else -> "unknown"
                },
                cfaPattern = c.get(CameraCharacteristics.SENSOR_INFO_COLOR_FILTER_ARRANGEMENT) ?: 0,
            )
        }

        return DeviceCapabilityReport(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            model = Build.MODEL.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            cameras = cameras,
        )
    }
}

data class DeviceCapabilityReport(
    val manufacturer: String,
    val model: String,
    val sdkInt: Int,
    val cameras: List<CameraCapabilitySummary>,
) {
    fun toDisplayLines(): List<String> {
        val head = listOf(
            "Device: $manufacturer $model",
            "SDK: $sdkInt",
        )

        val body = cameras.flatMap { camera ->
            listOf(
                "Camera ${camera.cameraId}: ${camera.lensFacing}",
                "  RAW supported: ${camera.rawSupported}",
                "  Burst supported: ${camera.burstSupported}",
                "  Hardware level: ${camera.level}",
            )
        }

        return head + body
    }
}

data class CameraCapabilitySummary(
    val cameraId: String,
    val lensFacing: String,
    val rawSupported: Boolean,
    val burstSupported: Boolean,
    val level: String,
    val cfaPattern: Int,
)
