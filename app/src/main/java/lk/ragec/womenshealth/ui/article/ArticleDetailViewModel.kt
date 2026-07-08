package lk.ragec.womenshealth.ui.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import lk.ragec.womenshealth.data.model.WpPost
import lk.ragec.womenshealth.data.repository.ArticleRepository

data class ArticleDetailUiState(
    val isLoading: Boolean = true,
    val post: WpPost? = null,
    val error: String? = null
)

class ArticleDetailViewModel(
    private val postId: Int,
    private val repository: ArticleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArticleDetailUiState())
    val uiState: StateFlow<ArticleDetailUiState> = _uiState

    val isBookmarked: StateFlow<Boolean> = repository.isBookmarked(postId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        viewModelScope.launch {
            runCatching { repository.getPost(postId) }
                .onSuccess { post -> _uiState.value = ArticleDetailUiState(isLoading = false, post = post) }
                .onFailure { e ->
                    _uiState.value = ArticleDetailUiState(
                        isLoading = false,
                        error = e.message ?: "Couldn't load this article."
                    )
                }
        }
    }

    fun toggleBookmark() {
        val post = _uiState.value.post ?: return
        viewModelScope.launch {
            repository.toggleBookmark(post, isBookmarked.value)
        }
    }
}
