package ru.vlasov.pddquiz.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.vlasov.pddquiz.data.local.dao.SignDao
import ru.vlasov.pddquiz.data.local.toDomain
import ru.vlasov.pddquiz.domain.model.Sign

class SignRepository(private val dao: SignDao) {

    fun observeAll(): Flow<List<Sign>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getAll(): List<Sign> = dao.getAll().map { it.toDomain() }

    suspend fun getById(id: Long): Sign? = dao.getById(id)?.toDomain()
}
