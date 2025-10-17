package com.example.notetify.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.HorizontalDivider
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.notetify.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val autoSaveEnabled by viewModel.getAutoSaveEnabled().collectAsState(initial = false)
    
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
    var isDarkMode by remember { mutableStateOf(false) }
    var enableAI by remember { mutableStateOf(true) }
    var enableCloudSync by remember { mutableStateOf(false) }
    var enableNotifications by remember { mutableStateOf(true) }

    // SAF export launcher
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val json = viewModel.getAllNotesJson()
            context.contentResolver.openOutputStream(uri)?.use { os ->
                os.write(json.toByteArray())
            }
            snackbarHostState.showSnackbar("Exported notes")
        }
    }

    // SAF import launcher
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val json = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""
            val result = viewModel.importFromJson(json)
            if (result.success) snackbarHostState.showSnackbar("Imported ${result.imported} notes")
            else snackbarHostState.showSnackbar("Import failed: ${result.error}")
        }
    }

    // Notification permission launcher (Android 13+)
    val notificationPermissionLauncher = if (SDK_INT >= VERSION_CODES.TIRAMISU) {
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (granted) "Notifications allowed" else "Notifications denied"
                )
            }
        }
    } else null
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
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
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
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
                title = "Auto Save",
                subtitle = "Automatically save clipboard content",
                icon = Icons.Default.Save,
                trailing = {
                    Switch(
                        checked = autoSaveEnabled,
                        onCheckedChange = { enabled ->
                            scope.launch {
                                viewModel.setAutoSaveEnabled(enabled)
                            }
                        }
                    )
                }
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
                    if (SDK_INT >= VERSION_CODES.O) {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        context.startActivity(intent)
                    } else {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    }
                }
            )
        }
        
        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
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
                onClick = { exportLauncher.launch("notetify_notes_${System.currentTimeMillis()}.json") }
            )
        }
        
        item {
                SettingsItem(
                title = "Import Notes",
                subtitle = "Import notes from file",
                icon = Icons.Default.FileUpload,
                onClick = { importLauncher.launch(arrayOf("application/json")) }
            )
        }
        
        item {
                SettingsItem(
                title = "Clear All Data",
                subtitle = "Delete all notes and settings",
                icon = Icons.Default.DeleteForever,
                onClick = {
                    scope.launch {
                        val backup = viewModel.clearAllWithBackup(context)
                        if (!backup.success) {
                            snackbarHostState.showSnackbar("Clear failed: ${backup.error}")
                            return@launch
                        }

                        // Show snackbar with Undo action
                        val result = snackbarHostState.showSnackbar(
                            message = "All notes cleared",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Long
                        )

                        if (result == SnackbarResult.ActionPerformed) {
                            // User tapped Undo -> restore
                            val restored = viewModel.restoreFromBackupFile(backup.backupPath ?: "")
                            if (restored) snackbarHostState.showSnackbar("Restore complete")
                            else snackbarHostState.showSnackbar("Restore failed")
                        }
                    }
                },
                textColor = MaterialTheme.colorScheme.error
            )
        }

        item {
            // Add spacing at the end of the list
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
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
    } // End of LazyColumn
    Spacer(modifier = Modifier.height(16.dp))
    } // End of Scaffold content
} // End of SettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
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
        onClick = onClick ?: {},
        enabled = onClick != null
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