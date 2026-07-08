package lk.ragec.womenshealth.ui.videos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import lk.ragec.womenshealth.data.model.VideoItem
import lk.ragec.womenshealth.data.repository.VideoRepository

data class VideosUiState(
    val isLoading: Boolean = true,
    val videos: List<VideoItem> = emptyList(),
    val error: String? = null
)

class VideosViewModel(private val repository: VideoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(VideosUiState())
    val uiState: StateFlow<VideosUiState> = _uiState

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching { repository.getRecentUploads() }
                .onSuccess { videos -> _uiState.value = VideosUiState(isLoading = false, videos = videos) }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Couldn't load videos right now."
                    )
                }
        }
    }
}
