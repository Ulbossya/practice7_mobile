package com.example.a6apta

import android.os.Bundle
import android.view.Menu
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Room
import com.example.a6apta.data.local.AppDatabase
import com.example.a6apta.data.local.Note
import com.example.a6apta.data.repository.NoteRepository
import com.example.a6apta.databinding.ActivityMainBinding
import com.example.a6apta.databinding.DialogEditNoteBinding
import com.example.a6apta.ui.notes.NoteAdapter
import com.example.a6apta.ui.notes.NoteViewModel
import com.example.a6apta.ui.notes.NoteViewModelFactory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: NoteAdapter

    private val viewModel: NoteViewModel by viewModels {
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "notes_db"
        ).fallbackToDestructiveMigration().build()
        val repo = NoteRepository(db.noteDao())
        NoteViewModelFactory(repo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = NoteAdapter(
            onDelete = { note -> viewModel.deleteNote(note) },
            onEdit = { note -> showEditDialog(note) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.btnAdd.setOnClickListener {
            val title = binding.etTitle.text?.toString().orEmpty()
            val content = binding.etContent.text?.toString().orEmpty()
            if (title.isNotEmpty() && content.isNotEmpty()) {
                val note = Note(
                    title = title,
                    content = content,
                    timestamp = System.currentTimeMillis()
                )
                viewModel.addNote(note)
                binding.etTitle.text?.clear()
                binding.etContent.text?.clear()
            }
        }

        // Подписка на обновления заметок
        lifecycleScope.launch {
            viewModel.notes.collectLatest { notes ->
                adapter.submitList(notes)
            }
        }
    }

    private fun showEditDialog(note: Note) {
        val dialogBinding = DialogEditNoteBinding.inflate(layoutInflater)
        dialogBinding.etTitle.setText(note.title)
        dialogBinding.etContent.setText(note.content)

        AlertDialog.Builder(this)
            .setTitle("Edit Note")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->
                val newTitle = dialogBinding.etTitle.text?.toString().orEmpty()
                val newContent = dialogBinding.etContent.text?.toString().orEmpty()
                if (newTitle.isNotEmpty() && newContent.isNotEmpty()) {
                    val updatedNote = note.copy(
                        title = newTitle,
                        content = newContent,
                        timestamp = System.currentTimeMillis()
                    )
                    viewModel.updateNote(updatedNote)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as SearchView
        searchView.setOnQueryTextListener(object: SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.searchNotes(newText ?: "")
                return true
            }
        })
        return true
    }
}