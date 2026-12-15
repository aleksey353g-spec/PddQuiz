package ru.vlasov.pddquiz

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.vlasov.pddquiz.data.local.AppDatabase
import ru.vlasov.pddquiz.data.local.entity.AnswerEntity
import ru.vlasov.pddquiz.data.local.entity.QuestionEntity
import ru.vlasov.pddquiz.data.local.entity.ResultEntity

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun questionIsStoredAndRead() = runBlocking {
        val id = database.questionDao().insert(
            QuestionEntity(
                category = "SIGNS",
                text = "Вопрос",
                options = listOf("A", "B", "C", "D"),
                correctIndex = 1,
                explanation = "Пояснение",
                imageName = null,
                difficulty = 2
            )
        )
        val loaded = database.questionDao().getById(id)
        assertNotNull(loaded)
        assertEquals(listOf("A", "B", "C", "D"), loaded?.options)
        assertEquals(1, loaded?.correctIndex)
    }

    @Test
    fun resultIsSavedTogetherWithAnswers() = runBlocking {
        val resultId = database.resultDao().saveResult(
            ResultEntity(
                userId = 1L,
                category = "SIGNS",
                total = 1,
                correct = 1,
                percent = 100,
                passed = true,
                durationSec = 42,
                createdAt = 1000L
            ),
            listOf(
                AnswerEntity(
                    resultId = 0L,
                    questionId = 1L,
                    questionText = "Вопрос",
                    category = "SIGNS",
                    imageName = null,
                    options = listOf("A", "B", "C", "D"),
                    selectedIndex = 1,
                    correctIndex = 1,
                    explanation = "Пояснение"
                )
            )
        )
        val result = database.resultDao().getById(resultId)
        assertNotNull(result)
        assertEquals(100, result?.percent)

        val answers = database.resultDao().getAnswers(resultId)
        assertEquals(1, answers.size)
        assertEquals(resultId, answers.first().resultId)
    }
}
