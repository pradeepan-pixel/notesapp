package com.example.notetify

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.example.notetify.data.repository.NoteRepository
import com.example.notetify.data.model.Note
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProcessTextActivity : ComponentActivity() {

    @Inject lateinit var noteRepository: NoteRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val selected = intent?.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()?.trim().orEmpty()
        if (selected.isBlank()) {
            finishWithOk()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val now = System.currentTimeMillis()
            val note = Note(
                title = selected.take(80),
                content = selected,
                createdAt = now,
                updatedAt = now
            )
            val id = noteRepository.insertNote(note)
            // Optionally navigate to edit
            val edit = Intent(this@ProcessTextActivity, NoteActivity::class.java).apply {
                putExtra("note_id", id)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(edit)
            finishWithOk()
        }
    }

    private fun finishWithOk() {
        setResult(Activity.RESULT_OK)
        finish()
    }
}
