package ru.vlasov.pddquiz.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val role: String,
    val createdAt: Long
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val imageName: String?,
    val difficulty: Int
)

@Entity(tableName = "signs")
data class SignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val description: String,
    val imageName: String
)

@Entity(
    tableName = "results",
    indices = [Index(value = ["userId"])]
)
data class ResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val category: String?,
    val total: Int,
    val correct: Int,
    val percent: Int,
    val passed: Boolean,
    val durationSec: Long,
    val createdAt: Long
)

@Entity(
    tableName = "answers",
    indices = [Index(value = ["resultId"])],
    foreignKeys = [
        ForeignKey(
            entity = ResultEntity::class,
            parentColumns = ["id"],
            childColumns = ["resultId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class AnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val resultId: Long,
    val questionId: Long,
    val questionText: String,
    val category: String,
    val imageName: String?,
    val options: List<String>,
    val selectedIndex: Int,
    val correctIndex: Int,
    val explanation: String
)
