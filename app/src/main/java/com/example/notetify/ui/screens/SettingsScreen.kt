package com.example.notetify.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isDarkMode by remember { mutableStateOf(false) }
    var enableAI by remember { mutableStateOf(true) }
    var enableCloudSync by remember { mutableStateOf(false) }
    var enableNotifications by remember { mutableStateOf(true) }
    
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        
        item {
            SettingsItem(
                title = "Dark Mode",
                subtitle = "Switch between light and dark themes",
                icon = Icons.Default.DarkMode,
                trailing = {
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { isDarkMode = it }
                    )
                }
            )
        }
        
        item {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
        }
        
        item {
            Text(
                text = "Features",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        
        item {
            SettingsItem(
                title = "AI Analysis",
                subtitle = "Enable AI-powered suggestions and analysis",
                icon = Icons.Default.Psychology,
                trailing = {
                    Switch(
                        checked = enableAI,
                        onCheckedChange = { enableAI = it }
                    )
                }
            )
        }
        
        item {
            SettingsItem(
                title = "Cloud Sync",
                subtitle = "Sync notes across devices",
                icon = Icons.Default.Cloud,
                trailing = {
                    Switch(
                        checked = enableCloudSync,
                        onCheckedChange = { enableCloudSync = it }
                    )
                }
            )
        }
        
        item {
            SettingsItem(
                title = "Notifications",
                subtitle = "Enable overlay service notifications",
                icon = Icons.Default.Notifications,
                trailing = {
                    Switch(
                        checked = enableNotifications,
                        onCheckedChange = { enableNotifications = it }
                    )
                }
            )
        }
        
        item {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
        }
        
        item {
            Text(
                text = "Permissions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        
        item {
            SettingsItem(
                title = "Overlay Permission",
                subtitle = "Manage system overlay permission",
                icon = Icons.Default.Layers,
                onClick = {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(intent)
                }
            )
        }
        
        item {
            SettingsItem(
                title = "Notification Permission",
                subtitle = "Manage notification permission",
                icon = Icons.Default.NotificationsActive,
                onClick = {
                    val intent = Intent().apply {
                        action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                    context.startActivity(intent)
                }
            )
        }
        
        item {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
        }
        
        item {
            Text(
                text = "Data",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        
        item {
            SettingsItem(
                title = "Export Notes",
                subtitle = "Export all notes to file",
                icon = Icons.Default.FileDownload,
                onClick = { /* Implement export */ }
            )
        }
        
        item {
            SettingsItem(
                title = "Import Notes",
                subtitle = "Import notes from file",
                icon = Icons.Default.FileUpload,
                onClick = { /* Implement import */ }
            )
        }
        
        item {
            SettingsItem(
                title = "Clear All Data",
                subtitle = "Delete all notes and settings",
                icon = Icons.Default.DeleteForever,
                onClick = { /* Implement clear data */ },
                textColor = MaterialTheme.colorScheme.error
            )
        }
        
        item {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
        }
        
        item {
            Text(
                text = "About",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        
        item {
            SettingsItem(
                title = "Version",
                subtitle = "1.0.0",
                icon = Icons.Default.Info
            )
        }
        
        item {
            SettingsItem(
                title = "Privacy Policy",
                subtitle = "View our privacy policy",
                icon = Icons.Default.PrivacyTip,
                onClick = { /* Open privacy policy */ }
            )
        }
        
        item {
            SettingsItem(
                title = "Rate App",
                subtitle = "Rate Notetify on Play Store",
                icon = Icons.Default.Star,
                onClick = { /* Open Play Store */ }
            )
        }
    }
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    textColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick ?: { }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor
                )
                
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            trailing?.invoke()
        }
    }
}