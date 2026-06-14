package com.andarer.metabuilder.feature_notes

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.andarer.metabuilder.R
import com.andarer.metabuilder.core.model.*
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromptGeneratorScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val prompts by viewModel.filteredPrompts.collectAsState()
    val searchStr by viewModel.promptSearchQuery.collectAsState()

    var showPromptDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("prompt_generator_root")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.prompt_generator_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            FloatingActionButton(
                onClick = { showPromptDialog = true },
                modifier = Modifier.testTag("new_prompt_fab").height(44.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = "Add prompt")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        OutlinedTextField(
            value = searchStr,
            onValueChange = { viewModel.updatePromptSearch(it) },
            modifier = Modifier.fillMaxWidth().testTag("search_prompt_field"),
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") }
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(prompts) { prompt ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(prompt.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Row {
                                val clip = LocalClipboardManager.current
                                IconButton(onClick = {
                                    clip.setText(AnnotatedString(prompt.content))
                                    Toast.makeText(context, "Prompt Copied!", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                                }
                                IconButton(onClick = { viewModel.deletePrompt(prompt) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                                }
                            }
                        }
                        SuggestionChip(onClick = {}, label = { Text(prompt.category) })
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(prompt.content, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                    }
                }
            }
        }
    }

    if (showPromptDialog) {
        var pTitle by remember { mutableStateOf("") }
        var pContent by remember { mutableStateOf("") }
        val pCategory by remember { mutableStateOf("Android") }

        AlertDialog(
            onDismissRequest = { showPromptDialog = false },
            title = { Text("Create AI Prompt Blueprint") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pTitle,
                        onValueChange = { pTitle = it },
                        label = { Text("Prompt Title") },
                        modifier = Modifier.fillMaxWidth().testTag("prompt_title_input")
                    )
                    OutlinedTextField(
                        value = pContent,
                        onValueChange = { pContent = it },
                        label = { Text("Prompt Instruction block") },
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pTitle.isNotBlank() && pContent.isNotBlank()) {
                            viewModel.createPrompt(pTitle, pContent, pCategory)
                            showPromptDialog = false
                            Toast.makeText(context, "Prompt template saved!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("save_prompt_blueprint_btn")
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPromptDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
