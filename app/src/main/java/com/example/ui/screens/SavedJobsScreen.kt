package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.JobAlertEntity
import com.example.ui.JobAlertsUiState
import com.example.ui.SavedSubTab
import com.example.ui.components.JobAlertCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedJobsScreen(
    uiState: JobAlertsUiState,
    onSubTabSelected: (SavedSubTab) -> Unit,
    onJobClick: (JobAlertEntity) -> Unit,
    onBookmarkClick: (JobAlertEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeList = when (uiState.savedSubTab) {
        SavedSubTab.BOOKMARKED -> uiState.bookmarkedJobs
        SavedSubTab.APPLIED -> uiState.appliedJobs
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.nav_saved),
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = uiState.savedSubTab == SavedSubTab.BOOKMARKED,
                    onClick = { onSubTabSelected(SavedSubTab.BOOKMARKED) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("saved_subtab_bookmarks")
                ) {
                    Text(
                        text = "${stringResource(R.string.saved_tab_bookmarks)} (${uiState.bookmarkedJobs.size})",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                SegmentedButton(
                    selected = uiState.savedSubTab == SavedSubTab.APPLIED,
                    onClick = { onSubTabSelected(SavedSubTab.APPLIED) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("saved_subtab_applied")
                ) {
                    Text(
                        text = "${stringResource(R.string.saved_tab_applied)} (${uiState.appliedJobs.size})",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        if (activeList.isEmpty()) {
            EmptySavedState(
                title = if (uiState.savedSubTab == SavedSubTab.BOOKMARKED) {
                    stringResource(R.string.empty_saved_title)
                } else {
                    stringResource(R.string.empty_applied_title)
                },
                subtitle = if (uiState.savedSubTab == SavedSubTab.BOOKMARKED) {
                    stringResource(R.string.empty_saved_subtitle)
                } else {
                    stringResource(R.string.empty_applied_subtitle)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(activeList, key = { it.id }) { job ->
                    JobAlertCard(
                        job = job,
                        showEnglishSubtitle = uiState.preferences.showEnglishSubtitles,
                        showDeadlineHighlight = uiState.preferences.deadlineReminderEnabled,
                        onClick = { onJobClick(job) },
                        onBookmarkClick = { onBookmarkClick(job) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptySavedState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_bookmarks)
    } else {
        null
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = R.drawable.img_empty_bookmarks,
                contentDescription = title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .widthIn(max = 220.dp)
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}
