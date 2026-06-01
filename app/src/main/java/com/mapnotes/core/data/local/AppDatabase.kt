package com.mapnotes.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mapnotes.core.data.local.note.DefaultNotesSeed
import com.mapnotes.core.data.local.note.NoteDao
import com.mapnotes.core.data.local.note.NoteEntity
import com.mapnotes.core.data.local.persisted.PersistedAppStateDao
import com.mapnotes.core.data.local.persisted.PersistedAppStateEntity
import com.mapnotes.core.data.local.settings.AppSettingsEntity
import com.mapnotes.core.data.local.settings.SettingsDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private const val DatabaseName = "mapnotes_database"

/**
 * Local Room database for MapNotes.
 *
 * Stores notes, app settings, and app runtime state persisted between sessions.
 */
@Database(
  entities = [
    NoteEntity::class,
    AppSettingsEntity::class,
    PersistedAppStateEntity::class
  ],
  version = 3,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

  /**
   * Returns the DAO for note operations.
   */
  abstract fun noteDao(): NoteDao

  /**
   * Returns the DAO for settings operations.
   */
  abstract fun settingsDao(): SettingsDao

  /**
   * Returns the DAO for persisted app state operations.
   */
  abstract fun persistedAppStateDao(): PersistedAppStateDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    /**
     * Returns the singleton database instance.
     */
    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: buildDatabase(context.applicationContext)
          .also { database -> INSTANCE = database }
      }
    }

    private fun buildDatabase(context: Context): AppDatabase {
      return Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        DatabaseName
      )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .addCallback(SeedDatabaseCallback(context))
        .build()
    }
  }

  /**
   * Seeds default data when the database is created for the first time.
   */
  private class SeedDatabaseCallback(
    private val context: Context
  ) : Callback() {

    private val seedScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate(db: SupportSQLiteDatabase) {
      super.onCreate(db)

      seedScope.launch {
        val database = getDatabase(context)

        database.noteDao().insertAll(DefaultNotesSeed.create())
        database.settingsDao().upsert(AppSettingsEntity())
      }
    }
  }
}