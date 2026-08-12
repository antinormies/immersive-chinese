package com.antinormies.immersivechinese.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.antinormies.immersivechinese.MainViewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.antinormies.immersivechinese.core.designsystem.Green
import com.antinormies.immersivechinese.core.designsystem.InkSoft
import com.antinormies.immersivechinese.feature.onboarding.SplashScreen
import com.antinormies.immersivechinese.feature.profile.ProfileScreen
import com.antinormies.immersivechinese.feature.review.ReviewScreen
import com.antinormies.immersivechinese.feature.stories.ConversationPracticeScreen
import com.antinormies.immersivechinese.feature.stories.StoriesScreen
import com.antinormies.immersivechinese.feature.stories.StoryReaderScreen
import com.antinormies.immersivechinese.feature.videos.VideoCatalog
import com.antinormies.immersivechinese.feature.videos.VideoPlayerScreen
import com.antinormies.immersivechinese.feature.videos.VideoReviewScreen
import kotlinx.serialization.Serializable

@Serializable object SplashRoute
@Serializable object MainRoute
@Serializable data class StoryRoute(val storyId: String)
@Serializable data class ConversationRoute(val conversationId: String)
@Serializable data class VideoRoute(val videoId: String)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = SplashRoute) {
        composable<SplashRoute> {
            SplashScreen(onReady = {
                navController.navigate(MainRoute) {
                    popUpTo<SplashRoute> { inclusive = true }
                }
            })
        }
        composable<MainRoute> {
            MainScaffold(navController)
        }
        composable<StoryRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<StoryRoute>()
            StoryReaderScreen(route.storyId, onExit = { navController.popBackStack() })
        }
        composable<ConversationRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ConversationRoute>()
            ConversationPracticeScreen(route.conversationId, onExit = { navController.popBackStack() })
        }
        composable<VideoRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<VideoRoute>()
            val video = VideoCatalog.byId(route.videoId)
            if (video != null) {
                VideoPlayerScreen(video, onExit = { navController.popBackStack() })
            }
        }
    }
}

private data class TabItem(val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem("Videos", Icons.Rounded.PlayCircle),
    TabItem("Stories", Icons.Rounded.AutoStories),
    TabItem("Review", Icons.Rounded.History),
    TabItem("Profile", Icons.Rounded.Person),
)

@Composable
private fun MainScaffold(navController: NavHostController) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val mainViewModel: MainViewModel = hiltViewModel()
    LaunchedEffect(Unit) { mainViewModel.refresh() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = {
                            Icon(
                                tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected == index) Green else InkSoft,
                            )
                        },
                        label = {
                            Text(
                                tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected == index) Green else InkSoft,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Green.copy(alpha = 0.15f),
                            selectedIconColor = Green,
                            selectedTextColor = Green,
                            unselectedIconColor = InkSoft,
                            unselectedTextColor = InkSoft,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (selected) {
                0 -> VideoReviewScreen(
                    onOpenVideo = { navController.navigate(VideoRoute(it.youtubeId)) },
                )
                1 -> StoriesScreen(
                    onOpenStory = { navController.navigate(StoryRoute(it)) },
                    onOpenConversation = { navController.navigate(ConversationRoute(it)) },
                )
                2 -> ReviewScreen(onExit = { selected = 0 })
                3 -> ProfileScreen()
            }
        }
    }
}
