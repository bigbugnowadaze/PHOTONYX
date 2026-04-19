package com.harrowhaus.smartcam.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.Photo

@Composable
fun CaptureControlsBar(
    uiState: CameraUiState,
    onCaptureClick: () -> Unit,
    lastImageUri: Uri?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Camera Switch
        IconButton(onClick = { /* TODO */ }) {
            Icon(
                imageVector = Icons.Outlined.FlipCameraAndroid,
                contentDescription = "Switch Camera",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        // Shutter Button
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.background)
                .border(4.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f), CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                .clickable(
                    enabled = uiState is CameraUiState.Ready && uiState.canCapture,
                    onClick = onCaptureClick
                ),
            contentAlignment = Alignment.Center
        ) {
            when (uiState) {
                is CameraUiState.Capturing,
                is CameraUiState.Processing -> {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(72.dp),
                        strokeWidth = 3.dp
                    )
                }
                else -> {
                    // Inner ring for the shutter
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                    )
                }
            }
        }

        // Gallery Thumbnail
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { /* TODO: Open gallery */ },
            contentAlignment = Alignment.Center
        ) {
            if (lastImageUri != null) {
                AsyncImage(
                    model = lastImageUri,
                    contentDescription = "Last captured image",
                    modifier = Modifier.size(48.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Photo,
                    contentDescription = "Gallery",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
