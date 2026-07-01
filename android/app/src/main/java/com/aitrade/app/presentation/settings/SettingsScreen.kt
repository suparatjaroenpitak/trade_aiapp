package com.aitrade.app.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aitrade.app.ui.theme.*
import com.aitrade.app.domain.repository.AuthRepository
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showLangDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(20.dp))

        SettingsSection("Appearance") {
            SettingsRow("Dark Mode", Icons.Default.DarkMode) {
                Switch(
                    checked = uiState.isDarkMode,
                    onCheckedChange = { },
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsSection("Preferences") {
            SettingsRow("Currency", Icons.Default.MonetizationOn) {
                Text(uiState.currency, color = TextSecondary)
            }
            SettingsRow("Language", Icons.Default.Language) {
                TextButton(onClick = { showLangDialog = true }) {
                    Text(if (uiState.language == "en") "English" else "ไทย",
                        color = MaterialTheme.colorScheme.primary)
                }
            }
            SettingsRow("AI Provider", Icons.Default.Psychology) {
                Text(uiState.aiProvider, color = TextSecondary)
            }
            SettingsRow("Default Timeframe", Icons.Default.Timeline) {
                Text(uiState.defaultInterval, color = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsSection("Account") {
            SettingsRow("Profile", Icons.Default.Person) {}
            SettingsRow("Security", Icons.Default.Lock) {}
            SettingsRow("Devices", Icons.Default.Devices) {}
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsSection("Subscription") {
            SettingsRow("Premium", Icons.Default.Star) {
                Text("Free", color = AccentYellow)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.logout() },
            colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Icon(Icons.Default.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout")
        }
    }

    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = { showLangDialog = false },
            title = { Text("Language") },
            text = {
                Column {
                    TextButton(onClick = { viewModel.setLanguage("en"); showLangDialog = false }) {
                        Text("English", modifier = Modifier.fillMaxWidth())
                    }
                    TextButton(onClick = { viewModel.setLanguage("th"); showLangDialog = false }) {
                        Text("ไทย", modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {},
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(4.dp))
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
    ) { Column(modifier = Modifier.padding(4.dp), content = content) }
}

@Composable
private fun SettingsRow(
    label: String, icon: ImageVector,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {}
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = TextSecondary,
            modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary, modifier = Modifier.weight(1f))
        trailing()
    }
}
