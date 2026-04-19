package com.harrowhaus.smartcam.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.MoreVert

@Composable
fun TopControlBar(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { /* TODO: Flash */ }) {
            Icon(
                imageVector = Icons.Outlined.FlashOn,
                contentDescription = "Flash",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        
        IconButton(onClick = onSettingsClick) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        
        IconButton(onClick = { /* TODO: Aspect Ratio */ }) {
            Icon(
                imageVector = Icons.Outlined.AspectRatio,
                contentDescription = "Aspect Ratio",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        
        IconButton(onClick = { /* TODO: Grid */ }) {
            Icon(
                imageVector = Icons.Outlined.GridOn,
                contentDescription = "Grid",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        
        IconButton(onClick = { /* TODO: More */ }) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = "More",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
