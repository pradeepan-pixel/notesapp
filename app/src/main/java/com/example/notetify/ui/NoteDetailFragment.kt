package com.example.notetify.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collect
import com.example.notetify.R
import com.example.notetify.viewmodel.NoteDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect

@AndroidEntryPoint
class NoteDetailFragment : Fragment(R.layout.fragment_note_detail) {

    private val viewModel: NoteDetailViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe note state
        lifecycleScope.launchWhenStarted {
            viewModel.uiState.collect { state ->
                state.selectedNote?.let { note ->
                    // TODO: bind note to views
                }
            }
        }

        // Save button example (placeholder)
        view.findViewById<Button>(R.id.btn_save)?.setOnClickListener {
            val title = "My Note"
            val content = "This is my note content"
            viewModel.saveOrUpdateNote(title, content)
        }
    }
}
