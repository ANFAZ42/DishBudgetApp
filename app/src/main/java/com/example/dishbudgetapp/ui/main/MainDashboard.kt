package com.example.dishbudgetapp.ui.main

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dishbudgetapp.R
import com.example.dishbudgetapp.data.DataRepository
import com.example.dishbudgetapp.ui.daily.DailyTab
import com.example.dishbudgetapp.ui.weekly.WeeklyTab
import com.example.dishbudgetapp.ui.monthly.MonthlyTab
import com.example.dishbudgetapp.ui.range.RangeTab
import com.example.dishbudgetapp.ui.charts.ChartsTab
import com.example.dishbudgetapp.ui.budget.BudgetsTab
import com.example.dishbudgetapp.ui.search.SearchTab
import com.example.dishbudgetapp.ui.components.GeminiBackground
import kotlinx.coroutines.launch

enum class DashboardTab(val title: String, val icon: ImageVector) {
    DAILY("Daily", Icons.Default.List),
    WEEKLY("Weekly", Icons.Default.DateRange),
    MONTHLY("Monthly", Icons.Default.Info),
    RANGE("Range", Icons.Default.Settings),
    CHARTS("Charts", Icons.Default.Star),
    BUDGETS("Budgets", Icons.Default.ShoppingCart),
    SEARCH("Search", Icons.Default.Search)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(
    repository: DataRepository,
    onAddEntryClick: () -> Unit,
    onEditEntryClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(DashboardTab.DAILY) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_logo),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        "DishBudget",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                DashboardTab.values().forEach { tab ->
                    NavigationDrawerItem(
                        label = { Text(tab.title) },
                        selected = selectedTab == tab,
                        onClick = {
                            selectedTab = tab
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        GeminiBackground {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    selectedTab.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                },
                floatingActionButton = {
                    if (selectedTab == DashboardTab.DAILY) {
                        FloatingActionButton(
                            onClick = onAddEntryClick,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Entry")
                        }
                    }
                }
            ) { innerPadding ->
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(500)) togetherWith
                                fadeOut(animationSpec = tween(500))
                    },
                    label = "TabTransition"
                ) { targetTab ->
                    Box(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (targetTab) {
                            DashboardTab.DAILY -> DailyTab(repository = repository, onEditEntry = onEditEntryClick)
                            DashboardTab.WEEKLY -> WeeklyTab(repository = repository)
                            DashboardTab.MONTHLY -> MonthlyTab(repository = repository)
                            DashboardTab.RANGE -> RangeTab(repository = repository)
                            DashboardTab.CHARTS -> ChartsTab(repository = repository)
                            DashboardTab.BUDGETS -> BudgetsTab(repository = repository)
                            DashboardTab.SEARCH -> SearchTab(repository = repository, onEditEntry = onEditEntryClick)
                        }
                    }
                }
            }
        }
    }
}
