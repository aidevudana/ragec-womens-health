package lk.ragec.womenshealth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import lk.ragec.womenshealth.ui.article.ArticleDetailScreen
import lk.ragec.womenshealth.ui.article.rememberArticleDetailViewModel
import lk.ragec.womenshealth.ui.bookmarks.BookmarksScreen
import lk.ragec.womenshealth.ui.home.HomeScreen
import lk.ragec.womenshealth.ui.home.rememberHomeViewModel
import lk.ragec.womenshealth.ui.navigation.Screen
import lk.ragec.womenshealth.ui.profile.ProfileScreen
import lk.ragec.womenshealth.ui.theme.RagecTheme
import lk.ragec.womenshealth.ui.videos.VideosScreen
import lk.ragec.womenshealth.ui.videos.rememberVideosViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as RagecApplication

        setContent {
            RagecTheme {
                RagecApp(app)
            }
        }
    }
}

private data class BottomNavEntry(val screen: Screen, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
private fun RagecApp(app: RagecApplication) {
    val navController = rememberNavController()
    val bottomItems = listOf(
        BottomNavEntry(Screen.Home, "Home", Icons.Filled.Home),
        BottomNavEntry(Screen.Videos, "Videos", Icons.Filled.PlayCircle),
        BottomNavEntry(Screen.Bookmarks, "Saved", Icons.Filled.Bookmark),
        BottomNavEntry(Screen.Profile, "Profile", Icons.Filled.Person)
    )

    Scaffold(
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination
            // Article detail is pushed on top of the graph, so hide the bar there.
            val showBar = bottomItems.any { it.screen.route == currentDestination?.route }
            if (showBar) {
                NavigationBar {
                    bottomItems.forEach { entry ->
                        val selected = currentDestination?.hierarchy?.any { it.route == entry.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(entry.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(entry.icon, contentDescription = entry.label) },
                            label = { Text(entry.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) {
                val vm = rememberHomeViewModel(app.articleRepository)
                HomeScreen(vm) { postId ->
                    navController.navigate(Screen.ArticleDetail.createRoute(postId))
                }
            }
            composable(Screen.Videos.route) {
                VideosScreen(rememberVideosViewModel(app.videoRepository))
            }
            composable(Screen.Bookmarks.route) {
                BookmarksScreen(app.articleRepository.observeBookmarks()) { postId ->
                    navController.navigate(Screen.ArticleDetail.createRoute(postId))
                }
            }
            composable(Screen.Profile.route) {
                ProfileScreen()
            }
            composable(
                route = Screen.ArticleDetail.route,
                arguments = listOf(navArgument("postId") { type = androidx.navigation.NavType.IntType })
            ) { backStackEntry ->
                val postId = backStackEntry.arguments?.getInt("postId") ?: return@composable
                val vm = rememberArticleDetailViewModel(postId, app.articleRepository)
                ArticleDetailScreen(vm) { navController.popBackStack() }
            }
        }
    }
}
