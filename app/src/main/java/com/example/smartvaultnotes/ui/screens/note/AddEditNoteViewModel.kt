package com.example.smartvaultnotes.ui.screens.note

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvaultnotes.domain.model.Note
import com.example.smartvaultnotes.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditNoteViewModel @Inject constructor(
    private val repository: NoteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val noteId: Long? = savedStateHandle.get<Long>("noteId")?.takeIf { it != -1L }

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _content = MutableStateFlow("")
    val content = _content.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite = _isFavorite.asStateFlow()

    private var initialNote: Note? = null

    init {
        noteId?.let { id ->
            viewModelScope.launch {
                repository.getNoteById(id)?.let { note ->
                    initialNote = note
                    _title.value = note.title
                    _content.value = note.content
                    _isFavorite.value = note.isFavorite
                }
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _title.value = newTitle
    }

    fun onContentChange(newContent: String) {
        _content.value = newContent
    }

    fun toggleFavorite() {
        _isFavorite.value = !_isFavorite.value
    }

    fun saveNote() {
        val currentTitle = _title.value
        val currentContent = _content.value
        
        if (currentTitle.isBlank() && currentContent.isBlank()) return

        viewModelScope.launch {
            val note = Note(
                id = noteId ?: 0,
                title = currentTitle.ifBlank { "Untitled" },
                content = currentContent,
                timestamp = System.currentTimeMillis(),
                isFavorite = _isFavorite.value,
                isArchived = initialNote?.isArchived ?: false,
                color = initialNote?.color,
                folderId = initialNote?.folderId
            )

            if (noteId == null) {
                repository.insertNote(note)
            } else {
                repository.updateNote(note)
            }
        }
    }
}
