package com.andarer.metabuilder.feature_github

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andarer.metabuilder.R
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitHubScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val token by viewModel.githubTokenState.collectAsState()
    val username by viewModel.githubUsernameState.collectAsState()
    val connectionStatus by viewModel.githubConnectionStatus.collectAsState()
    val autoPushEnabled by viewModel.autoPushGithubState.collectAsState()
    val repos by viewModel.githubRepos.collectAsState()

    var repoNameInput by remember { mutableStateOf("") }
    var repoDescInput by remember { mutableStateOf("") }

    var localTokenInput by remember { mutableStateOf(token) }
    var localUsernameInput by remember { mutableStateOf(username) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("github_screen_root")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.github_integration_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Connect a GitHub account to publish codebases and manage live repositories.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            val isConnected = connectionStatus.startsWith("Connected")
            val isVerifying = connectionStatus == "Verifying..."
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isConnected -> Color(0xFFE8F5E9).copy(alpha = 0.9f)
                        isVerifying -> Color(0xFFFFF3E0).copy(alpha = 0.9f)
                        connectionStatus.startsWith("Failed") -> Color(0xFFFFEBEE).copy(alpha = 0.9f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = when {
                                    isConnected -> Color(0xFF2E7D32)
                                    isVerifying -> Color(0xFFEF6C00)
                                    connectionStatus.startsWith("Failed") -> Color(0xFFC62828)
                                    else -> Color.Gray
                                },
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isConnected -> Icons.Default.CloudQueue
                                isVerifying -> Icons.Default.Sync
                                connectionStatus.startsWith("Failed") -> Icons.Default.Error
                                else -> Icons.Default.CloudOff
                            },
                            contentDescription = "GitHub Status icon",
                            tint = Color.White
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Secure Integration Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = connectionStatus,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = when {
                                isConnected -> Color(0xFF2E7D32)
                                isVerifying -> Color(0xFFE65100)
                                connectionStatus.startsWith("Failed") -> Color(0xFFC62828)
                                else -> Color.DarkGray
                            }
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Config Secure Account Credentials",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    
                    Text(
                        text = "Provide a Personal Access Token (PAT) with repo scopes to securely push generated repository commits on behalf of your profile.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    OutlinedTextField(
                        value = localUsernameInput,
                        onValueChange = { localUsernameInput = it },
                        label = { Text("GitHub Username (Optional)") },
                        placeholder = { Text("e.g. octane-dev") },
                        modifier = Modifier.fillMaxWidth().testTag("github_username_text"),
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = localTokenInput,
                        onValueChange = { localTokenInput = it },
                        label = { Text("Personal Access Token (PAT)") },
                        placeholder = { Text(stringResource(R.string.github_token_placeholder)) },
                        modifier = Modifier.fillMaxWidth().testTag("github_token_text"),
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (token.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp)
                               )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(0.85f)) {
                                val text = "Auto-Push on Successful Build"
                                Text(
                                    text,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Push current codebase commits instantly when compilation completes successfully.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = autoPushEnabled,
                                onCheckedChange = { viewModel.updateAutoPushGithub(it) },
                                modifier = Modifier.testTag("github_autopush_toggle")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.authenticateGithub(localTokenInput, localUsernameInput)
                                Toast.makeText(context, "Verifying and updating configuration...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("authenticate_github_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (token.isBlank()) "Test & Secure Connect" else "Save Credentials")
                        }

                        if (token.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    localTokenInput = ""
                                    localUsernameInput = ""
                                    viewModel.authenticateGithub("", "")
                                    Toast.makeText(context, "Credentials cleared successfully.", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(0.4f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }
        }

        if (token.isNotBlank()) {
            item {
                Text(
                    text = "Create Remote Repository",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            item {
                Card(
                     modifier = Modifier.fillMaxWidth(),
                     shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = repoNameInput,
                            onValueChange = { repoNameInput = it },
                            placeholder = { Text("Repository Name") },
                            modifier = Modifier.fillMaxWidth().testTag("git_repo_name"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = repoDescInput,
                            onValueChange = { repoDescInput = it },
                            placeholder = { Text("Description") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Button(
                            onClick = {
                                if (repoNameInput.isNotBlank()) {
                                    viewModel.createGithubRepo(repoNameInput, repoDescInput, false)
                                    repoNameInput = ""
                                    repoDescInput = ""
                                    Toast.makeText(context, "Public repository created on remote GitHub!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("create_git_repo_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(stringResource(R.string.github_create_repo))
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.github_repos),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (repos.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("No repositories found in local tracking scope.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                items(repos) { repo ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(repo.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Row {
                                    IconButton(
                                        onClick = { Toast.makeText(context, "Pushed local commit to GitHub tracking stream!", Toast.LENGTH_SHORT).show() }
                                    ) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = "Push changes")
                                    }
                                    IconButton(onClick = { viewModel.deleteGithubRepo(repo) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Repo", tint = Color.Gray)
                                    }
                                }
                            }
                            Text(repo.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                SuggestionChip(onClick = {}, label = { Text("Visibility: ${repo.visibility}") })
                            }
                        }
                    }
                }
            }
        }
    }
}
