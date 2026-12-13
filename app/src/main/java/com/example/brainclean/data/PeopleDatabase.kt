package com.example.brainclean.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "people")
data class PersonProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String = "",
    val phone: String = "",
    val relationship: String = "",
    val birthday: String = "",
    val occupation: String = "",
    val preferences: String = "",
    val memo: String = ""
)

@Dao
interface PeopleDao {
    @Query("SELECT * FROM people ORDER BY name COLLATE NOCASE, id")
    fun observe(): Flow<List<PersonProfile>>

    @Upsert
    suspend fun save(profile: PersonProfile)

    @Delete
    suspend fun delete(profile: PersonProfile)
}

@Database(entities = [PersonProfile::class], version = 1, exportSchema = false)
abstract class PeopleDatabase : RoomDatabase() {
    abstract fun peopleDao(): PeopleDao

    companion object {
        @Volatile private var instance: PeopleDatabase? = null
        fun get(context: Context): PeopleDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, PeopleDatabase::class.java, "people_local"
            ).build().also { instance = it }
        }
    }
}
