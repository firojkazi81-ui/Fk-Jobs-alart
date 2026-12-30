package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.JobAlertsViewModel
import com.example.ui.screens.AddAlertBottomSheet
import com.example.ui.screens.AlertsSettingsScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.JobDetailScreen
import com.example.ui.screens.SavedJobsScreen
import com.example.ui.theme.JobAlertsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JobAlertsTheme {
                JobAlertsApp()
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val appNavItems = listOf(
    NavItem(
        tab = AppTab.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Work,
        unselectedIcon = Icons.Outlined.WorkOutline,
        testTag = "nav_home"
    ),
    NavItem(
        tab = AppTab.SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_saved"
    ),
    NavItem(
        tab = AppTab.ALERTS,
        labelRes = R.string.nav_alerts,
        selectedIcon = Icons.Rounded.Notifications,
        unselectedIcon = Icons.Outlined.Notifications,
        testTag = "nav_alerts"
    )
)

@Composable
fun JobAlertsApp(
    viewModel: JobAlertsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage
        if (message != null) {
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.consumeStatusMessage()
        }
    }

    val selectedJob = uiState.selectedJob

    AnimatedContent(
        targetState = selectedJob,
        transitionSpec = {
            if (targetState != null && initialState == null) {
                (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220))) togetherWith
                    fadeOut(tween(180))
            } else if (targetState == null && initialState != null) {
                fadeIn(tween(180)) togetherWith
                    (slideOutHorizontally(tween(240)) { it / 4 } + fadeOut(tween(180)))
            } else {
                fadeIn(tween(160)) togetherWith fadeOut(tween(160))
            }
        },
        label = "detail_screen_transition"
    ) { detailJob ->
        if (detailJob != null) {
            JobDetailScreen(
                job = detailJob,
                onBack = viewModel::closeJobDetail,
                onToggleBookmark = { viewModel.toggleBookmark(detailJob) },
                onToggleApplied = { viewModel.toggleApplied(detailJob) },
                onDelete = { viewModel.deleteJob(detailJob) }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    floatingActionButton = {
                        if (uiState.currentTab != AppTab.ALERTS) {
                            FloatingActionButton(
                                onClick = { viewModel.showAddSheet(true) },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("add_alert_fab")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.add_alert_fab_desc)
                                )
                            }
                        }
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp
                            ) {
                                appNavItems.forEach { item ->
                                    val selected = uiState.currentTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        modifier = Modifier.testTag(item.testTag),
                                        icon = {
                                            NavIconWithBadge(
                                                item = item,
                                                selected = selected,
                                                savedCount = uiState.bookmarkedJobs.size,
                                                unreadCount = uiState.unreadCount
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(item.labelRes),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                Spacer(modifier = Modifier.weight(0.2f))
                                appNavItems.forEach { item ->
                                    val selected = uiState.currentTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        modifier = Modifier.testTag(item.testTag),
                                        icon = {
                                            NavIconWithBadge(
                                                item = item,
                                                selected = selected,
                                                savedCount = uiState.bookmarkedJobs.size,
                                                unreadCount = uiState.unreadCount
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(item.labelRes),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 720.dp)
                                    .fillMaxSize()
                            ) {
                                AnimatedContent(
                                    targetState = uiState.currentTab,
                                    transitionSpec = {
                                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                                    },
                                    label = "tab_content_transition"
                                ) { tab ->
                                    when (tab) {
                                        AppTab.HOME -> HomeFeedScreen(
                                            uiState = uiState,
                                            onSearchToggle = viewModel::toggleSearchActive,
                                            onSearchQueryChanged = viewModel::onSearchQueryChanged,
                                            onCategorySelected = viewModel::selectCategory,
                                            onRefresh = viewModel::refreshFeed,
                                            onJobClick = viewModel::openJobDetail,
                                            onBookmarkClick = viewModel::toggleBookmark
                                        )
                                        AppTab.SAVED -> SavedJobsScreen(
                                            uiState = uiState,
                                            onSubTabSelected = viewModel::selectSavedSubTab,
                                            onJobClick = viewModel::openJobDetail,
                                            onBookmarkClick = viewModel::toggleBookmark
                                        )
                                        AppTab.ALERTS -> AlertsSettingsScreen(
                                            preferences = uiState.preferences,
                                            unreadCount = uiState.unreadCount,
                                            onCategoryToggle = viewModel::updateCategoryPreference,
                                            onDeadlineReminderToggle = viewModel::updateDeadlineReminder,
                                            onShowEnglishToggle = viewModel::updateShowEnglishSubtitles,
                                            onMarkAllRead = viewModel::markAllRead,
                                            onResetSamples = viewModel::resetSamples
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showAddSheet) {
        AddAlertBottomSheet(
            onDismiss = { viewModel.showAddSheet(false) },
            onSave = viewModel::addCustomAlert
        )
    }
}

@Composable
private fun NavIconWithBadge(
    item: NavItem,
    selected: Boolean,
    savedCount: Int,
    unreadCount: Int
) {
    val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
    val badgeCount = when (item.tab) {
        AppTab.HOME -> unreadCount
        AppTab.SAVED -> savedCount
        AppTab.ALERTS -> 0
    }

    if (badgeCount > 0 && item.tab == AppTab.HOME) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(badgeCount.toString())
                }
            }
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = stringResource(item.labelRes)
            )
        }
    } else {
        Icon(
            imageVector = iconVector,
            contentDescription = stringResource(item.labelRes)
        )
    }
}
