package com.example.notetify

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.*
import com.example.notetify.data.Note
import com.example.notetify.data.NoteDatabase
import com.example.notetify.repository.NoteRepository
import com.example.notetify.ui.theme.NotetifyTheme
import com.example.notetify.viewmodel.NoteViewModel
import kotlinx.coroutines.delay

class NoteActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedText = intent.getStringExtra("shared_text") 
            ?: intent.getStringExtra(Intent.EXTRA_TEXT) 
            ?: ""
        val noteId = intent.getLongExtra("note_id", -1L)

        setContent {
            NotetifyTheme {
                val database = NoteDatabase.getDatabase(this)
                val repository = NoteRepository(database.noteDao())
                val viewModel: NoteViewModel = viewModel { NoteViewModel(repository) }
                
                NoteEditScreen(
                    initialText = sharedText,
                    noteId = if (noteId != -1L) noteId else null,
                    viewModel = viewModel,
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditScreen(
    initialText: String,
    noteId: Long? = null,
    viewModel: NoteViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf(initialText) }
    var tags by remember { mutableStateOf(listOf<String>()) }
    var newTag by remember { mutableStateOf("") }
    // overlay-triggered launches auto-save (handled elsewhere)
    var showAISuggestions by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var showSaveAnimation by remember { mutableStateOf(false) }
    
    // Load existing note if editing
    LaunchedEffect(noteId) {
        noteId?.let { id ->
            viewModel.getNoteById(id)
        }
    }
    
    // Update fields when note is loaded
    LaunchedEffect(uiState.selectedNote) {
        uiState.selectedNote?.let { note ->
            title = note.title
            content = note.content
            tags = note.tags.split(',').map { it.trim() }.filter { it.isNotBlank() }
        }
    }
    
    // Show save animation
    LaunchedEffect(uiState.showSaveAnimation) {
        if (uiState.showSaveAnimation) {
            showSaveAnimation = true
            delay(2000)
            showSaveAnimation = false
            viewModel.clearSaveAnimation()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (noteId != null) "Edit Note" else "New Note") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAISuggestions = !showAISuggestions }
                    ) {
                        Icon(
                            Icons.Default.Psychology,
                            contentDescription = "AI Suggestions",
                            tint = if (showAISuggestions) MaterialTheme.colorScheme.primary 
                                  else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    IconButton(
                        onClick = { isRecording = !isRecording }
                    ) {
                        Icon(
                            if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isRecording) "Stop Recording" else "Record Audio",
                            tint = if (isRecording) MaterialTheme.colorScheme.error 
                                  else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val note = if (noteId != null) {
                        uiState.selectedNote?.copy(
                            title = title,
                            content = content,
                            tags = tags.joinToString(",")
                        ) ?: Note(
                            title = title,
                            content = content,
                            tags = tags.joinToString(",")
                        )
                    } else {
                        Note(
                            title = title,
                            content = content,
                            tags = tags.joinToString(",")
                        )
                    }
                    
                    if (noteId != null) {
                        viewModel.updateNote(note)
                    } else {
                        viewModel.saveNote(note, analyzeWithAI = true)
                    }
                    
                    Toast.makeText(context, "Note saved!", Toast.LENGTH_SHORT).show()
                }
            ) {
                Icon(Icons.Default.Save, contentDescription = "Save Note")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Title field
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Content field
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Write your note...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    maxLines = Int.MAX_VALUE
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Tags section
                Text(
                    text = "Tags",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTag,
                        onValueChange = { newTag = it },
                        label = { Text("Add tag") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    IconButton(
                        onClick = {
                            if (newTag.isNotBlank() && newTag !in tags) {
                                tags = tags + newTag.trim()
                                newTag = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Tag")
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Display tags
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tags) { tag ->
                        InputChip(
                            selected = false,
                            onClick = { },
                            label = { Text(tag) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { tags = tags - tag },
                                    modifier = Modifier.size(16.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove tag",
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        )
                    }
                }
                
                // AI Suggestions section
                AnimatedVisibility(
                    visible = showAISuggestions && content.isNotBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "AI Suggestions",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                uiState.selectedNote?.aiSuggestions?.let { suggestions ->
                                    suggestions.suggestedTitle?.let { suggestedTitle ->
                                        SuggestionItem(
                                            label = "Suggested Title:",
                                            suggestion = suggestedTitle,
                                            onApply = { title = suggestedTitle }
                                        )
                                    }
                                    
                                    suggestions.summary?.let { summary ->
                                        SuggestionItem(
                                            label = "Summary:",
                                            suggestion = summary,
                                            onApply = { }
                                        )
                                    }
                                    
                                    if (suggestions.todoItems.isNotEmpty()) {
                                        Text(
                                            text = "Detected Tasks:",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        suggestions.todoItems.forEach { todo ->
                                            Text(
                                                text = "• $todo",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(start = 8.dp)
                                            )
                                        }
                                    }
                                    
                                    if (suggestions.keywords.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Suggested Tags:",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            items(suggestions.keywords.take(5)) { keyword ->
                                                AssistChip(
                                                    onClick = {
                                                        if (keyword !in tags) {
                                                            tags = tags + keyword
                                                        }
                                                    },
                                                    label = { Text(keyword) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Recording indicator
                if (isRecording) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.FiberManualRecord,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Recording audio...",
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
            
            // Save animation overlay with Lottie
            AnimatedVisibility(
                visible = showSaveAnimation,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Note Saved!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestionItem(
    label: String,
    suggestion: String,
    onApply: () -> Unit
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = suggestion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onApply) {
                Text("Apply")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}