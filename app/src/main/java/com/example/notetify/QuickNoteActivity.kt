package com.example.notetify

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class QuickNoteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quick_note)

        val editText = findViewById<EditText>(R.id.quick_note_edit_text)
        val saveButton = findViewById<Button>(R.id.quick_note_save_button)

        saveButton.setOnClickListener {
            val noteText = editText.text.toString().trim()
            if (noteText.isNotEmpty()) {
                // TODO: Save the note to your database or pass it to your ViewModel
                Toast.makeText(this@QuickNoteActivity, "Note saved!", Toast.LENGTH_SHORT).show()
                setResult(Activity.RESULT_OK)
                finish()
            } else {
                Toast.makeText(this@QuickNoteActivity, "Please enter some text", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
