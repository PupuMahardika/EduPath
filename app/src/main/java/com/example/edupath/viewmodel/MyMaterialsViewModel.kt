package com.example.edupath.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edupath.datastore.PreferencesManager
import com.example.edupath.model.Material
import com.example.edupath.model.MaterialProgress
import com.example.edupath.repository.MaterialRepository
import com.example.edupath.api.response.ProgressRequest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MyMaterialsViewModel(private val context: Context) : ViewModel() {

    private val preferencesManager = PreferencesManager(context)
    private val materialRepository = MaterialRepository()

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

    private val _syncStatus = MutableStateFlow<String?>(null)
    val syncStatus: StateFlow<String?> = _syncStatus.asStateFlow()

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
                val session = preferencesManager.getCurrentSession().first()

                if (session != null) {
                    // Load materials
                    launch {
                        preferencesManager.getUserMaterials(session.userId).collect { materials ->
                            _userMaterials.value = materials
                        }
                    }

                    // Load progress
                    launch {
                        preferencesManager.getUserProgress(session.userId).collect { progressList ->
                            _progressMap.value = progressList.associateBy { it.materialId }
                        }
                    }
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

    // Sync progress ke server
    fun syncProgressToServer(materialId: String, progress: MaterialProgress) {
        viewModelScope.launch {
            _syncStatus.value = "Syncing progress to server..."

            try {
                val progressRequest = ProgressRequest(
                    materialId = materialId,
                    userId = progress.userId,
                    currentPage = progress.currentPage,
                    currentPosition = progress.currentPosition,
                    progress = progress.progress,
                    completed = progress.completed
                )

                // Convert materialId to Int for API
                val apiMaterialId = materialId.replace("api_", "").toIntOrNull() ?: 1

                val result = materialRepository.updateProgress(apiMaterialId, progressRequest)

                result.onSuccess {
                    _syncStatus.value = "Progress synced successfully"
                    kotlinx.coroutines.delay(2000)
                    _syncStatus.value = null
                }.onFailure { error ->
                    _syncStatus.value = "Sync failed: ${error.message}"
                    kotlinx.coroutines.delay(3000)
                    _syncStatus.value = null
                }
            } catch (e: Exception) {
                _syncStatus.value = "Error: ${e.message}"
                kotlinx.coroutines.delay(3000)
                _syncStatus.value = null
            }
        }
    }
}