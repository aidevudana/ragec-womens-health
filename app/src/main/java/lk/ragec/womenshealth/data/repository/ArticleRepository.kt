package lk.ragec.womenshealth.data.repository

import kotlinx.coroutines.flow.Flow
import lk.ragec.womenshealth.data.local.BookmarkDao
import lk.ragec.womenshealth.data.local.BookmarkEntity
import lk.ragec.womenshealth.data.model.WpCategory
import lk.ragec.womenshealth.data.model.WpPost
import lk.ragec.womenshealth.data.remote.WordPressApi

class ArticleRepository(
    private val api: WordPressApi,
    private val bookmarkDao: BookmarkDao
) {
    suspend fun getPosts(page: Int = 1, categoryId: Int? = null, search: String? = null): List<WpPost> =
        api.getPosts(page = page, categoryId = categoryId, search = search)

    suspend fun getPost(id: Int): WpPost = api.getPost(id)

    suspend fun getCategories(): List<WpCategory> = api.getCategories()

    fun observeBookmarks(): Flow<List<BookmarkEntity>> = bookmarkDao.observeAll()

    fun isBookmarked(postId: Int): Flow<Boolean> = bookmarkDao.isBookmarked(postId)

    suspend fun toggleBookmark(post: WpPost, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            bookmarkDao.deleteById(post.id)
        } else {
            bookmarkDao.insert(
                BookmarkEntity(
                    postId = post.id,
                    title = post.titlePlain,
                    excerpt = post.excerptPlain,
                    imageUrl = post.featuredImageUrl,
                    authorName = post.authorName,
                    readTimeMinutes = post.readTimeMinutes,
                    savedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }
}
