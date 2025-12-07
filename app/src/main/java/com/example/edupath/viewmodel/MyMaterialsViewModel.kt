package com.example.edupath.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edupath.datastore.PreferencesManager
import com.example.edupath.model.Material
import com.example.edupath.model.MaterialProgress
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MyMaterialsViewModel(private val context: Context) : ViewModel() {

    private val preferencesManager = PreferencesManager(context)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _userMaterials = MutableStateFlow<List<Material>>(emptyList())
    private val _progressMap = MutableStateFlow<Map<String, MaterialProgress>>(emptyMap())

    val myMaterials: StateFlow<List<Pair<Material, MaterialProgress?>>> = combine(
        _userMaterials,
        _progressMap,
        _searchQuery,
        _selectedCategory
    ) { materials, progressMap, query, category ->
        materials
            .filter { material ->
                val matchesCategory = category == "All" || material.category == category
                val matchesSearch = query.isBlank() ||
                        material.title.contains(query, ignoreCase = true)
                matchesCategory && matchesSearch
            }
            .map { material ->
                material to progressMap[material.id]
            }
            .sortedByDescending { it.second?.lastAccessed ?: 0L }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadUserMaterials()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    private fun loadUserMaterials() {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                // Get current user session
                val session = preferencesManager.getCurrentSession().first()

                if (session != null) {
                    // Get user's materials (only first emission)
                    val materials = preferencesManager.getUserMaterials(session.userId).first()
                    _userMaterials.value = materials

                    // Get progress for user's materials (only first emission)
                    val progressList = preferencesManager.getUserProgress(session.userId).first()
                    _progressMap.value = progressList.associateBy { it.materialId }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshMaterials() {
        loadUserMaterials()
    }
}