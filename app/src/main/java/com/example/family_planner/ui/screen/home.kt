package com.example.family_planner.ui.screen.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.family_planner.data.models.Activity
import com.example.family_planner.data.repository.FamilyPlannerRepository
import com.example.family_planner.ui.components.BottomNavigationBar
import com.example.family_planner.ui.theme.BluePrimary
import com.example.family_planner.ui.theme.OrangeAccent
import com.example.family_planner.ui.theme.LightGray
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { FamilyPlannerRepository(context) }
    val scope = rememberCoroutineScope()

    var currentRoute by remember { mutableStateOf("home") }
    var activities by remember { mutableStateOf<List<Activity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    // Cargar actividades al inicio
    LaunchedEffect(Unit) {
        isLoading = true
        repository.getActivities().onSuccess { data ->
            activities = data
        }.onFailure { error ->
            Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
        }
        isLoading = false
    }

    // Calcular resúmenes
    val pendingTasks = activities.count { it.type == "task" && !it.completed }
    val shoppingItems = activities.filter { it.type == "shopping" && !it.completed }
    val todayActivities = activities.filter {
        it.date == java.time.LocalDate.now().toString() && !it.completed
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Hola, Familia 👋",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "¿Qué haremos hoy?",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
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
                notificationCount = pendingTasks + shoppingItems.size
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BluePrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(LightGray)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 16.dp)
            ) {
                // Tarjeta de resumen del día
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BluePrimary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Resumen del Día",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SummaryItem(todayActivities.size.toString(), "Hoy", Icons.Default.DateRange)
                            SummaryItem(pendingTasks.toString(), "Tareas", Icons.Default.CheckCircle)
                            SummaryItem(shoppingItems.size.toString(), "Compras", Icons.Default.ShoppingCart)
                        }
                    }
                }

                // Sección de funciones principales
                Text(
                    "Funciones Principales",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                // Grid de módulos principales
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickAccessCard(
                            title = "Calendario",
                            subtitle = "${todayActivities.size} eventos",
                            icon = Icons.Default.DateRange,
                            color = BluePrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("calendar") }
                        )
                        QuickAccessCard(
                            title = "Actividades",
                            subtitle = "$pendingTasks pendientes",
                            icon = Icons.Default.List,
                            color = OrangeAccent,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("activities") }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickAccessCard(
                            title = "Mapa",
                            subtitle = "Ubicaciones",
                            icon = Icons.Default.Place,
                            color = Color(0xFF4CAF50),
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("map") }
                        )
                        QuickAccessCard(
                            title = "Clima",
                            subtitle = "24°C",
                            icon = Icons.Default.Star,
                            color = Color(0xFFFFB74D),
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("weather") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Próximas actividades
                if (todayActivities.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Actividades de Hoy",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { onNavigate("activities") }) {
                            Text("Ver todas", color = BluePrimary)
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(todayActivities.take(5)) { activity ->
                            ActivityCard(activity) {
                                onNavigate("activities")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Lista de compras
                if (shoppingItems.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.ShoppingCart,
                                        contentDescription = null,
                                        tint = OrangeAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Lista de Compras",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                TextButton(onClick = { onNavigate("activities") }) {
                                    Text("Ver todo", color = BluePrimary)
                                }
                            }
                            Divider(modifier = Modifier.padding(vertical = 12.dp))

                            shoppingItems.take(5).forEach { item ->
                                ShoppingItem(
                                    activity = item,
                                    onToggle = {
                                        scope.launch {
                                            val updatedActivity = com.example.family_planner.data.models.ActivityRequest(
                                                title = item.title,
                                                description = item.description,
                                                type = item.type,
                                                date = item.date,
                                                time = item.time,
                                                location = item.location,
                                                priority = item.priority,
                                                completed = !item.completed
                                            )
                                            item.id?.let { id ->
                                                repository.updateActivity(id, updatedActivity)
                                                    .onSuccess {
                                                        // Recargar actividades
                                                        repository.getActivities().onSuccess { data ->
                                                            activities = data
                                                        }
                                                    }
                                                    .onFailure { error ->
                                                        Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                                                    }
                                            }
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onNavigate("activities") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OrangeAccent.copy(alpha = 0.1f),
                                    contentColor = OrangeAccent
                                )
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Agregar artículo")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryItem(count: String, label: String, icon: ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            count,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            label,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
fun QuickAccessCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(140.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
            Column {
                Text(
                    title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun ActivityCard(activity: Activity, onClick: () -> Unit) {
    val iconAndColor = when (activity.type) {
        "task" -> Icons.Default.CheckCircle to BluePrimary
        "shopping" -> Icons.Default.ShoppingCart to OrangeAccent
        "medication" -> Icons.Default.Favorite to Color(0xFFE91E63)
        else -> Icons.Default.Info to Color.Gray
    }

    Card(
        modifier = Modifier
            .width(280.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconAndColor.second.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    iconAndColor.first,
                    contentDescription = null,
                    tint = iconAndColor.second,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    activity.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    activity.time ?: "Sin hora",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Composable
fun ShoppingItem(
    activity: Activity,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = activity.completed,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = BluePrimary
            )
        )
        Text(
            activity.title,
            modifier = Modifier.padding(start = 8.dp),
            style = if (activity.completed) {
                androidx.compose.ui.text.TextStyle(
                    textDecoration = TextDecoration.LineThrough,
                    color = Color.Gray
                )
            } else {
                androidx.compose.ui.text.TextStyle(color = Color.Black)
            }
        )
    }
}