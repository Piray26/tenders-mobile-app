package com.example.mobile_app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "procurements")
data class ProcurementEntity(
    @PrimaryKey val id: Int,
    val kind: String,
    val title: String,
    val organization: String,
    val amountRub: Long,
    val deadlineDate: String,
    val region: String,
    val city: String,
    val category: String,
    val status: String,
    val description: String,
    val documentsJson: String
)

@Entity(tableName = "favorites", primaryKeys = ["accountEmail", "procurementId"])
data class FavoriteEntity(val accountEmail: String, val procurementId: Int)

@Dao
abstract class RegistryDao {
    @Query("SELECT * FROM procurements ORDER BY deadlineDate, id")
    abstract fun observeProcurements(): Flow<List<ProcurementEntity>>

    @Query("DELETE FROM procurements")
    protected abstract suspend fun clearProcurements()

    @Insert
    protected abstract suspend fun insertProcurements(items: List<ProcurementEntity>)

    @Transaction
    open suspend fun replaceProcurements(items: List<ProcurementEntity>) {
        clearProcurements()
        insertProcurements(items)
    }

    @Query("SELECT procurementId FROM favorites WHERE accountEmail = :email")
    abstract fun observeFavorites(email: String): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertFavorite(item: FavoriteEntity): Long

    @Query("DELETE FROM favorites WHERE accountEmail = :email AND procurementId = :id")
    protected abstract suspend fun deleteFavorite(email: String, id: Int)

    @Transaction
    open suspend fun toggleFavorite(email: String, id: Int) {
        if (insertFavorite(FavoriteEntity(email, id)) == -1L) {
            deleteFavorite(email, id)
        }
    }
}

@Database(entities = [ProcurementEntity::class, FavoriteEntity::class], version = 1)
abstract class RegistryDatabase : RoomDatabase() {
    abstract fun registryDao(): RegistryDao

    companion object {
        @Volatile
        private var instance: RegistryDatabase? = null

        fun get(context: Context): RegistryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                RegistryDatabase::class.java,
                "registry.db"
            ).build().also { instance = it }
        }
    }
}
