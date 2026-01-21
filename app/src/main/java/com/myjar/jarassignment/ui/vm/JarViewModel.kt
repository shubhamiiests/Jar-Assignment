package com.myjar.jarassignment.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myjar.jarassignment.createRetrofit
import com.myjar.jarassignment.data.model.ComputerItem
import com.myjar.jarassignment.data.repository.JarRepository
import com.myjar.jarassignment.data.repository.JarRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    object Loading : UiState();
    data class Success(val data: List<ComputerItem>) : UiState()
    data class Error(val message: String) : UiState()
}

class JarViewModel(
    private val repository: JarRepository = JarRepositoryImpl(createRetrofit())
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState
    private val originalList = mutableListOf<ComputerItem>()
    private val _searchQuery = MutableStateFlow("")


    init {
        fetchData()
    }


    fun fetchData() {
        viewModelScope.launch {
            try {
                repository.fetchResults().collect { list ->
                    originalList.clear()
                    originalList.addAll(list)
                    _uiState.value = UiState.Success(list)
                    // _listStringData.value = list
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error fetching data: ${e.message}")

            }
        }
    }

    fun onSearch(query: String) {
        _searchQuery.value = query
        val filtered = if (query.isBlank()) {
            originalList.toList()
        } else {
            originalList.filter {
                it.name.contains(query, ignoreCase = true)

            }
        }
        _uiState.value = UiState.Success(filtered)
    }

    fun getItem(itemId: String?): ComputerItem? {
        return originalList.find { it.id == itemId }
    }
}