package com.andarer.metabuilder.feature_projects

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProjectScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Android") }
    var tags by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var repositoryUrl by remember { mutableStateOf("") }

    var expandedCategory by remember { mutableStateOf(false) }
    val categories = listOf("Android", "Website", "Backend", "Telegram Bot", "AI Agent", "SaaS", "Utility")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("create_project_screen_root")
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Cancel")
            }
            Text(
                text = "New Pipeline Project",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = {
                    if (title.isBlank()) {
                        Toast.makeText(context, "Title is mandatory!", Toast.LENGTH_SHORT).show()
                    } else {
                        // Create using viewmodel
                        viewModel.createProject(title, description, category, tags)
                        Toast.makeText(context, "Pipeline project created successfully!", Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                },
                modifier = Modifier.testTag("create_proj_confirm"),
                enabled = title.isNotBlank()
            ) {
                Text("Compile")
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Title Input
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Factory Title *") },
            placeholder = { Text("e.g. My Next SaaS Application") },
            modifier = Modifier.fillMaxWidth().testTag("create_proj_title"),
            shape = RoundedCornerShape(12.dp)
        )

        // Description Input
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Scope Description") },
            placeholder = { Text("What goals does this pipeline service accomplish?") },
            modifier = Modifier.fillMaxWidth().height(110.dp),
            shape = RoundedCornerShape(12.dp)
        )

        // Category dropdown trigger selector
        Box {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Platform Category") },
                trailingIcon = {
                    IconButton(onClick = { expandedCategory = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedCategory = true },
                shape = RoundedCornerShape(12.dp)
            )
            DropdownMenu(
                expanded = expandedCategory,
                onDismissRequest = { expandedCategory = false }
            ) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = {
                            category = cat
                            expandedCategory = false
                        }
                    )
                }
            }
        }

        // Tags separator
        OutlinedTextField(
            value = tags,
            onValueChange = { tags = it },
            label = { Text("Metadata Tags (Comma-separated)") },
            placeholder = { Text("e.g. Compose, Room, Kotlin, MVVM") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // Git repository url link
        OutlinedTextField(
            value = repositoryUrl,
            onValueChange = { repositoryUrl = it },
            label = { Text("Source Control GitHub URL") },
            placeholder = { Text("e.g. https://github.com/my-user/recipe") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // Extra details compiler notes
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Initial Architecture Notes") },
            placeholder = { Text("Markdown details, database specifications or custom outlines.") },
            modifier = Modifier.fillMaxWidth().height(130.dp),
            shape = RoundedCornerShape(12.dp)
        )
    }
}
