package com.harrowhaus.smartcam.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.harrowhaus.smartcam.ui.screens.PreviewScreen

@Composable
fun SmartCamApp() {
    MaterialTheme {
        Surface {
            PreviewScreen()
        }
    }
}
