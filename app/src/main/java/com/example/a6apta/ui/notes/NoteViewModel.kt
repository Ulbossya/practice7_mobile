package com.example.a6apta.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a6apta.data.local.Note
import com.example.a6apta.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    init {
        viewModelScope.launch {
            repository.allNotes.collect { _notes.value = it }
        }
    }

    fun addNote(note: Note) = viewModelScope.launch {
        repository.insert(note)
    }

    fun updateNote(note: Note) = viewModelScope.launch {
        repository.update(note)
    }

    fun deleteNote(note: Note) = viewModelScope.launch {
        repository.delete(note)
    }

    fun searchNotes(query: String) = viewModelScope.launch {
        repository.allNotes.collect { list ->
            _notes.value = if (query.isEmpty()) {
                list
            } else {
                list.filter { it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true) }
            }
        }
    }
}