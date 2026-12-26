package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CodeSunThemeTokens
import com.example.ui.theme.SpaceGroteskFontFamily

/**
 * Signature CodeSun typography-based loading animation.
 * Strictly replaces all circular spinners across the application.
 */
@Composable
fun CodeSunBouncingWordLoader(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 26.sp,
    bounceHeight: Dp = 10.dp,
    letterSpacingDp: Dp = 6.dp,
    subtitle: String? = null,
    showAccentBar: Boolean = true,
) {
    val letters = listOf("C", "O", "D", "E", " ", "S", "U", "N")
    val infiniteTransition = rememberInfiniteTransition(label = "codesun_bounce")
    val emerald = CodeSunThemeTokens.colors.emerald
    val primaryText = MaterialTheme.colorScheme.onBackground

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(letterSpacingDp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            letters.forEachIndexed { index, ch ->
                if (ch == " ") {
                    Spacer(modifier = Modifier.width(letterSpacingDp * 1.4f))
                } else {
                    val phaseDelay = index * 90
                    val yFraction by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 0f,
                        animationSpec = infiniteRepeatable(
                            animation = keyframes {
                                durationMillis = 1280
                                0f at 0 using FastOutSlowInEasing
                                0f at phaseDelay using FastOutSlowInEasing
                                -1f at phaseDelay + 190 using FastOutSlowInEasing
                                0.14f at phaseDelay + 380 using FastOutSlowInEasing
                                0f at phaseDelay + 500 using FastOutSlowInEasing
                                0f at 1280
                            },
                            repeatMode = RepeatMode.Restart,
                        ),
                        label = "letter_$index",
                    )

                    val alphaVal by infiniteTransition.animateFloat(
                        initialValue = 0.72f,
                        targetValue = 0.72f,
                        animationSpec = infiniteRepeatable(
                            animation = keyframes {
                                durationMillis = 1280
                                0.72f at 0
                                0.72f at phaseDelay
                                1f at phaseDelay + 190
                                0.72f at phaseDelay + 500
                                0.72f at 1280
                            },
                            repeatMode = RepeatMode.Restart,
                        ),
                        label = "alpha_$index",
                    )

                    val isAccent = index == 5 // Subtle emerald spark on "S" or neutral on rest
                    Text(
                        text = ch,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = fontSize,
                        color = if (isAccent) emerald else primaryText,
                        modifier = Modifier
                            .offset(y = bounceHeight * yFraction)
                            .alpha(alphaVal),
                    )
                }
            }
        }

        if (showAccentBar) {
            Spacer(modifier = Modifier.height(14.dp))
            val shimmerShift by infiniteTransition.animateFloat(
                initialValue = -1f,
                targetValue = 1.6f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1350, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "accent_sweep",
            )
            val trackColor = CodeSunThemeTokens.colors.borderSubtle
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(trackColor),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color.Transparent, emerald, Color.Transparent),
                                start = Offset(shimmerShift * 200f - 80f, 0f),
                                end = Offset(shimmerShift * 200f + 80f, 0f),
                            ),
                        ),
                )
            }
        }

        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.2.sp,
            )
        }
    }
}

/**
 * Compact inline bouncing letter/dot pulse for buttons and inline async states.
 * Never uses circular spinners.
 */
@Composable
fun CodeSunInlinePulse(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onPrimary,
    dotSize: Dp = 5.dp,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "inline_pulse")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { idx ->
            val y by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = 900
                        0f at idx * 140
                        -1f at idx * 140 + 180
                        0f at idx * 140 + 360
                        0f at 900
                    },
                    repeatMode = RepeatMode.Restart,
                ),
                label = "dot_$idx",
            )
            Box(
                modifier = Modifier
                    .offset(y = 4.dp * y)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun CodeSunSkeletonBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_x",
    )
    val base = CodeSunThemeTokens.colors.shimmerBase
    val highlight = CodeSunThemeTokens.colors.shimmerHighlight
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(base, highlight, base),
                    start = Offset(shift - 300f, 0f),
                    end = Offset(shift + 300f, 180f),
                ),
            ),
    )
}

@Composable
fun CodeSunSkeletonCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CodeSunSkeletonBox(modifier = Modifier.size(42.dp), cornerRadius = 12.dp)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CodeSunSkeletonBox(modifier = Modifier.width(140.dp).height(14.dp), cornerRadius = 6.dp)
                CodeSunSkeletonBox(modifier = Modifier.width(96.dp).height(11.dp), cornerRadius = 5.dp)
            }
        }
        CodeSunSkeletonBox(modifier = Modifier.fillMaxWidth().height(12.dp), cornerRadius = 6.dp)
        CodeSunSkeletonBox(modifier = Modifier.fillMaxWidth(0.72f).height(12.dp), cornerRadius = 6.dp)
    }
}
