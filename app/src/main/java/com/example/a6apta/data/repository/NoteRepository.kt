package com.example.a6apta.data.repository

import android.util.Log
import com.example.a6apta.data.local.Note
import com.example.a6apta.data.local.NoteDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NoteRepository(private val dao: NoteDao) {

    val allNotes: Flow<List<Note>> = dao.getAllNotes()

    suspend fun insert(note: Note) {
        dao.insert(note)
        Log.d("NoteRepository", "Inserted note: ${note.title}")
    }

    suspend fun update(note: Note) {
        dao.update(note)
        Log.d("NoteRepository", "Updated note: ${note.title}")
    }

    suspend fun delete(note: Note) {
        dao.delete(note)
        Log.d("NoteRepository", "Deleted note: ${note.title}")
    }

    fun searchNotes(query: String): Flow<List<Note>> {
        return allNotes.map { list ->
            if (query.isEmpty()) list
            else list.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.content.contains(query, ignoreCase = true)
            }
        }
    }
}