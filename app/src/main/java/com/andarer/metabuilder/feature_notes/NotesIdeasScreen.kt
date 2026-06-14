package com.andarer.metabuilder.feature_notes

import androidx.compose.runtime.*
import com.andarer.metabuilder.core.model.NoteEntity
import com.andarer.metabuilder.core.viewmodel.MainViewModel

sealed interface NoteSubRoute {
    object List : NoteSubRoute
    class Details(val note: NoteEntity) : NoteSubRoute
    object Create : NoteSubRoute
    class Edit(val note: NoteEntity) : NoteSubRoute
}

@Composable
fun NotesIdeasScreen(viewModel: MainViewModel) {
    var currentSubRoute by remember { mutableStateOf<NoteSubRoute>(NoteSubRoute.List) }
    
    // Retrieve actual live notes list flow to hot-refresh displays reactive to database operations
    val rawNotes by viewModel.allNotes.collectAsState()

    when (val route = currentSubRoute) {
        is NoteSubRoute.List -> {
            NoteListScreen(
                viewModel = viewModel,
                onNoteClick = { currentSubRoute = NoteSubRoute.Details(it) },
                onCreateClick = { currentSubRoute = NoteSubRoute.Create }
            )
        }
        is NoteSubRoute.Details -> {
            val liveNote = rawNotes.find { it.id == route.note.id } ?: route.note
            NoteDetailsScreen(
                note = liveNote,
                viewModel = viewModel,
                onBack = { currentSubRoute = NoteSubRoute.List },
                onEdit = { currentSubRoute = NoteSubRoute.Edit(liveNote) }
            )
        }
        is NoteSubRoute.Create -> {
            NoteCreateScreen(
                viewModel = viewModel,
                onBack = { currentSubRoute = NoteSubRoute.List }
            )
        }
        is NoteSubRoute.Edit -> {
            val liveNote = rawNotes.find { it.id == route.note.id } ?: route.note
            NoteEditScreen(
                note = liveNote,
                viewModel = viewModel,
                onBack = { currentSubRoute = NoteSubRoute.Details(liveNote) }
            )
        }
    }
}
