package ru.vlasov.pddquiz.data.local

import ru.vlasov.pddquiz.data.local.entity.AnswerEntity
import ru.vlasov.pddquiz.data.local.entity.QuestionEntity
import ru.vlasov.pddquiz.data.local.entity.ResultEntity
import ru.vlasov.pddquiz.data.local.entity.SignEntity
import ru.vlasov.pddquiz.data.local.entity.UserEntity
import ru.vlasov.pddquiz.domain.model.AnswerRecord
import ru.vlasov.pddquiz.domain.model.Question
import ru.vlasov.pddquiz.domain.model.QuestionCategory
import ru.vlasov.pddquiz.domain.model.Sign
import ru.vlasov.pddquiz.domain.model.SignCategory
import ru.vlasov.pddquiz.domain.model.TestResult
import ru.vlasov.pddquiz.domain.model.User
import ru.vlasov.pddquiz.domain.model.UserRole

fun UserEntity.toDomain() = User(
    id = id,
    name = name,
    email = email,
    role = runCatching { UserRole.valueOf(role) }.getOrDefault(UserRole.USER),
    createdAt = createdAt
)

fun QuestionEntity.toDomain() = Question(
    id = id,
    category = QuestionCategory.fromNameOrNull(category) ?: QuestionCategory.SIGNS,
    text = text,
    options = options,
    correctIndex = correctIndex,
    explanation = explanation,
    imageName = imageName,
    difficulty = difficulty
)

fun Question.toEntity() = QuestionEntity(
    id = id,
    category = category.name,
    text = text,
    options = options,
    correctIndex = correctIndex,
    explanation = explanation,
    imageName = imageName,
    difficulty = difficulty
)

fun SignEntity.toDomain() = Sign(
    id = id,
    name = name,
    category = SignCategory.fromNameOrNull(category) ?: SignCategory.INFO,
    description = description,
    imageName = imageName
)

fun ResultEntity.toDomain() = TestResult(
    id = id,
    userId = userId,
    category = category?.let { QuestionCategory.fromNameOrNull(it) },
    total = total,
    correct = correct,
    percent = percent,
    passed = passed,
    durationSec = durationSec,
    createdAt = createdAt
)

fun AnswerEntity.toDomain() = AnswerRecord(
    questionId = questionId,
    questionText = questionText,
    category = QuestionCategory.fromNameOrNull(category) ?: QuestionCategory.SIGNS,
    imageName = imageName,
    options = options,
    selectedIndex = selectedIndex,
    correctIndex = correctIndex,
    explanation = explanation
)

fun AnswerRecord.toEntity() = AnswerEntity(
    resultId = 0,
    questionId = questionId,
    questionText = questionText,
    category = category.name,
    imageName = imageName,
    options = options,
    selectedIndex = selectedIndex,
    correctIndex = correctIndex,
    explanation = explanation
)
