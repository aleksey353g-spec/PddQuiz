package ru.vlasov.pddquiz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import ru.vlasov.pddquiz.data.local.entity.SignEntity

@Dao
interface SignDao {

    @Query("SELECT * FROM signs ORDER BY id ASC")
    fun observeAll(): Flow<List<SignEntity>>

    @Query("SELECT * FROM signs ORDER BY id ASC")
    suspend fun getAll(): List<SignEntity>

    @Query("SELECT * FROM signs WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SignEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(signs: List<SignEntity>)

    @Query("SELECT COUNT(*) FROM signs")
    suspend fun count(): Int
}
