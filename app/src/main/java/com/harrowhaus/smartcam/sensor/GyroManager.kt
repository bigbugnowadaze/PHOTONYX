package com.harrowhaus.smartcam.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import java.util.*

data class GyroSample(
    val timestampNs: Long,
    val x: Float, // Pitch velocity (rad/s)
    val y: Float, // Yaw velocity (rad/s)
    val z: Float  // Roll velocity (rad/s)
)

class GyroManager(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    
    private val samples = LinkedList<GyroSample>()
    private val maxBufferSize = 500

    fun start() {
        if (sensorManager == null || gyroSensor == null) {
            android.util.Log.e("SmartCam", "GyroManager: SensorManager or GyroSensor not available")
            return
        }
        try {
            sensorManager.registerListener(this, gyroSensor, SensorManager.SENSOR_DELAY_FASTEST)
            android.util.Log.d("SmartCam", "GyroManager: Started listening")
        } catch (e: Exception) {
            android.util.Log.e("SmartCam", "GyroManager: Failed to register listener", e)
        }
    }

    fun stop() {
        try {
            sensorManager?.unregisterListener(this)
            android.util.Log.d("SmartCam", "GyroManager: Stopped listening")
        } catch (e: Exception) {
            android.util.Log.e("SmartCam", "GyroManager: Failed to unregister listener", e)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
            synchronized(samples) {
                samples.addFirst(GyroSample(event.timestamp, event.values[0], event.values[1], event.values[2]))
                if (samples.size > maxBufferSize) {
                    samples.removeLast()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun getIntegratedRotation(startTimeNs: Long, endTimeNs: Long): Triple<Float, Float, Float> {
        var deltaPitch = 0f
        var deltaYaw = 0f
        var deltaRoll = 0f
        
        synchronized(samples) {
            val relevantSamples = samples.filter { it.timestampNs in startTimeNs..endTimeNs }
            if (relevantSamples.size < 2) return Triple(0f, 0f, 0f)
            
            for (i in 0 until relevantSamples.size - 1) {
                val s1 = relevantSamples[i]
                val s2 = relevantSamples[i+1]
                val dt = (s1.timestampNs - s2.timestampNs) / 1e9f
                deltaPitch += s1.x * dt
                deltaYaw += s1.y * dt
                deltaRoll += s1.z * dt
            }
        }
        return Triple(deltaPitch, deltaYaw, deltaRoll)
    }
}
