package lk.ragec.womenshealth.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Videos : Screen("videos")
    data object Bookmarks : Screen("bookmarks")
    data object Profile : Screen("profile")
    data object ArticleDetail : Screen("article/{postId}") {
        fun createRoute(postId: Int) = "article/$postId"
    }
}
