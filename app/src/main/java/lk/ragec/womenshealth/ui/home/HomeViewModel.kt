package lk.ragec.womenshealth.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import lk.ragec.womenshealth.data.model.WpPost
import lk.ragec.womenshealth.data.repository.ArticleRepository

data class HomeUiState(
    val isLoading: Boolean = true,
    val posts: List<WpPost> = emptyList(),
    val error: String? = null
)

class HomeViewModel(private val repository: ArticleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching { repository.getPosts() }
                .onSuccess { posts -> _uiState.value = HomeUiState(isLoading = false, posts = posts) }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Couldn't load articles. Check your connection."
                    )
                }
        }
    }
}
