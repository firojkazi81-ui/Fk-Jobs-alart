package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.JobAlertEntity
import com.example.data.JobCategory
import com.example.ui.theme.CatBanking
import com.example.ui.theme.CatBankingBg
import com.example.ui.theme.CatEducation
import com.example.ui.theme.CatEducationBg
import com.example.ui.theme.CatGovt
import com.example.ui.theme.CatGovtBg
import com.example.ui.theme.CatPolice
import com.example.ui.theme.CatPoliceBg
import com.example.ui.theme.CatRailway
import com.example.ui.theme.CatRailwayBg
import com.example.ui.theme.CatTech
import com.example.ui.theme.CatTechBg
import com.example.ui.theme.DisplayLatinFontFamily

data class CategoryVisual(
    val icon: ImageVector,
    val tint: Color,
    val container: Color
)

@Composable
fun categoryVisual(category: JobCategory): CategoryVisual {
    val isDark = isSystemInDarkTheme()
    return when (category) {
        JobCategory.GOVT -> CategoryVisual(
            icon = Icons.Rounded.AccountBalance,
            tint = if (isDark) Color(0xFF9FA8DA) else CatGovt,
            container = if (isDark) Color(0xFF1F275C) else CatGovtBg
        )
        JobCategory.BANKING -> CategoryVisual(
            icon = Icons.Outlined.AccountBalance,
            tint = if (isDark) Color(0xFF7DD3FC) else CatBanking,
            container = if (isDark) Color(0xFF0C3B59) else CatBankingBg
        )
        JobCategory.RAILWAY -> CategoryVisual(
            icon = Icons.Outlined.Train,
            tint = if (isDark) Color(0xFFFCD34D) else CatRailway,
            container = if (isDark) Color(0xFF4A2C0A) else CatRailwayBg
        )
        JobCategory.POLICE -> CategoryVisual(
            icon = Icons.Outlined.Shield,
            tint = if (isDark) Color(0xFFFCA5A5) else CatPolice,
            container = if (isDark) Color(0xFF4D1A1A) else CatPoliceBg
        )
        JobCategory.TECH -> CategoryVisual(
            icon = Icons.Outlined.Computer,
            tint = if (isDark) Color(0xFF5EEAD4) else CatTech,
            container = if (isDark) Color(0xFF0E3F3B) else CatTechBg
        )
        JobCategory.EDUCATION -> CategoryVisual(
            icon = Icons.Outlined.School,
            tint = if (isDark) Color(0xFFC4B5FD) else CatEducation,
            container = if (isDark) Color(0xFF311B69) else CatEducationBg
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobAlertCard(
    job: JobAlertEntity,
    showEnglishSubtitle: Boolean,
    showDeadlineHighlight: Boolean,
    onClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = categoryVisual(job.category)
    val isUrgent = showDeadlineHighlight && job.isClosingSoon && !job.isApplied
    val cardBorderColor by animateColorAsState(
        targetValue = when {
            isUrgent -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            job.isApplied -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "job_card_border"
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("job_card_${job.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(if (isUrgent) 1.25.dp else 1.dp, cardBorderColor)
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 14.dp)) {
            // Header row: Category badge + Status pills + Bookmark button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(visual.container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = job.category.labelMr,
                        tint = visual.tint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = job.category.labelMr,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = visual.tint
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (job.isNew) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary)
                            )
                        }
                        if (job.isCustom) {
                            SmallStatusBadge(
                                label = stringResource(R.string.badge_custom),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Text(
                        text = job.organization,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Unsized IconButton guarantees 48x48dp touch target
                IconButton(
                    onClick = onBookmarkClick,
                    modifier = Modifier.testTag("bookmark_button_${job.id}")
                ) {
                    Icon(
                        imageVector = if (job.isBookmarked) {
                            Icons.Rounded.Bookmark
                        } else {
                            Icons.Outlined.BookmarkBorder
                        },
                        contentDescription = stringResource(R.string.detail_bookmark_desc),
                        tint = if (job.isBookmarked) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Job Title (Marathi + optional English subtitle)
            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(
                    text = job.titleMr,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (job.isNew) FontWeight.Bold else FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (showEnglishSubtitle && job.titleEn.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = job.titleEn,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = DisplayLatinFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Key metadata pills
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetaInfoPill(
                        icon = Icons.Outlined.PeopleOutline,
                        text = job.vacancies
                    )
                    MetaInfoPill(
                        icon = Icons.Outlined.WorkOutline,
                        text = job.qualification
                    )
                    MetaInfoPill(
                        icon = Icons.Outlined.LocationOn,
                        text = job.location
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Footer: Last date + Status badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = stringResource(R.string.label_last_date),
                            tint = if (isUrgent) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "अंतिम तारीख: ${job.lastDateLabel}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isUrgent) FontWeight.Bold else FontWeight.Medium,
                                color = if (isUrgent) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        )
                    }

                    when {
                        job.isApplied -> {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.badge_applied),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                        isUrgent -> {
                            SmallStatusBadge(
                                label = stringResource(R.string.badge_urgent),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        job.isNew -> {
                            SmallStatusBadge(
                                label = stringResource(R.string.badge_new),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetaInfoPill(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SmallStatusBadge(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}
