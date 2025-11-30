package com.example.edupath.repository

import com.example.edupath.R
import com.example.edupath.model.Material
import com.example.edupath.model.MyMaterial

object MaterialRepository {

    private val allMaterials = listOf(
        Material(
            id = "1",
            icon = "🎮",
            title = "Game Logic",
            category = "Programming",
            rating = "4.6",
            duration = "10h 30m",
            description = "Learn fundamental game logic and algorithms for interactive entertainment",
            imageRes = R.drawable.ic_material_programming
        ),
        Material(
            id = "2",
            icon = "📦",
            title = "3D Design Basics",
            category = "Design",
            rating = "4.6",
            duration = "10h 30m",
            description = "Master the fundamentals of 3D modeling and rendering",
            imageRes = R.drawable.ic_material_design
        ),
        Material(
            id = "3",
            icon = "🎨",
            title = "UI/UX Principles",
            category = "UI/UX",
            rating = "4.8",
            duration = "8h 45m",
            description = "Design beautiful and intuitive user interfaces",
            imageRes = R.drawable.ic_material_uiux
        ),
        Material(
            id = "4",
            icon = "💻",
            title = "Web Development",
            category = "Programming",
            rating = "4.7",
            duration = "15h 20m",
            description = "Build modern web applications with latest technologies",
            imageRes = R.drawable.ic_material_programming
        ),
        Material(
            id = "5",
            icon = "📱",
            title = "Mobile App Design",
            category = "Design",
            rating = "4.5",
            duration = "12h 15m",
            description = "Create stunning mobile application interfaces",
            imageRes = R.drawable.ic_material_design
        ),
        Material(
            id = "6",
            icon = "🖼️",
            title = "Graphic Design",
            category = "Design",
            rating = "4.9",
            duration = "9h 30m",
            description = "Learn professional graphic design techniques",
            imageRes = R.drawable.ic_material_design
        ),
        Material(
            id = "7",
            icon = "🔍",
            title = "User Research",
            category = "UI/UX",
            rating = "4.4",
            duration = "6h 45m",
            description = "Conduct effective user research and testing",
            imageRes = R.drawable.ic_material_uiux
        ),
        Material(
            id = "8",
            icon = "⚙️",
            title = "Backend Development",
            category = "Programming",
            rating = "4.6",
            duration = "18h 00m",
            description = "Build scalable backend systems and APIs",
            imageRes = R.drawable.ic_material_programming
        )
    )

    private val myMaterialsList = mutableListOf(
        MyMaterial(
            id = "2",
            icon = "📦",
            title = "3D Design Basics",
            category = "Design",
            progress = 0.192f,  // 19.2%
            duration = "10h 30m",
            description = "Master the fundamentals of 3D modeling and rendering",
            imageRes = R.drawable.ic_material_design,
            lastAccessed = "2 hours ago"
        ),
        MyMaterial(
            id = "3",
            icon = "🎨",
            title = "UI/UX Principles",
            category = "UI/UX",
            progress = 0.65f,  // 65%
            duration = "8h 45m",
            description = "Design beautiful and intuitive user interfaces",
            imageRes = R.drawable.ic_material_uiux,
            lastAccessed = "1 day ago"
        ),
        MyMaterial(
            id = "1",
            icon = "🎮",
            title = "Game Logic",
            category = "Programming",
            progress = 0.42f,  // 42%
            duration = "10h 30m",
            description = "Learn fundamental game logic and algorithms",
            imageRes = R.drawable.ic_material_programming,
            lastAccessed = "3 days ago"
        )
    )

    fun getAllMaterials(): List<Material> = allMaterials

    fun getMaterialsByCategory(category: String): List<Material> {
        return if (category == "All") {
            allMaterials
        } else {
            allMaterials.filter { it.category == category }
        }
    }

    fun searchMaterials(query: String): List<Material> {
        return allMaterials.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
        }
    }

    fun getMyMaterials(): List<MyMaterial> = myMaterialsList

    fun getMyMaterialsByCategory(category: String): List<MyMaterial> {
        return if (category == "All") {
            myMaterialsList
        } else {
            myMaterialsList.filter { it.category == category }
        }
    }

    fun searchMyMaterials(query: String): List<MyMaterial> {
        return myMaterialsList.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
        }
    }

    fun getMaterialById(id: String): Material? {
        return allMaterials.find { it.id == id }
    }

    fun getMyMaterialById(id: String): MyMaterial? {
        return myMaterialsList.find { it.id == id }
    }

    fun updateProgress(materialId: String, progress: Float) {
        val index = myMaterialsList.indexOfFirst { it.id == materialId }
        if (index != -1) {
            myMaterialsList[index] = myMaterialsList[index].copy(progress = progress)
        }
    }
}