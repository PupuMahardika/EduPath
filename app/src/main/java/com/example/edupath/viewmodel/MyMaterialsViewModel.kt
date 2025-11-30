package com.example.edupath.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import com.example.edupath.model.MyMaterial
import com.example.edupath.repository.MaterialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MyMaterialsViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _searchQuery = MutableStateFlow(
        savedStateHandle.get<String>(SEARCH_QUERY_KEY) ?: ""
    )
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(
        savedStateHandle.get<String>(SELECTED_CATEGORY_KEY) ?: "All"
    )
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _myMaterials = MutableStateFlow<List<MyMaterial>>(emptyList())
    val myMaterials: StateFlow<List<MyMaterial>> = _myMaterials.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadMyMaterials()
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

    private fun loadMyMaterials() {
        _isLoading.value = true
        _myMaterials.value = MaterialRepository.getMyMaterials()
        _isLoading.value = false
        filterMaterials()
    }

    private fun filterMaterials() {
        var filtered = MaterialRepository.getMyMaterials()

        if (_selectedCategory.value != "All") {
            filtered = filtered.filter { it.category == _selectedCategory.value }
        }

        if (_searchQuery.value.isNotBlank()) {
            filtered = filtered.filter {
                it.title.contains(_searchQuery.value, ignoreCase = true) ||
                        it.description.contains(_searchQuery.value, ignoreCase = true)
            }
        }

        _myMaterials.value = filtered
    }

    fun refreshMaterials() {
        loadMyMaterials()
    }

    companion object {
        private const val SEARCH_QUERY_KEY = "search_query"
        private const val SELECTED_CATEGORY_KEY = "selected_category"
    }
}