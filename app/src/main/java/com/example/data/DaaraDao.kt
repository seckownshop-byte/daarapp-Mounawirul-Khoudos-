package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DaaraDao {

    // --- Talibés ---
    @Query("SELECT * FROM talibes ORDER BY id DESC")
    fun getAllTalibes(): Flow<List<Talibe>>

    @Query("SELECT * FROM talibes WHERE id = :id LIMIT 1")
    suspend fun getTalibeById(id: Long): Talibe?

    @Query("SELECT * FROM talibes WHERE status = :status ORDER BY id DESC")
    fun getTalibesByStatus(status: String): Flow<List<Talibe>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTalibe(talibe: Talibe): Long

    @Update
    suspend fun updateTalibe(talibe: Talibe)

    @Delete
    suspend fun deleteTalibe(talibe: Talibe)


    // --- Pédagogie ---
    @Query("SELECT * FROM pedagogy_progress")
    fun getAllProgress(): Flow<List<PedagogyProgress>>

    @Query("SELECT * FROM pedagogy_progress WHERE talibeId = :talibeId LIMIT 1")
    fun getProgressForTalibeFlow(talibeId: Long): Flow<PedagogyProgress?>

    @Query("SELECT * FROM pedagogy_progress WHERE talibeId = :talibeId LIMIT 1")
    suspend fun getProgressForTalibe(talibeId: Long): PedagogyProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: PedagogyProgress)


    // --- Présences ---
    @Query("SELECT * FROM attendance_records ORDER BY date DESC")
    fun getAllAttendance(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance_records WHERE talibeId = :talibeId ORDER BY date DESC")
    fun getAttendanceForTalibe(talibeId: Long): Flow<List<Attendance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)


    // --- Discipline ---
    @Query("SELECT * FROM discipline_records ORDER BY date DESC")
    fun getAllDiscipline(): Flow<List<Discipline>>

    @Query("SELECT * FROM discipline_records WHERE talibeId = :talibeId ORDER BY date DESC")
    fun getDisciplineForTalibe(talibeId: Long): Flow<List<Discipline>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiscipline(discipline: Discipline)


    // --- Santé ---
    @Query("SELECT * FROM health_records WHERE talibeId = :talibeId LIMIT 1")
    fun getHealthForTalibeFlow(talibeId: Long): Flow<HealthRecord?>

    @Query("SELECT * FROM health_records WHERE talibeId = :talibeId LIMIT 1")
    suspend fun getHealthForTalibe(talibeId: Long): HealthRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealth(health: HealthRecord)


    // --- Finances ---
    @Query("SELECT * FROM finance_transactions ORDER BY date DESC, id DESC")
    fun getAllTransactions(): Flow<List<FinanceTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: FinanceTransaction)

    @Delete
    suspend fun deleteTransaction(transaction: FinanceTransaction)


    // --- Dortoirs ---
    @Query("SELECT * FROM dormitories")
    fun getAllDormitories(): Flow<List<Dormitory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDormitory(dormitory: Dormitory)

    @Query("UPDATE dormitories SET occupiedBeds = :occupied WHERE id = :id")
    suspend fun updateDormitoryOccupancy(id: Long, occupied: Int)


    // --- Bibliothèque ---
    @Query("SELECT * FROM library_books ORDER BY title ASC")
    fun getAllBooks(): Flow<List<Book>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book)


    // --- Inventaire ---
    @Query("SELECT * FROM inventory_items ORDER BY itemName ASC")
    fun getAllInventoryItems(): Flow<List<InventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItem)


    // --- Utilisateurs ---
    @Query("SELECT * FROM app_users")
    fun getAllUsers(): Flow<List<AppUser>>

    @Query("SELECT * FROM app_users WHERE username = :username LIMIT 1")
    suspend fun getUser(username: String): AppUser?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: AppUser)
}
