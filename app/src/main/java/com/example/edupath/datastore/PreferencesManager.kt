package com.example.edupath.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.edupath.data.User
import com.example.edupath.data.UserSession
import com.example.edupath.model.Material
import com.example.edupath.model.MaterialProgress
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "edupath_prefs")

class PreferencesManager(private val context: Context) {

    private val gson = Gson()

    companion object {
        private val USERS_KEY = stringPreferencesKey("users")
        private val CURRENT_SESSION_KEY = stringPreferencesKey("current_session")
        private val MATERIALS_KEY = stringPreferencesKey("materials")
        private val MATERIAL_PROGRESS_KEY = stringPreferencesKey("material_progress")
    }

    // === USER MANAGEMENT ===

    suspend fun registerUser(name: String, email: String, password: String): Result<User> {
        return try {
            val users = getAllUsers().first()

            if (users.any { it.email == email }) {
                return Result.failure(Exception("Email already registered"))
            }

            val newUser = User(
                id = "user_${System.currentTimeMillis()}",
                name = name,
                email = email,
                password = password
            )

            val updatedUsers = users + newUser
            saveUsers(updatedUsers)

            Result.success(newUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<UserSession> {
        return try {
            val users = getAllUsers().first()
            val user = users.find { it.email == email && it.password == password }

            if (user != null) {
                val session = UserSession(
                    userId = user.id,
                    userName = user.name,
                    userEmail = user.email
                )
                saveSession(session)
                Result.success(session)
            } else {
                Result.failure(Exception("Invalid email or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logoutUser() {
        context.dataStore.edit { preferences ->
            preferences.remove(CURRENT_SESSION_KEY)
        }
    }

    fun getCurrentSession(): Flow<UserSession?> {
        return context.dataStore.data.map { preferences ->
            val sessionJson = preferences[CURRENT_SESSION_KEY]
            sessionJson?.let {
                gson.fromJson(it, UserSession::class.java)
            }
        }
    }

    fun isUserLoggedIn(): Flow<Boolean> {
        return getCurrentSession().map { it != null }
    }

    private suspend fun saveSession(session: UserSession) {
        context.dataStore.edit { preferences ->
            preferences[CURRENT_SESSION_KEY] = gson.toJson(session)
        }
    }

    private fun getAllUsers(): Flow<List<User>> {
        return context.dataStore.data.map { preferences ->
            val usersJson = preferences[USERS_KEY] ?: "[]"
            val type = object : TypeToken<List<User>>() {}.type
            gson.fromJson(usersJson, type) ?: emptyList()
        }
    }

    private suspend fun saveUsers(users: List<User>) {
        context.dataStore.edit { preferences ->
            preferences[USERS_KEY] = gson.toJson(users)
        }
    }

    // === MATERIAL MANAGEMENT ===

    suspend fun saveMaterial(material: Material) {
        val materials = getAllMaterials().first().toMutableList()
        materials.add(material)

        context.dataStore.edit { preferences ->
            preferences[MATERIALS_KEY] = gson.toJson(materials)
        }
    }

    fun getAllMaterials(): Flow<List<Material>> {
        return context.dataStore.data.map { preferences ->
            val materialsJson = preferences[MATERIALS_KEY] ?: "[]"
            val type = object : TypeToken<List<Material>>() {}.type
            gson.fromJson(materialsJson, type) ?: emptyList()
        }
    }

    fun getUserMaterials(userId: String): Flow<List<Material>> {
        return getAllMaterials().map { materials ->
            materials.filter { it.userId == userId }
        }
    }

    fun getMaterialById(materialId: String): Flow<Material?> {
        return getAllMaterials().map { materials ->
            materials.find { it.id == materialId }
        }
    }

    suspend fun deleteMaterial(materialId: String) {
        val materials = getAllMaterials().first().toMutableList()
        materials.removeAll { it.id == materialId }

        context.dataStore.edit { preferences ->
            preferences[MATERIALS_KEY] = gson.toJson(materials)
        }
    }

    // === MATERIAL PROGRESS TRACKING ===

    suspend fun saveMaterialProgress(progress: MaterialProgress) {
        val progressList = getAllProgress().first().toMutableList()

        // Remove existing progress for same material
        progressList.removeAll { it.materialId == progress.materialId && it.userId == progress.userId }
        progressList.add(progress)

        context.dataStore.edit { preferences ->
            preferences[MATERIAL_PROGRESS_KEY] = gson.toJson(progressList)
        }
    }

    fun getMaterialProgress(materialId: String, userId: String): Flow<MaterialProgress?> {
        return getAllProgress().map { progressList ->
            progressList.find { it.materialId == materialId && it.userId == userId }
        }
    }

    fun getUserProgress(userId: String): Flow<List<MaterialProgress>> {
        return getAllProgress().map { progressList ->
            progressList.filter { it.userId == userId }
        }
    }

    private fun getAllProgress(): Flow<List<MaterialProgress>> {
        return context.dataStore.data.map { preferences ->
            val progressJson = preferences[MATERIAL_PROGRESS_KEY] ?: "[]"
            val type = object : TypeToken<List<MaterialProgress>>() {}.type
            gson.fromJson(progressJson, type) ?: emptyList()
        }
    }
}