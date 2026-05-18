package com.mapnotes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mapnotes.model.AppSettings
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {

  @Query("SELECT * FROM app_settings WHERE id = :id")
  fun observeSettings(id: Int = AppSettings.DEFAULT_ID): Flow<AppSettings?>

  @Query("SELECT * FROM app_settings WHERE id = :id")
  suspend fun getSettings(id: Int = AppSettings.DEFAULT_ID): AppSettings?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(settings: AppSettings)
}