package com.example.edupath.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import com.example.edupath.model.Material
import com.example.edupath.repository.MaterialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ExploreViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // State untuk search query
    private val _searchQuery = MutableStateFlow(
        savedStateHandle.get<String>(SEARCH_QUERY_KEY) ?: ""
    )
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // State untuk selected category
    private val _selectedCategory = MutableStateFlow(
        savedStateHandle.get<String>(SELECTED_CATEGORY_KEY) ?: "All"
    )
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // State untuk materials list
    private val _materials = MutableStateFlow<List<Material>>(emptyList())
    val materials: StateFlow<List<Material>> = _materials.asStateFlow()

    // State untuk loading
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadMaterials()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        savedStateHandle[SEARCH_QUERY_KEY] = query
        filterMaterials()
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
        savedStateHandle[SELECTED_CATEGORY_KEY] = category
        filterMaterials()
    }

    private fun loadMaterials() {
        _isLoading.value = true
        _materials.value = MaterialRepository.getAllMaterials()
        _isLoading.value = false
        filterMaterials()
    }

    private fun filterMaterials() {
        var filtered = MaterialRepository.getAllMaterials()

        // Filter by category
        if (_selectedCategory.value != "All") {
            filtered = filtered.filter { it.category == _selectedCategory.value }
        }

        // Filter by search query
        if (_searchQuery.value.isNotBlank()) {
            filtered = filtered.filter {
                it.title.contains(_searchQuery.value, ignoreCase = true) ||
                        it.description.contains(_searchQuery.value, ignoreCase = true)
            }
        }

        _materials.value = filtered
    }

    companion object {
        private const val SEARCH_QUERY_KEY = "search_query"
        private const val SELECTED_CATEGORY_KEY = "selected_category"
    }
}