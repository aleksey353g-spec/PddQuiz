package ru.vlasov.pddquiz.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.vlasov.pddquiz.data.local.dao.ResultDao
import ru.vlasov.pddquiz.data.local.entity.ResultEntity
import ru.vlasov.pddquiz.data.local.toDomain
import ru.vlasov.pddquiz.data.local.toEntity
import ru.vlasov.pddquiz.domain.model.TestResult
import ru.vlasov.pddquiz.domain.model.TestResultDetail
import ru.vlasov.pddquiz.domain.model.TestSummary

class ResultRepository(private val dao: ResultDao) {

    fun observeHistory(userId: Long): Flow<List<TestResult>> =
        dao.observeByUser(userId).map { list -> list.map { it.toDomain() } }

    suspend fun save(userId: Long, summary: TestSummary): Long {
        val result = ResultEntity(
            userId = userId,
            category = summary.category?.name,
            total = summary.total,
            correct = summary.correct,
            percent = summary.percent,
            passed = summary.passed,
            durationSec = summary.durationSec,
            createdAt = System.currentTimeMillis()
        )
        val answers = summary.answers.map { it.toEntity() }
        return dao.saveResult(result, answers)
    }

    suspend fun getDetail(resultId: Long): TestResultDetail? {
        val result = dao.getById(resultId) ?: return null
        val answers = dao.getAnswers(resultId).map { it.toDomain() }
        return TestResultDetail(result = result.toDomain(), answers = answers)
    }
}
