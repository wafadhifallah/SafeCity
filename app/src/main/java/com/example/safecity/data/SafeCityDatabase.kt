package com.example.safecity.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Incident::class, User::class], version = 2, exportSchema = false)
abstract class SafeCityDatabase : RoomDatabase() {

    abstract fun incidentDao(): IncidentDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: SafeCityDatabase? = null

        fun getDatabase(context: Context): SafeCityDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SafeCityDatabase::class.java,
                    "safecity_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = getDatabase(context).userDao()
                                dao.insert(User(username = "admin", password = "admin123", role = "ADMIN"))
                                dao.insert(User(username = "user", password = "user123", role = "USER"))
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}