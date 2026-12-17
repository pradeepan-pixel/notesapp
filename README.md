# Notetify - Smart Note-Taking App (early prototype)

> **Early prototype (2025).** This repo is the first version of Notetify. The AI features here are simple rule-based helpers, not machine-learning models. The current version of Notetify is a separate, rewritten app.

Notetify is a comprehensive Android note-taking app that allows users to save copied text from any app using an always-accessible floating overlay button. The prototype adds rule-based text helpers, voice notes and OCR.

## 🚀 Features

### Core Functionality
- **Floating Overlay Button**: Always-accessible draggable button that stays on top of any app
- **Clipboard Integration**: Automatically captures copied text when overlay button is tapped
- **Modern Material 3 UI**: Clean, responsive design with dark/light mode support
- **Smooth Animations**: Lottie animations and smooth transitions throughout the app

### Text Helpers (rule-based)
- **Title Suggestions**: Suggests a title from the first words of the note
- **Content Summarization**: Automatic summary generation for long notes
- **Todo Detection**: Identifies and extracts task items from note content
- **Sentiment (basic)**: Simple keyword-count positive/negative tag
- **Keyword Extraction**: Automatically generates relevant tags from content

### Advanced Features
- **Voice Notes**: Record audio alongside text notes
- **OCR Text Extraction**: Extract text from images and screenshots using ML Kit
- **Storage**: Local-only (an early Firebase sync was removed)
- **Search & Filter**: Powerful search functionality with tag-based filtering
- **Pin & Archive**: Organize notes with pinning and archiving capabilities
- **Export/Import**: Backup notes to files and restore them

### Organization
- **Smart Tagging**: Auto-generated and manual tags for better organization
- **Grid/List Views**: Multiple viewing options for notes
- **Pinned Notes**: Keep important notes at the top
- **Archive System**: Archive old notes without deleting them

## 🏗️ Architecture

The app follows modern Android development best practices:

- **MVVM Architecture**: Clean separation of concerns with ViewModels
- **Jetpack Compose**: Modern declarative UI framework
- **Room Database**: Local data persistence with type-safe queries
- **Coroutines & Flow**: Reactive programming for smooth user experience
- **Material 3 Design**: Latest Material Design guidelines

## 📱 Technical Implementation

### Core Components

#### Data Layer
- `Note.kt`: Main data entity with comprehensive fields
- `NoteDao.kt`: Database access object with all CRUD operations
- `NoteDatabase.kt`: Room database configuration
- `Converters.kt`: Type converters for complex data types

#### Repository Layer
- `NoteRepository.kt`: Centralized data management

#### UI Layer
- `MainActivity.kt`: Main app navigation and overlay activation
- `NoteActivity.kt`: Comprehensive note editing with AI features
- `NotesScreen.kt`: Main notes list with search and filtering
- `ArchivedNotesScreen.kt`: Archived notes management
- `SettingsScreen.kt`: App configuration and preferences

#### Services
- `OverlayService.kt`: Floating overlay button implementation
- `AIAnalysisService.kt`: Text analysis and AI features
- `OCRService.kt`: Image text extraction
- `AudioRecordingService.kt`: Voice note recording
- `CloudSyncService.kt`: Stub left from the removed Firebase sync

### Key Features Implementation

#### Floating Overlay
- Uses `SYSTEM_ALERT_WINDOW` permission
- Draggable Compose-based floating button
- Clipboard monitoring and text extraction
- Automatic note creation from copied text

#### AI Analysis
- Local text processing for privacy
- Keyword extraction using NLP techniques
- Todo item detection with regex patterns
- Basic sentiment tag by keyword count
- Smart title generation from content

#### Voice Notes
- MediaRecorder integration for audio capture
- File management for audio storage
- Playback controls in note interface

#### Storage
- Notes are stored locally on the device
- An early Firebase cloud sync was removed in favour of local-only storage

## 🔧 Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24 (Android 7.0) or higher
- Kotlin 1.8+

### Installation
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Run the app on device or emulator

### Permissions Required
- `SYSTEM_ALERT_WINDOW`: For floating overlay
- `FOREGROUND_SERVICE`: For overlay service
- `POST_NOTIFICATIONS`: For service notifications
- `RECORD_AUDIO`: For voice notes
- `CAMERA`: For OCR from camera
- `INTERNET`: Declared in the manifest (left from the removed cloud sync)
- `READ/WRITE_EXTERNAL_STORAGE`: For file operations

## 📋 Usage

### Basic Usage
1. Open Notetify app
2. Grant overlay permission when prompted
3. Tap "Activate Overlay" to enable floating button
4. Copy text from any app
5. Tap the floating button to save as note

### Advanced Features
- **AI Suggestions**: Enable in note editor to get smart recommendations
- **Voice Notes**: Tap microphone icon while editing notes
- **OCR**: Use camera option to extract text from images
- **Search**: Use search bar to find notes by content or tags

## �� UI/UX Features

- **Material 3 Design**: Modern, accessible interface
- **Dark/Light Mode**: Automatic theme switching
- **Smooth Animations**: Lottie animations for user feedback
- **Responsive Layout**: Adapts to different screen sizes
- **Intuitive Navigation**: Bottom navigation with clear sections

## 🔒 Privacy & Security

- **Local-First**: All data stored locally by default
- **Clipboard Privacy**: Only accesses clipboard when user taps overlay
- **Local Storage**: Room database on the device

## 🚀 Future Enhancements

- **Collaborative Notes**: Share and collaborate on notes
- **Advanced AI**: Integration with GPT or other LLMs
- **Widget Support**: Home screen widgets for quick access
- **Markdown Support**: Rich text formatting
- **Note Templates**: Pre-defined note structures
- **Advanced Search**: Full-text search with filters
- **Backup Encryption**: End-to-end encrypted cloud storage

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📞 Support

For support or questions, please open an issue in the GitHub repository.