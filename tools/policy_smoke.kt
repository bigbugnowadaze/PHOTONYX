import com.harrowhaus.smartcam.policy.CapturePolicy
import com.harrowhaus.smartcam.policy.DeviceCapability
import com.harrowhaus.smartcam.policy.DevicePolicyDecider

fun main() {
    val result = DevicePolicyDecider.decide(
        DeviceCapability(
            rawSupported = true,
            gyroSupported = true,
            hardwareLevel = "FULL",
            maxBurstFrames = 6,
        )
    )

    check(result.capturePolicy == CapturePolicy.RAW_BURST) { "Expected RAW_BURST but got ${result.capturePolicy}" }
    println("Policy smoke PASS: ${result.capturePolicy}")
}
