package com.mapnotes.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mapnotes.model.AppSettings
import com.mapnotes.model.Note
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Local Room database.
 */
@Database(
  entities = [
    Note::class,
    AppSettings::class
  ],
  version = 2,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

  abstract fun noteDao(): NoteDao

  abstract fun settingsDao(): SettingsDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "mapnotes_database"
        )
          .addCallback(SeedDatabaseCallback())
          .build()

        INSTANCE = instance
        instance
      }
    }
  }

  private class SeedDatabaseCallback : Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
      super.onCreate(db)

      INSTANCE?.let { database ->
        CoroutineScope(Dispatchers.IO).launch {
          populateDatabase(database.noteDao())
          database.settingsDao().upsert(AppSettings())
        }
      }
    }

    private suspend fun populateDatabase(dao: NoteDao) {
      dao.insertAll(DefaultNotes.create())
    }
  }
}