package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.i18n.LocalAppStrings
import com.example.ui.components.WordmarkLogo
import com.example.ui.theme.BadgeGold
import com.example.ui.theme.CodeSunThemeTokens
import kotlinx.coroutines.launch

private data class OnboardingSlide(
    val kicker: String,
    val title: String,
    val description: String,
    val imageRes: Int? = null,
    val icon: ImageVector? = null,
    val accentColor: Color,
)

@Composable
fun OnboardingScreen(
    onFinishGuest: () -> Unit,
    onFinishSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    val scope = rememberCoroutineScope()

    val slides = listOf(
        OnboardingSlide(
            kicker = "ECOSYSTEM · 2025",
            title = "Excellence in\nEvery Line.",
            description = "Your unified companion for CodeSun software, AI automation, developer tools, cybersecurity, and open-source innovation.",
            imageRes = R.drawable.img_onboarding_ecosystem,
            accentColor = ext.emerald,
        ),
        OnboardingSlide(
            kicker = "PRODUCTS & APIS",
            title = "Built for Focus,\nReady to Scale.",
            description = "Explore SunGrad, SunBot, SunBeam, SunDit, Renamer, and upcoming CodeSun Cloud, CLI, and MCP services from one calm workspace.",
            imageRes = R.drawable.img_onboarding_tools,
            accentColor = ext.emerald,
        ),
        OnboardingSlide(
            kicker = "MEMBERSHIPS",
            title = "One Identity.\nEvery Tier.",
            description = "Sign in with your existing Appwrite account for CodeSun+, Premium+, Dev++, and verified SunStudent Pro access synced with the web.",
            icon = Icons.Rounded.WorkspacePremium,
            accentColor = BadgeGold,
        ),
        OnboardingSlide(
            kicker = "EDUCATION HUB",
            title = "Learn, Test,\nand Certify.",
            description = "Future-ready courses, MCQ assessments, results, and verified certificates built directly into the CodeSun ecosystem.",
            icon = Icons.Rounded.School,
            accentColor = ext.emerald,
        ),
    )

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val isLast = pagerState.currentPage == slides.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            WordmarkLogo(compact = true)
            TextButton(
                onClick = onFinishGuest,
                modifier = Modifier.testTag("onboarding_skip_button"),
            ) {
                Text(
                    strings.skip,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { page ->
            val slide = slides[page]
            Column(
                modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                if (slide.imageRes != null) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(slide.imageRes)
                    } else null
                    AsyncImage(
                        model = slide.imageRes,
                        contentDescription = slide.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(28.dp))
                            .border(1.dp, ext.borderSubtle, RoundedCornerShape(28.dp)),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.linearGradient(
                                    if (ext.isDark) {
                                        listOf(Color(0xFF131626), Color(0xFF0C0E18))
                                    } else {
                                        listOf(Color(0xFFFFFFFF), Color(0xFFDCE1E9))
                                    },
                                ),
                            )
                            .border(1.dp, ext.borderSubtle, RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(slide.accentColor.copy(alpha = 0.14f))
                                .border(1.dp, slide.accentColor.copy(alpha = 0.35f), RoundedCornerShape(26.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            slide.icon?.let {
                                Icon(
                                    imageVector = it,
                                    contentDescription = slide.title,
                                    tint = slide.accentColor,
                                    modifier = Modifier.size(44.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = slide.kicker,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.emerald,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = slide.title,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = slide.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Progression dots + actions
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(slides.size) { index ->
                val active = pagerState.currentPage == index
                val width by animateDpAsState(
                    targetValue = if (active) 28.dp else 8.dp,
                    animationSpec = spring(),
                    label = "dot_w_$index",
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(6.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(if (active) ext.emerald else ext.borderSubtle),
                )
            }
        }

        if (isLast) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onFinishSignIn,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_signin_button"),
                ) {
                    Text(strings.signIn, style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onFinishGuest,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("onboarding_guest_button"),
                ) {
                    Text(
                        strings.exploreAsGuest,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            Button(
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_next_button"),
            ) {
                Text(strings.next, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}
