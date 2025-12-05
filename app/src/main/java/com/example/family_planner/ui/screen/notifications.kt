package com.example.family_planner.ui.screen.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.family_planner.ui.components.BottomNavigationBar
import com.example.family_planner.ui.theme.BluePrimary
import com.example.family_planner.ui.theme.OrangeAccent
import com.example.family_planner.ui.theme.LightGray
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onNavigate: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }
    var currentRoute by remember { mutableStateOf("notifications") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notificaciones", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Más opciones")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Marcar todas como leídas") },
                            onClick = {
                                showMenu = false
                                // TODO: Marcar como leídas
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Done, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Eliminar todas") },
                            onClick = {
                                showMenu = false
                                // TODO: Eliminar todas
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null)
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BluePrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            BottomNavigationBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    currentRoute = route
                    onNavigate(route)
                },
                notificationCount = 3
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightGray)
        ) {
            // Pestañas de filtro
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = BluePrimary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Todas") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Sin leer") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Importantes") }
                )
            }

            // Contenido según pestaña
            when (selectedTab) {
                0 -> NotificationsList(getAllNotifications())
                1 -> NotificationsList(getUnreadNotifications())
                2 -> NotificationsList(getImportantNotifications())
            }
        }
    }
}

@Composable
fun NotificationsList(notifications: List<Notification>) {
    if (notifications.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = Color.Gray.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "No hay notificaciones",
                    fontSize = 16.sp,
                    color = Color.Gray
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Agrupar por fecha
            val groupedNotifications = notifications.groupBy { it.date }

            groupedNotifications.forEach { (date, notifs) ->
                item {
                    Text(
                        date,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                items(notifs) { notification ->
                    NotificationItem(notification)
                }
            }
        }
    }
}

@Composable
fun NotificationItem(notification: Notification) {
    var isRead by remember { mutableStateOf(notification.isRead) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRead) Color.White else BluePrimary.copy(alpha = 0.05f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Ícono según tipo
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(notification.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    notification.icon,
                    contentDescription = null,
                    tint = notification.color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        notification.title,
                        fontSize = 16.sp,
                        fontWeight = if (isRead) FontWeight.Normal else FontWeight.Bold
                    )
                    if (!isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(BluePrimary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    notification.message,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = Color.Gray
                    )
                    Text(
                        notification.time,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    if (notification.isImportant) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Importante",
                            modifier = Modifier.size(14.dp),
                            tint = OrangeAccent
                        )
                    }
                }
            }

            IconButton(
                onClick = { isRead = true }
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Eliminar",
                    tint = Color.Gray
                )
            }
        }
    }
}

// Modelo de datos
data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val date: String,
    val type: NotificationType,
    val icon: ImageVector,
    val color: Color,
    val isRead: Boolean = false,
    val isImportant: Boolean = false
)

enum class NotificationType {
    EVENT, TASK, MEDICATION, SHOPPING, REMINDER, SYSTEM
}

// Datos de demostración
fun getAllNotifications() = listOf(
    Notification(
        id = "1",
        title = "Recordatorio: Cita médica",
        message = "Tienes una cita médica mañana a las 10:00 AM en el Hospital General.",
        time = "Hace 5 minutos",
        date = "Hoy",
        type = NotificationType.EVENT,
        icon = Icons.Default.Favorite,
        color = Color(0xFFE91E63),
        isRead = false,
        isImportant = true
    ),
    Notification(
        id = "2",
        title = "Nueva tarea asignada",
        message = "Papá te asignó: 'Limpiar la cocina'. Fecha límite: Hoy.",
        time = "Hace 30 minutos",
        date = "Hoy",
        type = NotificationType.TASK,
        icon = Icons.Default.CheckCircle,
        color = BluePrimary,
        isRead = false
    ),
    Notification(
        id = "3",
        title = "Lista de compras actualizada",
        message = "María agregó 3 items a la lista de compras semanal.",
        time = "Hace 1 hora",
        date = "Hoy",
        type = NotificationType.SHOPPING,
        icon = Icons.Default.ShoppingCart,
        color = OrangeAccent,
        isRead = true
    ),
    Notification(
        id = "4",
        title = "Medicamento: Tomar paracetamol",
        message = "Es hora de tomar tu medicamento. Dosis: 1 tableta.",
        time = "Hace 2 horas",
        date = "Hoy",
        type = NotificationType.MEDICATION,
        icon = Icons.Default.Favorite,
        color = Color(0xFFE91E63),
        isRead = true,
        isImportant = true
    ),
    Notification(
        id = "5",
        title = "Evento próximo: Reunión familiar",
        message = "Reunión familiar programada para hoy a las 3:00 PM.",
        time = "9:00 AM",
        date = "Ayer",
        type = NotificationType.EVENT,
        icon = Icons.Default.DateRange,
        color = BluePrimary,
        isRead = true
    ),
    Notification(
        id = "6",
        title = "Cumpleaños de Juan",
        message = "¡No olvides! El cumpleaños de Juan es este viernes.",
        time = "10:30 AM",
        date = "Ayer",
        type = NotificationType.REMINDER,
        icon = Icons.Default.Notifications,
        color = OrangeAccent,
        isRead = true,
        isImportant = true
    ),
    Notification(
        id = "7",
        title = "Actualización de la app",
        message = "Nueva versión disponible con mejoras y correcciones.",
        time = "5:00 PM",
        date = "03/11/2025",
        type = NotificationType.SYSTEM,
        icon = Icons.Default.Info,
        color = Color.Gray,
        isRead = true
    )
)

fun getUnreadNotifications() = getAllNotifications().filter { !it.isRead }

fun getImportantNotifications() = getAllNotifications().filter { it.isImportant }