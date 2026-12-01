package vn.edu.vlsc.vlsc_ainotes_lab07

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import vn.edu.vlsc.vlsc_ainotes_lab07.data.local.NoteEntity
import vn.edu.vlsc.vlsc_ainotes_lab07.databinding.ActivityMainBinding
import vn.edu.vlsc.vlsc_ainotes_lab07.ui.NoteAdapter
import vn.edu.vlsc.vlsc_ainotes_lab07.viewmodel.NoteViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: NoteViewModel by viewModels()
    private lateinit var adapter: NoteAdapter

    private var selectedNote: NoteEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = NoteAdapter(
            onEditClick = { note ->
                setEditMode(note)
            },
            onDeleteClick = { note ->
                viewModel.deleteNote(note)
                if (selectedNote?.id == note.id) {
                    clearEditMode()
                }
                Toast.makeText(this, "Đã xóa ghi chú", Toast.LENGTH_SHORT).show()
            },
        )
        binding.recyclerNotes.layoutManager = LinearLayoutManager(this)
        binding.recyclerNotes.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            val title = binding.edtTitle.text.toString().trim()
            val content = binding.edtContent.text.toString().trim()

            if (title.isBlank() || content.isBlank()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ tiêu đề và nội dung", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val noteToEdit = selectedNote
            if (noteToEdit != null) {
                // Update mode
                val updatedNote = noteToEdit.copy(
                    title = title,
                    content = content,
                    timestamp = System.currentTimeMillis()
                )
                viewModel.updateNote(updatedNote)
                Toast.makeText(this, "Đã cập nhật ghi chú", Toast.LENGTH_SHORT).show()
                clearEditMode()
            } else {
                // Insert mode
                viewModel.addNote(title, content)
                Toast.makeText(this, "Đã lưu ghi chú", Toast.LENGTH_SHORT).show()
                binding.edtTitle.text?.clear()
                binding.edtContent.text?.clear()
            }
        }

        binding.btnCancel.setOnClickListener {
            clearEditMode()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.notesFlow.collect { notes ->
                    adapter.submitList(notes)
                    binding.tvStatus.text = "Tổng số Note: ${notes.size}"
                }
            }
        }
    }

    private fun setEditMode(note: NoteEntity) {
        selectedNote = note
        binding.edtTitle.setText(note.title)
        binding.edtContent.setText(note.content)
        binding.btnSave.text = "Cập nhật Note"
        binding.btnCancel.visibility = View.VISIBLE
    }

    private fun clearEditMode() {
        selectedNote = null
        binding.edtTitle.text?.clear()
        binding.edtContent.text?.clear()
        binding.btnSave.text = "Lưu Note"
        binding.btnCancel.visibility = View.GONE
    }
}
