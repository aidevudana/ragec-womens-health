package lk.ragec.womenshealth.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import lk.ragec.womenshealth.ui.ViewModelFactory
import lk.ragec.womenshealth.ui.components.ArticleCard

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenArticle: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        state.isLoading -> Box(Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        state.error != null -> Box(Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
            Text(state.error!!, style = MaterialTheme.typography.bodyMedium)
        }
        else -> LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            state.posts.firstOrNull()?.let { featured ->
                item {
                    ArticleCard(post = featured, featured = true, onClick = { onOpenArticle(featured.id) })
                }
            }
            items(state.posts.drop(1), key = { it.id }) { post ->
                ArticleCard(post = post, featured = false, onClick = { onOpenArticle(post.id) })
            }
        }
    }
}

@Composable
fun rememberHomeViewModel(articleRepository: lk.ragec.womenshealth.data.repository.ArticleRepository): HomeViewModel =
    viewModel(factory = ViewModelFactory { HomeViewModel(articleRepository) })
