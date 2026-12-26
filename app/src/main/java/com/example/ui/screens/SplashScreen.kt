package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.config.AppwriteConfig
import com.example.ui.components.CodeSunBouncingWordLoader
import com.example.ui.theme.CodeSunThemeTokens

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val ext = CodeSunThemeTokens.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        ext.backgroundAlt,
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            )
            .padding(24.dp),
    ) {
        CodeSunBouncingWordLoader(
            modifier = Modifier.align(Alignment.Center),
            fontSize = 30.sp,
            bounceHeight = 14.dp,
            letterSpacingDp = 7.dp,
            subtitle = AppwriteConfig.TAGLINE.uppercase(),
            showAccentBar = true,
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "FOUNDED ${AppwriteConfig.FOUNDED_YEAR} · ${AppwriteConfig.WEBSITE_URL.removePrefix("https://")}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textTertiary,
                letterSpacing = 1.sp,
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
