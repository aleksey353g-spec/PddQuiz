package ru.vlasov.pddquiz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import ru.vlasov.pddquiz.data.local.entity.AnswerEntity
import ru.vlasov.pddquiz.data.local.entity.ResultEntity

@Dao
abstract class ResultDao {

    @Query("SELECT * FROM results WHERE userId = :userId ORDER BY createdAt DESC")
    abstract fun observeByUser(userId: Long): Flow<List<ResultEntity>>

    @Query("SELECT * FROM results WHERE id = :id LIMIT 1")
    abstract suspend fun getById(id: Long): ResultEntity?

    @Query("SELECT * FROM answers WHERE resultId = :resultId ORDER BY id ASC")
    abstract suspend fun getAnswers(resultId: Long): List<AnswerEntity>

    @Insert
    abstract suspend fun insertResult(result: ResultEntity): Long

    @Insert
    abstract suspend fun insertAnswers(answers: List<AnswerEntity>)

    /**
     * Атомарно сохраняет попытку и все ответы. Если вставка ответов не удалась,
     * транзакция откатывается целиком.
     */
    @Transaction
    open suspend fun saveResult(result: ResultEntity, answers: List<AnswerEntity>): Long {
        val resultId = insertResult(result)
        insertAnswers(answers.map { it.copy(resultId = resultId) })
        return resultId
    }
}
