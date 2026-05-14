package com.example.smartvaultnotes.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.smartvaultnotes.data.dao.NoteDao
import com.example.smartvaultnotes.data.entities.NoteEntity

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        const val DATABASE_NAME = "smart_vault.db"
    }
}
