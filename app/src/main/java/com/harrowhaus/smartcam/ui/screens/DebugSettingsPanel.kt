package com.harrowhaus.smartcam.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.harrowhaus.smartcam.device.DeviceCapabilityReport
import com.harrowhaus.smartcam.nativebridge.NativeBridge
import com.harrowhaus.smartcam.policy.DeviceCapability
import com.harrowhaus.smartcam.policy.PolicyDecision

@Composable
fun DebugSettingsPanel(
    report: DeviceCapabilityReport,
    capability: DeviceCapability,
    decision: PolicyDecision,
    mockScene: String,
    onMockSceneChange: (String) -> Unit,
    lastDebugAlignments: String?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("⚙️ Dev Settings", style = MaterialTheme.typography.titleMedium)
                Text("Close", modifier = Modifier.clickable { onClose() }, color = MaterialTheme.colorScheme.primary)
            }
            
            Text("Native bridge: ${NativeBridge.nativeGetVersion()}", style = MaterialTheme.typography.bodySmall)
            Text("Device: ${report.manufacturer} ${report.model}", style = MaterialTheme.typography.bodySmall)
            Text("Current policy: ${decision.capturePolicy} | ${decision.burstPolicy.mode}", style = MaterialTheme.typography.bodySmall)
            Text("Max Burst: ${capability.maxBurstFrames}", style = MaterialTheme.typography.bodySmall)
            
            Text("Simulate Scene:", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("AUTO", "DARK", "HDR", "SHAKY").forEach { scene ->
                    FilterChip(
                        selected = mockScene == scene,
                        onClick = { onMockSceneChange(scene) },
                        label = { Text(scene) }
                    )
                }
            }
            
            if (lastDebugAlignments != null) {
                Text("Last Alignments:\n$lastDebugAlignments", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
