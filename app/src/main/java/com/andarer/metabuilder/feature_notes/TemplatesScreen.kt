package com.andarer.metabuilder.feature_notes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.andarer.metabuilder.R
import com.andarer.metabuilder.core.model.*
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(viewModel: MainViewModel) {
    val templates by viewModel.allTemplates.collectAsState()
    var selectedCategory by remember { mutableStateOf("All") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("templates_screen_root")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.templates_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // Filters categories
        val categories = listOf("All", "Android", "Website", "Telegram Bot")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        val filteredTemplates = if (selectedCategory == "All") {
            templates
        } else {
            templates.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(filteredTemplates) { original ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(original.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            SuggestionChip(onClick = {}, label = { Text(original.category) })
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(original.description, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Button(
                            onClick = {
                                viewModel.createProject(
                                    title = "My " + original.title,
                                    description = original.description,
                                    category = original.category,
                                    tags = original.category + ",Custom"
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Text("Deploy from Template")
                        }
                    }
                }
            }
        }
    }
}
