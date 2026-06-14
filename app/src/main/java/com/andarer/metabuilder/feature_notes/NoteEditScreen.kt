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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.andarer.metabuilder.core.model.NoteEntity
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditScreen(
    note: NoteEntity,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var title by remember { mutableStateOf(note.title) }
    var content by remember { mutableStateOf(note.content) }
    var category by remember { mutableStateOf(note.category) }
    var tags by remember { mutableStateOf(note.tags) }

    var expandedCategory by remember { mutableStateOf(false) }
    val categories = listOf("Idea", "Requirements", "Architecture", "General")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("note_edit_screen_root")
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
                text = "Edit Note Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Button(
                onClick = {
                    if (title.isBlank() || content.isBlank()) {
                        Toast.makeText(context, "Both title and note content are required!", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.updateNote(note.copy(
                            title = title,
                            content = content,
                            category = category,
                            tags = tags
                        ))
                        Toast.makeText(context, "Note updated successfully!", Toast.LENGTH_SHORT).show()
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
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // Content raw markdown editing block
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Content Outline (Markdown Supported) *") },
            modifier = Modifier.fillMaxWidth().height(260.dp),
            shape = RoundedCornerShape(12.dp)
        )
    }
}
