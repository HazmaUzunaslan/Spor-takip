package com.example.antrenmansayaci.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.PrimaryKey
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "antrenman_kayitlari")
data class AntrenmanKaydi(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hareketAdi: String,
    val setSayisi: Int,
    val tekrarSayisi: Int,
    val yakilanKalori: Double,
    val tarih: String,
    val saat: String,
    val timestamp: Long
)

@Dao
interface AntrenmanDao {
    @Query("SELECT * FROM antrenman_kayitlari ORDER BY timestamp DESC")
    fun tumKayitlariGetir(): Flow<List<AntrenmanKaydi>>

    @Insert
    suspend fun ekle(kayit: AntrenmanKaydi)

    @Delete
    suspend fun sil(kayit: AntrenmanKaydi)
}

@Database(entities = [AntrenmanKaydi::class], version = 1, exportSchema = false)
abstract class AntrenmanDatabase : RoomDatabase() {
    abstract fun antrenmanDao(): AntrenmanDao

    companion object {
        @Volatile
        private var INSTANCE: AntrenmanDatabase? = null

        fun getDatabase(context: Context): AntrenmanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AntrenmanDatabase::class.java,
                    "antrenman_veritabani"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
