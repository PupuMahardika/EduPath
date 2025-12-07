package com.example.edupath.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edupath.datastore.PreferencesManager
import com.example.edupath.model.Material
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExploreViewModel(private val context: Context) : ViewModel() {

    private val preferencesManager = PreferencesManager(context)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _allMaterials = MutableStateFlow<List<Material>>(emptyList())

    val materials: StateFlow<List<Material>> = combine(
        _allMaterials,
        _searchQuery,
        _selectedCategory
    ) { materials, query, category ->
        materials
            .filter { material ->
                val matchesCategory = category == "All" || material.category == category
                val matchesSearch = query.isBlank() ||
                        material.title.contains(query, ignoreCase = true)
                matchesCategory && matchesSearch
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadMaterials()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    private fun loadMaterials() {
        viewModelScope.launch {
            _isLoading.value = true
            preferencesManager.getAllMaterials().collect { materials ->
                _allMaterials.value = materials
                _isLoading.value = false
            }
        }
    }

    fun refreshMaterials() {
        loadMaterials()
    }
}