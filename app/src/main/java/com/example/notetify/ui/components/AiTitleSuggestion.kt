package com.example.notetify.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.notetify.viewmodel.NoteDetailViewModel
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AiTitleSuggestion(
    suggestedTitle: String?,
    viewModel: NoteDetailViewModel = hiltViewModel()
) {
    if (suggestedTitle.isNullOrBlank()) return

    Row {
        Text(text = suggestedTitle)
        Spacer(modifier = Modifier.width(8.dp))
        Button(onClick = { viewModel.updateNoteTitle(suggestedTitle) }) {
            Text("Apply AI Title")
        }
    }
}
