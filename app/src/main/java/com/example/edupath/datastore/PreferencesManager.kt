package com.example.edupath.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.edupath.data.User
import com.example.edupath.data.UserSession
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
        private val MATERIAL_PROGRESS_PREFIX = "material_progress_"
        private val UPLOADED_MATERIALS_KEY = stringPreferencesKey("uploaded_materials")
    }

    // === USER MANAGEMENT ===

    suspend fun registerUser(name: String, email: String, password: String): Result<User> {
        return try {
            val users = getAllUsers().first()

            // Check if email already exists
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

    // === MATERIAL PROGRESS TRACKING ===

    suspend fun saveMaterialProgress(materialId: String, progress: Float) {
        val key = stringPreferencesKey("${MATERIAL_PROGRESS_PREFIX}$materialId")
        context.dataStore.edit { preferences ->
            preferences[key] = progress.toString()
        }
    }

    fun getMaterialProgress(materialId: String): Flow<Float> {
        val key = stringPreferencesKey("${MATERIAL_PROGRESS_PREFIX}$materialId")
        return context.dataStore.data.map { preferences ->
            preferences[key]?.toFloatOrNull() ?: 0f
        }
    }

    // === UPLOADED MATERIALS ===

    suspend fun saveUploadedMaterial(material: com.example.edupath.data.UploadedMaterial) {
        val materials = getUploadedMaterials().first().toMutableList()
        materials.add(material)

        context.dataStore.edit { preferences ->
            preferences[UPLOADED_MATERIALS_KEY] = gson.toJson(materials)
        }
    }

    fun getUploadedMaterials(): Flow<List<com.example.edupath.data.UploadedMaterial>> {
        return context.dataStore.data.map { preferences ->
            val materialsJson = preferences[UPLOADED_MATERIALS_KEY] ?: "[]"
            val type = object : TypeToken<List<com.example.edupath.data.UploadedMaterial>>() {}.type
            gson.fromJson(materialsJson, type) ?: emptyList()
        }
    }

    fun getUserUploadedMaterials(userId: String): Flow<List<com.example.edupath.data.UploadedMaterial>> {
        return getUploadedMaterials().map { materials ->
            materials.filter { it.userId == userId }
        }
    }
}