package com.antinormies.immersivechinese.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.antinormies.immersivechinese.ui.screen.home.HomeScreen
import com.antinormies.immersivechinese.ui.screen.lesson.LessonScreen
import com.antinormies.immersivechinese.ui.screen.onboarding.OnboardingScreen
import com.antinormies.immersivechinese.ui.screen.profile.ProfileScreen
import com.antinormies.immersivechinese.ui.screen.review.ReviewScreen
import com.antinormies.immersivechinese.ui.screen.splash.SplashScreen
import com.antinormies.immersivechinese.ui.screen.stories.ConversationPracticeScreen
import com.antinormies.immersivechinese.ui.screen.stories.StoriesScreen
import com.antinormies.immersivechinese.ui.screen.stories.StoryReaderScreen
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.InkSoft

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onReady = { onboarded ->
                navController.navigate(if (onboarded) "main" else "onboarding") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("onboarding") {
            OnboardingScreen(
                onDone = {
                    navController.navigate("main") { popUpTo("onboarding") { inclusive = true } }
                },
            )
        }
        composable("main") {
            MainScaffold(navController)
        }
        composable(
            "lesson/{level}/{index}",
            arguments = listOf(
                navArgument("level") { type = NavType.IntType },
                navArgument("index") { type = NavType.IntType },
            ),
        ) {
            LessonScreen(onExit = { navController.popBackStack() })
        }
        composable("story/{storyId}") {
            StoryReaderScreen(onExit = { navController.popBackStack() })
        }
        composable("conversation/{conversationId}") {
            ConversationPracticeScreen(onExit = { navController.popBackStack() })
        }
    }
}

private data class TabItem(val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem("Learn", Icons.Rounded.School),
    TabItem("Stories", Icons.Rounded.AutoStories),
    TabItem("Review", Icons.Rounded.History),
    TabItem("Profile", Icons.Rounded.Person),
)

@Composable
private fun MainScaffold(navController: NavHostController) {
    var selected by rememberSaveable { mutableIntStateOf(0) }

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
                0 -> HomeScreen(
                    onLessonClick = { level, index -> navController.navigate("lesson/$level/$index") },
                    onOpenReview = { selected = 2 },
                )
                1 -> StoriesScreen(
                    onOpenStory = { navController.navigate("story/$it") },
                    onOpenConversation = { navController.navigate("conversation/$it") },
                )
                2 -> ReviewScreen(onExit = { selected = 0 })
                3 -> ProfileScreen()
            }
        }
    }
}
