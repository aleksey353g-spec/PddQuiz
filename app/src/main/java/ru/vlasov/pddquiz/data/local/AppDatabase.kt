package ru.vlasov.pddquiz.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ru.vlasov.pddquiz.data.local.dao.QuestionDao
import ru.vlasov.pddquiz.data.local.dao.ResultDao
import ru.vlasov.pddquiz.data.local.dao.SignDao
import ru.vlasov.pddquiz.data.local.dao.UserDao
import ru.vlasov.pddquiz.data.local.entity.AnswerEntity
import ru.vlasov.pddquiz.data.local.entity.QuestionEntity
import ru.vlasov.pddquiz.data.local.entity.ResultEntity
import ru.vlasov.pddquiz.data.local.entity.SignEntity
import ru.vlasov.pddquiz.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        QuestionEntity::class,
        SignEntity::class,
        ResultEntity::class,
        AnswerEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun questionDao(): QuestionDao
    abstract fun signDao(): SignDao
    abstract fun resultDao(): ResultDao

    companion object {
        const val NAME = "pdd_quiz.db"
    }
}
