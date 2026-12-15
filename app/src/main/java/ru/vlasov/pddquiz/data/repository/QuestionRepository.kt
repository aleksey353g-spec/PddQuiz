package ru.vlasov.pddquiz.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.vlasov.pddquiz.data.local.dao.QuestionDao
import ru.vlasov.pddquiz.data.local.toDomain
import ru.vlasov.pddquiz.data.local.toEntity
import ru.vlasov.pddquiz.domain.model.Question

class QuestionRepository(private val dao: QuestionDao) {

    fun observeAll(): Flow<List<Question>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getAll(): List<Question> = dao.getAll().map { it.toDomain() }

    suspend fun getById(id: Long): Question? = dao.getById(id)?.toDomain()

    suspend fun insert(question: Question): Long = dao.insert(question.toEntity())

    suspend fun update(question: Question) = dao.update(question.toEntity())

    suspend fun delete(question: Question) = dao.delete(question.toEntity())
}
