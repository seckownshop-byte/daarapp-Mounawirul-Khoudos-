package com.example.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Talibe::class,
        PedagogyProgress::class,
        Attendance::class,
        Discipline::class,
        HealthRecord::class,
        FinanceTransaction::class,
        Dormitory::class,
        Book::class,
        InventoryItem::class,
        AppUser::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DaaraDatabase : RoomDatabase() {
    abstract fun daaraDao(): DaaraDao
}
