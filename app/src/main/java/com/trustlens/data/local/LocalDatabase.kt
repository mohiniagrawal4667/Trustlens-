package com.trustlens.data.local

import androidx.room.*
import com.trustlens.data.model.ScannedMessage
import com.trustlens.data.model.TrustLevel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM scanned_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ScannedMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ScannedMessage)

    @Query("DELETE FROM scanned_messages")
    suspend fun deleteAll()
}

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = Gson().toJson(value)

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromTrustLevel(value: TrustLevel): String = value.name

    @TypeConverter
    fun toTrustLevel(value: String): TrustLevel = TrustLevel.valueOf(value)
}

@Database(entities = [ScannedMessage::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
}
