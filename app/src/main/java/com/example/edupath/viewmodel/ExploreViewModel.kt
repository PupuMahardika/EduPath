package com.example.edupath.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edupath.datastore.PreferencesManager
import com.example.edupath.model.Material
import com.example.edupath.repository.MaterialRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExploreViewModel(private val context: Context) : ViewModel() {

    private val preferencesManager = PreferencesManager(context)
    private val materialRepository = MaterialRepository()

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

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _syncStatus = MutableStateFlow<String?>(null)
    val syncStatus: StateFlow<String?> = _syncStatus.asStateFlow()

    init {
        loadMaterials()
        syncMaterialsFromServer()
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
        syncMaterialsFromServer()
    }

    // Sync materi dari server menggunakan REST API
    fun syncMaterialsFromServer() {
        viewModelScope.launch {
            _syncStatus.value = "Syncing materials from server..."

            try {
                val result = materialRepository.getMaterialsFromServer()

                result.onSuccess { apiMaterials ->
                    _syncStatus.value = "Successfully synced ${apiMaterials.size} materials"

                    // Convert API response to local Material model
                    apiMaterials.take(10).forEach { apiMaterial ->
                        val localMaterial = Material(
                            id = "api_${apiMaterial.id}",
                            title = apiMaterial.title,
                            category = getCategoryFromTitle(apiMaterial.title),
                            fileUri = "https://via.placeholder.com/600/92c952",
                            fileType = "image",
                            userId = "server_${apiMaterial.userId}",
                            uploadedAt = System.currentTimeMillis()
                        )

                        // Save to local storage
                        preferencesManager.saveMaterial(localMaterial)
                    }

                    // Clear sync status after 3 seconds
                    kotlinx.coroutines.delay(3000)
                    _syncStatus.value = null

                }.onFailure { error ->
                    _errorMessage.value = "Sync failed: ${error.message}"
                    _syncStatus.value = null
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _syncStatus.value = null
            }
        }
    }

    private fun getCategoryFromTitle(title: String): String {
        return when {
            title.contains("design", ignoreCase = true) -> "Design"
            title.contains("code", ignoreCase = true) ||
                    title.contains("programming", ignoreCase = true) -> "Programming"
            title.contains("ui", ignoreCase = true) ||
                    title.contains("ux", ignoreCase = true) -> "UI/UX"
            else -> "Design"
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}