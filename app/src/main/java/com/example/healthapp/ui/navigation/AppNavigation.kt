package com.example.healthapp.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.healthapp.ui.screens.*
import com.example.healthapp.ui.theme.AppColors
import com.example.healthapp.viewmodel.HealthViewModel

/* ── Sealed routes ── */
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Inicio", Icons.Rounded.Dashboard)
    data object Pacientes : Screen("pacientes", "Pacientes", Icons.Rounded.People)
    data object Citas     : Screen("citas", "Citas", Icons.Rounded.CalendarMonth)
    data object Reportes  : Screen("reportes", "Reportes", Icons.Rounded.Assessment)
}

val screens = listOf(Screen.Dashboard, Screen.Pacientes, Screen.Citas, Screen.Reportes)

/* ── Main scaffold with bottom nav ── */
@Composable
fun AppNavigation(viewModel: HealthViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Box(Modifier.fillMaxSize().background(AppColors.Bone)) {
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen(viewModel) }
            composable(Screen.Pacientes.route) { PacientesScreen(viewModel) }
            composable(Screen.Citas.route)     { CitasScreen(viewModel) }
            composable(Screen.Reportes.route)  { ReportesScreen(viewModel) }
        }

        // ── Glass bottom bar ──
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.92f))
                .padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                screens.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    BottomNavItem(
                        icon = screen.icon,
                        label = screen.title,
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            }
        }
    }
}

/* ── Single bottom nav item ── */
@Composable
fun BottomNavItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) AppColors.Electric.copy(alpha = 0.10f) else Color.Transparent,
        label = "bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) AppColors.Electric else AppColors.TextLight,
        label = "content",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
