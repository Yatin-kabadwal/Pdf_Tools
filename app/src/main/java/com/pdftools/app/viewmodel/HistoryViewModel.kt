package com.pdftools.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdftools.app.data.db.AppDatabase
import com.pdftools.app.data.model.HistoryEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).historyDao()

    val history = dao.getAllHistory().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun deleteItem(item: HistoryEntity) {
        viewModelScope.launch { dao.deleteHistory(item) }
    }

    fun clearAll() {
        viewModelScope.launch { dao.deleteAllHistory() }
    }

    fun addHistory(item: HistoryEntity) {
        viewModelScope.launch { dao.insertHistory(item) }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory {
            return ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        }
    }
}