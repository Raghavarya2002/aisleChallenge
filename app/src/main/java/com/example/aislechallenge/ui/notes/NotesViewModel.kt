package com.example.aislechallenge.ui.notes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aislechallenge.data.model.Note
import com.example.aislechallenge.data.repository.AisleRepository
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: AisleRepository) : ViewModel() {

    private val _notesResult = MutableLiveData<Result<Note>>()
    val notesResult: LiveData<Result<Note>> = _notesResult

    fun fetchNotes(token: String) {
        viewModelScope.launch {
            _notesResult.value = repository.getNotes(token)
        }
    }
}

