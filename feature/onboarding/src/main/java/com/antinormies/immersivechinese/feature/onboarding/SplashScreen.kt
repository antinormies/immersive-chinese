package com.antinormies.immersivechinese.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antinormies.immersivechinese.core.designsystem.Green
import com.antinormies.immersivechinese.core.designsystem.Ink
import com.antinormies.immersivechinese.core.designsystem.InkSoft

@Composable
fun SplashScreen(onReady: (Boolean) -> Unit) {
    val viewModel: SplashViewModel = hiltViewModel()
    val onboarded by viewModel.isOnboarded.collectAsStateWithLifecycle(initialValue = null)
    LaunchedEffect(onboarded) {
        onboarded?.let { onReady(it) }
    }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(108.dp).clip(RoundedCornerShape(30.dp)).background(Green),
            contentAlignment = Alignment.Center,
        ) {
            Text("汉", fontSize = 58.sp, color = Color.White, style = MaterialTheme.typography.displayMedium)
        }
        Spacer(Modifier.height(18.dp))
        Text("Immersive Chinese", style = MaterialTheme.typography.displaySmall, color = Ink)
        Text("HSK 1 → HSK 5", style = MaterialTheme.typography.bodyLarge, color = InkSoft)
        Spacer(Modifier.height(28.dp))
        CircularProgressIndicator(color = Green, modifier = Modifier.size(28.dp))
    }
}
