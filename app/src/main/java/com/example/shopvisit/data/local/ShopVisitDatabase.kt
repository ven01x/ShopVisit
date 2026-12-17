package com.example.shopvisit.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ShopVisitEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ShopVisitDatabase : RoomDatabase() {
    abstract fun shopVisitDao(): ShopVisitDao
}
