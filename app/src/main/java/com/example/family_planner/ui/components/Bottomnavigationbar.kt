package com.example.family_planner.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.family_planner.ui.theme.BluePrimary
import com.example.family_planner.ui.theme.OrangeAccent

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Home : BottomNavItem("home", Icons.Default.Home, "Inicio")
    object Notifications : BottomNavItem("notifications", Icons.Default.Notifications, "Notif.")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Perfil")
    object Settings : BottomNavItem("settings", Icons.Default.Settings, "Ajustes")
}

@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    notificationCount: Int = 0
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Notifications,
        BottomNavItem.Profile,
        BottomNavItem.Settings
    )

    NavigationBar(
        containerColor = Color.White,
        contentColor = BluePrimary,
        tonalElevation = 8.dp,
        modifier = Modifier
    ) {
        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    if (item == BottomNavItem.Notifications && notificationCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = OrangeAccent,
                                    modifier = Modifier.size(18.dp)
                                ) {
                                    Text(
                                        notificationCount.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        ) {
                            Icon(
                                item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        Icon(
                            item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = {
                    Text(
                        item.label,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                },
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BluePrimary,
                    selectedTextColor = BluePrimary,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = BluePrimary.copy(alpha = 0.12f)
                )
            )
        }
    }
}