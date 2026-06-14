package com.andarer.metabuilder.feature_notes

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteCreateScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Idea") }
    var tags by remember { mutableStateOf("") }

    var expandedCategory by remember { mutableStateOf(false) }
    val categories = listOf("Idea", "Requirements", "Architecture", "General")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("note_create_screen_root")
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Toolbar actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Cancel")
            }
            Text(
                text = "Write Note",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = {
                    if (title.isBlank() || content.isBlank()) {
                        Toast.makeText(context, "Both title and note content are required!", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.createNote(title, content, category, tags)
                        Toast.makeText(context, "Note recorded successfully!", Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                },
                modifier = Modifier.testTag("save_note_btn"),
                enabled = title.isNotBlank() && content.isNotBlank()
            ) {
                Text("Save")
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Title text-field
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Note Title *") },
            placeholder = { Text("e.g. SQLite Schema Draft") },
            modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
            shape = RoundedCornerShape(12.dp)
        )

        // Dropdown platform selector
        Box {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Topic Category") },
                trailingIcon = {
                    IconButton(onClick = { expandedCategory = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Topic dropdown")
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
            label = { Text("Engineering Tags (Comma-separated)") },
            placeholder = { Text("e.g. db, mvvm, secure") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // Content raw markdown editing block
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Content Outline (Markdown Supported) *") },
            placeholder = {
                Text(
                    "You can use standard Markdown:\n" +
                    "# Header 1\n" +
                    "## Header 2\n" +
                    "**bold text**\n" +
                    "- Bullet points"
                )
            },
            modifier = Modifier.fillMaxWidth().height(260.dp),
            shape = RoundedCornerShape(12.dp)
        )
    }
}
