package ru.vlasov.pddquiz.ui.signs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import ru.vlasov.pddquiz.data.repository.SignRepository
import ru.vlasov.pddquiz.domain.model.Sign
import ru.vlasov.pddquiz.domain.model.SignCategory

data class SignsUiState(
    val loading: Boolean = true,
    val query: String = "",
    val category: SignCategory? = null,
    val signs: List<Sign> = emptyList(),
    val total: Int = 0
)

class SignsViewModel(private val signRepository: SignRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    private val category = MutableStateFlow<SignCategory?>(null)

    val uiState: StateFlow<SignsUiState> = combine(
        signRepository.observeAll(),
        query,
        category
    ) { all, currentQuery, selectedCategory ->
        val trimmedQuery = currentQuery.trim()
        val filtered = all.filter { sign ->
            (selectedCategory == null || sign.category == selectedCategory) &&
                (trimmedQuery.isEmpty() || sign.name.contains(trimmedQuery, ignoreCase = true))
        }
        SignsUiState(
            loading = false,
            query = currentQuery,
            category = selectedCategory,
            signs = filtered,
            total = all.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SignsUiState()
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun setCategory(value: SignCategory?) {
        category.value = value
    }
}
