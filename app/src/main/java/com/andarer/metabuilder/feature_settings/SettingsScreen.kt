package com.andarer.metabuilder.feature_settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andarer.metabuilder.R
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val themeMode by viewModel.themeState.collectAsState()
    val activeLanguage by viewModel.languageState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen_root")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.settings_theme), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { viewModel.updateTheme("SYSTEM") },
                            modifier = Modifier.fillMaxWidth().testTag("theme_btn_system"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (themeMode == "SYSTEM") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (themeMode == "SYSTEM") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(stringResource(R.string.theme_system))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { viewModel.updateTheme("LIGHT") },
                            modifier = Modifier.fillMaxWidth().testTag("theme_btn_light"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (themeMode == "LIGHT") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (themeMode == "LIGHT") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(stringResource(R.string.theme_light))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { viewModel.updateTheme("DARK") },
                            modifier = Modifier.fillMaxWidth().testTag("theme_btn_dark"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (themeMode == "DARK") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (themeMode == "DARK") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(stringResource(R.string.theme_dark))
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.settings_language), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { viewModel.updateLanguage("en") },
                            modifier = Modifier.fillMaxWidth().testTag("lang_btn_en"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeLanguage == "en") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (activeLanguage == "en") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text("English")
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { viewModel.updateLanguage("ru") },
                            modifier = Modifier.fillMaxWidth().testTag("lang_btn_ru"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeLanguage == "ru") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (activeLanguage == "ru") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text("Русский")
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { viewModel.updateLanguage("uk") },
                            modifier = Modifier.fillMaxWidth().testTag("lang_btn_uk"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeLanguage == "uk") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (activeLanguage == "uk") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text("Українська")
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = "Security alert", tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Secure Cryptography", fontWeight = FontWeight.Bold)
                    Text(
                        text = stringResource(R.string.api_key_secure_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(modifier = Modifier.padding(12.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.about_developer), fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}
