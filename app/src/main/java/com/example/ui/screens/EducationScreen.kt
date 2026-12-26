package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.ui.MainUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CodeSunThemeTokens

private enum class EducationSection(val label: String) {
    COURSES("Courses"),
    EXAMS("Exams"),
    CERTIFICATES("Certificates"),
}

@Composable
fun EducationScreen(
    state: MainUiState,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onOpenStudentProgram: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val ext = CodeSunThemeTokens.colors
    var section by remember { mutableStateOf(EducationSection.COURSES) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = 12.dp, bottom = 120.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                if (showBackButton) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                }
                Text(
                    text = strings.navEducation,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Courses, MCQ examinations, results, and verified certificates.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                ) {
                    EducationSection.entries.forEach { tab ->
                        val active = section == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(CircleShape)
                                .background(if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { section = tab },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Honest empty state — zero fabricated courses/exams/certificates
        item {
            val (icon, title, body) = when (section) {
                EducationSection.COURSES -> Triple(
                    Icons.Rounded.AutoStories,
                    strings.educationEmptyTitle,
                    strings.educationEmptyBody,
                )
                EducationSection.EXAMS -> Triple(
                    Icons.Rounded.Assignment,
                    "No Active Examinations",
                    "The MCQ examination engine is ready for live topics, instructions, timers, submissions, and grading once published in Appwrite.",
                )
                EducationSection.CERTIFICATES -> Triple(
                    Icons.Rounded.WorkspacePremium,
                    "No Certificates Issued",
                    "Completed assessments and verified CodeSun certificates will appear here automatically linked to your Appwrite account.",
                )
            }
            EmptyStateCard(
                icon = icon,
                title = title,
                body = body,
                actionLabel = "Explore SunStudent Pro",
                onAction = onOpenStudentProgram,
            )
        }

        // Future-ready Architecture Preview Cards
        item {
            Text(
                text = "Planned Assessment Architecture",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EduCapabilityRow(Icons.Rounded.School, "Structured Curriculum", "Guided modules & downloadable references", "READY")
                EduCapabilityRow(Icons.Rounded.Timer, "Timed MCQ Assessments", "Clear exam instructions, countdown & safe submission", "READY")
                EduCapabilityRow(Icons.Rounded.WorkspacePremium, "Verified Certificates", "Shareable credentials tied to CodeSun ID", "PLANNED")
            }
        }
    }
}

@Composable
private fun EduCapabilityRow(icon: ImageVector, title: String, subtitle: String, status: String) {
    val ext = CodeSunThemeTokens.colors
    EditorialCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ext.emeraldSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = ext.emerald, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(6.dp))
            StatusPill(status, ext.borderSubtle.copy(alpha = 0.35f), ext.textTertiary)
        }
    }
}
