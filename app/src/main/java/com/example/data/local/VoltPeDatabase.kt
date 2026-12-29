package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TransactionEntity::class, ReferralEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class VoltPeDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun referralDao(): ReferralDao

    companion object {
        @Volatile
        private var INSTANCE: VoltPeDatabase? = null

        fun getInstance(context: Context): VoltPeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VoltPeDatabase::class.java,
                    "voltpe_local.db",
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
