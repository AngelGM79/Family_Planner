package com.example.family_planner.ui.screen.map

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.family_planner.data.model.FamilyLocation
import com.example.family_planner.data.model.LocationCategory
import com.example.family_planner.ui.theme.BluePrimary
import com.example.family_planner.ui.theme.OrangeAccent
import com.example.family_planner.ui.theme.LightGray
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onNavigateBack: () -> Unit
) {
    var showLocationsList by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ubicaciones Familiares") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { showLocationsList = !showLocationsList }) {
                        Icon(
                            if (showLocationsList) Icons.Default.Place else Icons.Default.List,
                            contentDescription = if (showLocationsList) "Ver mapa" else "Ver lista"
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
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (showLocationsList) {
                LocationsList()
            } else {
                MapView(onShowAllLocations = { showLocationsList = true })
            }

            // FAB solo para agregar nuevas ubicaciones
            if (!showLocationsList) {
                FloatingActionButton(
                    onClick = { /* TODO: Agregar ubicación */ },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = OrangeAccent
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar ubicación", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun MapView(onShowAllLocations: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        GoogleMap(
            modifier = Modifier.weight(1f),
            cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(LatLng(20.1011, -98.7591), 13f)
            }
        ) {
            // Agregar marcadores de ubicaciones familiares
            getDemoLocations().forEach { location ->
                Marker(
                    state = MarkerState(position = LatLng(location.latitude, location.longitude)),
                    title = location.name,
                    snippet = location.address
                )
            }
        }

        // Panel inferior con ubicaciones guardadas
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Ubicaciones Guardadas",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onShowAllLocations) {
                        Text("Ver todas", color = BluePrimary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickLocationCard("Casa", Icons.Default.Home, Color(0xFF4CAF50))
                    QuickLocationCard("Trabajo", Icons.Default.AccountBox, BluePrimary)
                    QuickLocationCard("Escuela", Icons.Default.Notifications, OrangeAccent)
                }
            }
        }
    }
}
@Composable
fun LocationsList() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(getDemoLocations()) { location ->
            LocationItem(location)
        }
    }
}

@Composable
fun LocationItem(location: FamilyLocation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(getColorForCategory(location.category).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    getIconForCategory(location.category),
                    contentDescription = null,
                    tint = getColorForCategory(location.category)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    location.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    location.address,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                if (location.lastVisitedBy != null) {
                    Text(
                        "Última visita: ${location.lastVisitedBy}",
                        fontSize = 12.sp,
                        color = BluePrimary
                    )
                }
            }

            IconButton(onClick = { /* Navegar en Maps */ }) {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "Ver en mapa",
                    tint = BluePrimary
                )
            }
        }
    }
}

@Composable
fun QuickLocationCard(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .height(80.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = name,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

// Funciones auxiliares
fun getIconForCategory(category: LocationCategory): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category) {
        LocationCategory.HOME -> Icons.Default.Home
        LocationCategory.WORK -> Icons.Default.AccountBox
        LocationCategory.SCHOOL -> Icons.Default.Notifications
        LocationCategory.HOSPITAL -> Icons.Default.Favorite
        LocationCategory.SHOPPING -> Icons.Default.ShoppingCart
        LocationCategory.RESTAURANT -> Icons.Default.Person
        LocationCategory.GYM -> Icons.Default.Star
        LocationCategory.OTHER -> Icons.Default.Place
    }
}

fun getColorForCategory(category: LocationCategory): Color {
    return when (category) {
        LocationCategory.HOME -> Color(0xFF4CAF50)
        LocationCategory.WORK -> BluePrimary
        LocationCategory.SCHOOL -> OrangeAccent
        LocationCategory.HOSPITAL -> Color(0xFFE91E63)
        LocationCategory.SHOPPING -> Color(0xFF9C27B0)
        LocationCategory.RESTAURANT -> Color(0xFFFF9800)
        LocationCategory.GYM -> Color(0xFF00BCD4)
        LocationCategory.OTHER -> Color.Gray
    }
}

// Datos de demostración
fun getDemoLocations() = listOf(
    FamilyLocation(
        id = "1",
        name = "Casa",
        address = "Av. Principal 123, Pachuca",
        latitude = 20.1011,
        longitude = -98.7591,
        category = LocationCategory.HOME,
        addedBy = "user1",
        familyId = "family1",
        lastVisitedBy = "Todos"
    ),
    FamilyLocation(
        id = "2",
        name = "Trabajo - Papá",
        address = "Centro Empresarial, Pachuca",
        latitude = 20.1050,
        longitude = -98.7600,
        category = LocationCategory.WORK,
        addedBy = "user1",
        familyId = "family1",
        lastVisitedBy = "Papá"
    ),
    FamilyLocation(
        id = "3",
        name = "Escuela - María",
        address = "Colegio San José",
        latitude = 20.0980,
        longitude = -98.7620,
        category = LocationCategory.SCHOOL,
        addedBy = "user1",
        familyId = "family1",
        lastVisitedBy = "María"
    ),
    FamilyLocation(
        id = "4",
        name = "Hospital General",
        address = "Zona Centro, Pachuca",
        latitude = 20.1100,
        longitude = -98.7550,
        category = LocationCategory.HOSPITAL,
        addedBy = "user1",
        familyId = "family1"
    ),
    FamilyLocation(
        id = "5",
        name = "Supermercado",
        address = "Plaza Galerías",
        latitude = 20.0950,
        longitude = -98.7580,
        category = LocationCategory.SHOPPING,
        addedBy = "user1",
        familyId = "family1"
    )
)
