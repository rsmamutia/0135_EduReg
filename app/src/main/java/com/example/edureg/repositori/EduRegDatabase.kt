package com.example.edureg.repositori

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.edureg.modeldata.DraftPendaftaranEntity

@Dao
interface DraftDao {
    @Query("SELECT * FROM draft_pendaftaran WHERE userId = :userId LIMIT 1")
    suspend fun getDraftByUser(userId: Int): DraftPendaftaranEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDraft(draft: DraftPendaftaranEntity)

    @Query("DELETE FROM draft_pendaftaran WHERE userId = :userId")
    suspend fun deleteDraft(userId: Int)
}

@Database(entities = [DraftPendaftaranEntity::class], version = 1, exportSchema = false)
abstract class EduRegDatabase : RoomDatabase() {
    abstract fun draftDao(): DraftDao

    companion object {
        @Volatile
        private var INSTANCE: EduRegDatabase? = null

        fun getInstance(context: Context): EduRegDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EduRegDatabase::class.java,
                    "edureg_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
