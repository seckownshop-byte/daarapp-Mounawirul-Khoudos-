package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "talibes")
data class Talibe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matricule: String,
    val firstName: String,
    val lastName: String,
    val gender: String, // "M", "F"
    val birthDate: String, // yyyy-MM-dd
    val birthPlace: String,
    val age: Int,
    val address: String,
    val phone: String,
    val parentName: String,
    val parentPhone: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val enrollmentDate: String, // yyyy-MM-dd
    val regime: String, // "Interne", "Semi-Interne", "Externe"
    val dormitoryId: Long?, // Nullable link to Dormitory
    val comments: String,
    val photoUrl: String, // local path or drawable name or custom
    val status: String, // "Actif", "Archivé", "Suspendu"
    val documents: String // Comma-separated metadata, e.g., "Extrait,Photo,Autorisation"
)

@Entity(tableName = "pedagogy_progress")
data class PedagogyProgress(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val talibeId: Long,
    val currentHizb: Double, // 1 to 60
    val currentJuz: Int, // 1 to 30
    val lastSurah: String,
    val revisionProgress: String, // "Excellent", "Moyen", "À revoir"
    val lastLessonDate: String,
    val grade: Double, // Average grade out of 20
    val recommendations: String
)

@Entity(tableName = "attendance_records")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val talibeId: Long,
    val date: String, // yyyy-MM-dd
    val status: String, // "Présent", "Absent", "Retard"
    val justified: Boolean,
    val justification: String
)

@Entity(tableName = "discipline_records")
data class Discipline(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val talibeId: Long,
    val date: String, // yyyy-MM-dd
    val type: String, // "Récompense", "Avertissement", "Sanction"
    val description: String,
    val authority: String
)

@Entity(tableName = "health_records")
data class HealthRecord(
    @PrimaryKey val talibeId: Long,
    val bloodGroup: String, // "A+", "B-", "O+", etc.
    val allergies: String,
    val treatments: String,
    val vaccinations: String,
    val consultations: String
)

@Entity(tableName = "finance_transactions")
data class FinanceTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val talibeId: Long?, // Nullable for general transactions
    val date: String, // yyyy-MM-dd
    val type: String, // "Recette", "Dépense"
    val category: String, // "Inscription", "Scolarité", "Don", "Salaire", "Nourriture", "Électricité", "Autre"
    val amount: Double,
    val paymentStatus: String, // "Payé", "Impayé", "Partiel"
    val receiptNumber: String,
    val description: String
)

@Entity(tableName = "dormitories")
data class Dormitory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buildingName: String,
    val roomNumber: String,
    val capacity: Int,
    val occupiedBeds: Int
)

@Entity(tableName = "library_books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // "Coran", "Hadith", "Fiqh", "Sira", "Arabe", "Autre"
    val author: String,
    val availableCount: Int,
    val totalCount: Int,
    val qrCode: String
)

@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val category: String, // "Mobilier", "Matériel pédagogique", "Uniforme", "Alimentation", "Autre"
    val quantity: Int,
    val alertThreshold: Int,
    val lastUpdate: String
)

@Entity(tableName = "app_users")
data class AppUser(
    @PrimaryKey val username: String,
    val passwordHash: String, // Plain for easy prototype check
    val fullName: String,
    val role: String, // "Admin", "Directeur", "Enseignant", "Comptable", "Bibliothécaire", "Surveillant", "Parent"
    val permissions: String // Comma-separated roles/actions
)
