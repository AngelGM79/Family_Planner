package com.example.family_planner.ui.screen.activities

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.family_planner.data.models.Activity
import com.example.family_planner.data.models.ActivityRequest
import com.example.family_planner.data.repository.FamilyPlannerRepository
import com.example.family_planner.ui.theme.BluePrimary
import com.example.family_planner.ui.theme.OrangeAccent
import com.example.family_planner.ui.theme.LightGray
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivitiesScreen(
    onNavigateBack: () -> Unit,
    onUpdateShoppingList: (List<Activity>) -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { FamilyPlannerRepository(context) }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var activityToEdit by remember { mutableStateOf<Activity?>(null) }
    var activities by remember { mutableStateOf<List<Activity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    // Función para actualizar la lista de compras
    fun updateShoppingList() {
        val shoppingItems = activities.filter { it.type == "shopping" }
        onUpdateShoppingList(shoppingItems)
    }

    // Función para cargar actividades
    fun loadActivities() {
        scope.launch {
            isLoading = true
            repository.getActivities().onSuccess { data ->
                activities = data
                updateShoppingList()
            }.onFailure { error ->
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
            isLoading = false
        }
    }

    // Cargar actividades al inicio
    LaunchedEffect(Unit) {
        loadActivities()
    }

    // Función para recargar actividades
    fun refreshActivities() {
        scope.launch {
            isRefreshing = true
            repository.getActivities().onSuccess { data ->
                activities = data
                updateShoppingList()
            }.onFailure { error ->
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
            isRefreshing = false
        }
    }

    // Filtrar por tipo según pestaña
    val filteredActivities = remember(activities, selectedTab) {
        when (selectedTab) {
            0 -> activities.filter { it.type == "task" }
            1 -> activities.filter { it.type == "shopping" }
            2 -> activities.filter { it.type == "medication" }
            else -> activities
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Actividades") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { refreshActivities() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar")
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightGray)
        ) {
            // Pestañas
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = BluePrimary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Tareas") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Compras") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Medicamentos") }
                )
            }

            // Contenido
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = BluePrimary
                        )
                    }
                    filteredActivities.isEmpty() -> {
                        EmptyState(
                            type = when (selectedTab) {
                                0 -> "tareas"
                                1 -> "productos"
                                else -> "medicamentos"
                            },
                            onAddClick = { showAddDialog = true }
                        )
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredActivities, key = { it.id ?: 0 }) { activity ->
                                ActivityItem(
                                    activity = activity,
                                    onToggleComplete = { activityId ->
                                        scope.launch {
                                            val activityToUpdate = activities.find { it.id == activityId }
                                            activityToUpdate?.let {
                                                val updatedActivity = ActivityRequest(
                                                    title = it.title,
                                                    description = it.description,
                                                    type = it.type,
                                                    date = it.date,
                                                    time = it.time,
                                                    location = it.location,
                                                    priority = it.priority,
                                                    completed = !it.completed
                                                )
                                                repository.updateActivity(activityId, updatedActivity)
                                                    .onSuccess {
                                                        refreshActivities()
                                                        Toast.makeText(
                                                            context,
                                                            "Estado actualizado",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                    .onFailure { error ->
                                                        Toast.makeText(context, error.message, Toast.LENGTH_SHORT)
                                                            .show()
                                                    }
                                            }
                                        }
                                    },
                                    onEdit = {
                                        activityToEdit = activity
                                        showEditDialog = true
                                    },
                                    onDelete = { activityId ->
                                        scope.launch {
                                            repository.deleteActivity(activityId)
                                                .onSuccess {
                                                    refreshActivities()
                                                    Toast.makeText(
                                                        context,
                                                        "Eliminado exitosamente",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                                .onFailure { error ->
                                                    Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                                                }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                if (isRefreshing) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        color = OrangeAccent
                    )
                }
            }
        }
    }

    // Diálogo para agregar
    if (showAddDialog) {
        AddActivityDialog(
            type = when (selectedTab) {
                0 -> "task"
                1 -> "shopping"
                else -> "medication"
            },
            onDismiss = { showAddDialog = false },
            onConfirm = { activityRequest ->
                scope.launch {
                    repository.createActivity(activityRequest)
                        .onSuccess {
                            showAddDialog = false
                            refreshActivities()
                            Toast.makeText(context, "Actividad creada exitosamente", Toast.LENGTH_SHORT).show()
                        }
                        .onFailure { error ->
                            Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
                        }
                }
            }
        )
    }

    // Diálogo para editar
    if (showEditDialog && activityToEdit != null) {
        EditActivityDialog(
            activity = activityToEdit!!,
            onDismiss = {
                showEditDialog = false
                activityToEdit = null
            },
            onConfirm = { activityRequest ->
                scope.launch {
                    activityToEdit?.id?.let { id ->
                        repository.updateActivity(id, activityRequest)
                            .onSuccess {
                                showEditDialog = false
                                activityToEdit = null
                                refreshActivities()
                                Toast.makeText(context, "Actividad actualizada exitosamente", Toast.LENGTH_SHORT)
                                    .show()
                            }
                            .onFailure { error ->
                                Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
                            }
                    }
                }
            }
        )
    }
}

@Composable
fun ActivityItem(
    activity: Activity,
    onToggleComplete: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: (Int) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (activity.completed) Color(0xFFF5F5F5) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Checkbox
            Checkbox(
                checked = activity.completed,
                onCheckedChange = { activity.id?.let { onToggleComplete(it) } },
                colors = CheckboxDefaults.colors(checkedColor = BluePrimary),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Contenido principal
            Column(modifier = Modifier.weight(1f)) {
                // Título
                Text(
                    activity.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (activity.completed) Color.Gray else Color.Black,
                    textDecoration = if (activity.completed) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Descripción para tareas y medicamentos
                if (!activity.description.isNullOrEmpty() &&
                    (activity.type == "task" || activity.type == "medication")) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        activity.description,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Información de cantidad para compras
                if (activity.type == "shopping" && activity.description?.contains("cantidad:") == true) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        activity.description,
                        fontSize = 14.sp,
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Fecha y hora
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            formatDate(activity.date),
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                    }

                    if (!activity.time.isNullOrEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = BluePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                activity.time,
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                // Ubicación (solo para tareas y medicamentos)
                if (!activity.location.isNullOrEmpty() &&
                    (activity.type == "task" || activity.type == "medication")) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFE91E63),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            activity.location,
                            fontSize = 13.sp,
                            color = Color.DarkGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Columna derecha con prioridad y botones
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.height(IntrinsicSize.Min)
            ) {
                // Indicador de prioridad
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (activity.priority) {
                        "high" -> Color(0xFFFFEBEE)
                        "medium" -> Color(0xFFFFF3E0)
                        "low" -> Color(0xFFE8F5E9)
                        else -> Color.LightGray
                    },
                    modifier = Modifier.padding(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when (activity.priority) {
                                        "high" -> Color.Red
                                        "medium" -> OrangeAccent
                                        "low" -> Color.Green
                                        else -> Color.Gray
                                    }
                                )
                        )
                        Text(
                            when (activity.priority) {
                                "high" -> "Alta"
                                "medium" -> "Media"
                                "low" -> "Baja"
                                else -> "Normal"
                            },
                            fontSize = 11.sp,
                            color = when (activity.priority) {
                                "high" -> Color(0xFFC62828)
                                "medium" -> Color(0xFFE65100)
                                "low" -> Color(0xFF2E7D32)
                                else -> Color.Gray
                            },
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Botones de acción
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Botón editar
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = BluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Botón eliminar
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text("Eliminar actividad") },
            text = { Text("¿Estás seguro de que deseas eliminar \"${activity.title}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        activity.id?.let { onDelete(it) }
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun EmptyState(type: String, onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.CheckCircleOutline,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = Color.Gray.copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "No hay $type",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onAddClick,
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Agregar ${type.replaceFirstChar { it.uppercase() }}")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityDialog(
    type: String,
    onDismiss: () -> Unit,
    onConfirm: (ActivityRequest) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("medium") }

    var titleError by remember { mutableStateOf<String?>(null) }

    // DatePicker Dialog
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // TimePicker Dialog
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            time = String.format("%02d:%02d", hourOfDay, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    // Campos específicos para compras
    var quantity by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("unidad") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when (type) {
                    "task" -> "Nueva Tarea"
                    "shopping" -> "Nuevo Producto"
                    "medication" -> "Nuevo Medicamento"
                    else -> "Nueva Actividad"
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                    },
                    label = { Text("Título *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = titleError != null,
                    supportingText = {
                        if (titleError != null) {
                            Text(titleError!!, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.DarkGray,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )

                // Campos específicos para compras
                if (type == "shopping") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { quantity = it },
                            label = { Text("Cantidad") },
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.DarkGray,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unidad") },
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.DarkGray,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas adicionales (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.DarkGray,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                } else {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.DarkGray,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }

                OutlinedTextField(
                    value = formatDate(date),
                    onValueChange = { },
                    label = { Text("Fecha *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() },
                    enabled = false,
                    leadingIcon = {
                        Icon(Icons.Default.DateRange, contentDescription = null, tint = BluePrimary)
                    },
                    colors = TextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledContainerColor = Color.Transparent,
                        disabledLeadingIconColor = BluePrimary,
                        disabledLabelColor = Color.Gray
                    )
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = { },
                    label = { Text("Hora (opcional)") },
                    placeholder = { Text("Selecciona hora") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { timePickerDialog.show() },
                    enabled = false,
                    leadingIcon = {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = BluePrimary)
                    },
                    trailingIcon = {
                        if (time.isNotEmpty()) {
                            IconButton(onClick = { time = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledContainerColor = Color.Transparent,
                        disabledLeadingIconColor = BluePrimary,
                        disabledLabelColor = Color.Gray,
                        disabledPlaceholderColor = Color.LightGray
                    )
                )

                if (type == "task" || type == "medication") {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Ubicación (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFE91E63))
                        },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.DarkGray,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }

                Column {
                    Text(
                        "Prioridad:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = priority == "low",
                            onClick = { priority = "low" },
                            label = { Text("Baja", fontSize = 13.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.Green)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFE8F5E9),
                                selectedLabelColor = Color(0xFF2E7D32)
                            )
                        )
                        FilterChip(
                            selected = priority == "medium",
                            onClick = { priority = "medium" },
                            label = { Text("Media", fontSize = 13.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(OrangeAccent)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFF3E0),
                                selectedLabelColor = Color(0xFFE65100)
                            )
                        )
                        FilterChip(
                            selected = priority == "high",
                            onClick = { priority = "high" },
                            label = { Text("Alta", fontSize = 13.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.Red)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFEBEE),
                                selectedLabelColor = Color(0xFFC62828)
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        titleError = "El título es obligatorio"
                        return@Button
                    }

                    val finalDescription = if (type == "shopping") {
                        "cantidad: $quantity $unit" +
                                if (notes.isNotBlank()) " | notas: $notes" else ""
                    } else {
                        description.ifBlank { null }
                    }

                    val activityRequest = ActivityRequest(
                        title = title,
                        description = finalDescription,
                        type = type,
                        date = date,
                        time = time.ifBlank { null },
                        location = location.ifBlank { null },
                        priority = priority,
                        completed = false
                    )
                    onConfirm(activityRequest)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditActivityDialog(
    activity: Activity,
    onDismiss: () -> Unit,
    onConfirm: (ActivityRequest) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    var title by remember { mutableStateOf(activity.title) }
    var description by remember { mutableStateOf(activity.description ?: "") }
    var date by remember { mutableStateOf(activity.date) }
    var time by remember { mutableStateOf(activity.time ?: "") }
    var location by remember { mutableStateOf(activity.location ?: "") }
    var priority by remember { mutableStateOf(activity.priority) }

    var titleError by remember { mutableStateOf<String?>(null) }

    // Campos específicos para compras
    var quantity by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("unidad") }
    var notes by remember { mutableStateOf("") }

    // Parsear descripción para compras
    if (activity.type == "shopping" && activity.description != null) {
        LaunchedEffect(activity.description) {
            val desc = activity.description!!
            val quantityMatch = Regex("cantidad:\\s*(\\d+)\\s*(\\w+)").find(desc)
            quantityMatch?.let {
                quantity = it.groupValues[1]
                unit = it.groupValues[2]
            }

            val notesMatch = Regex("\\|\\s*notas:\\s*(.+)").find(desc)
            notes = notesMatch?.groupValues?.get(1)?.trim() ?: ""
        }
    }

    // DatePicker Dialog
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // TimePicker Dialog
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            time = String.format("%02d:%02d", hourOfDay, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Editar Actividad",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                    },
                    label = { Text("Título *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = titleError != null,
                    supportingText = {
                        if (titleError != null) {
                            Text(titleError!!, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.DarkGray,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )

                // Campos específicos para compras
                if (activity.type == "shopping") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { quantity = it },
                            label = { Text("Cantidad") },
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.DarkGray,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unidad") },
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.DarkGray,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas adicionales (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.DarkGray,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                } else {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.DarkGray,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }

                OutlinedTextField(
                    value = formatDate(date),
                    onValueChange = { },
                    label = { Text("Fecha *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() },
                    enabled = false,
                    leadingIcon = {
                        Icon(Icons.Default.DateRange, contentDescription = null, tint = BluePrimary)
                    },
                    colors = TextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledContainerColor = Color.Transparent,
                        disabledLeadingIconColor = BluePrimary,
                        disabledLabelColor = Color.Gray
                    )
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = { },
                    label = { Text("Hora (opcional)") },
                    placeholder = { Text("Selecciona hora") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { timePickerDialog.show() },
                    enabled = false,
                    leadingIcon = {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = BluePrimary)
                    },
                    trailingIcon = {
                        if (time.isNotEmpty()) {
                            IconButton(onClick = { time = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledContainerColor = Color.Transparent,
                        disabledLeadingIconColor = BluePrimary,
                        disabledLabelColor = Color.Gray,
                        disabledPlaceholderColor = Color.LightGray
                    )
                )

                if (activity.type == "task" || activity.type == "medication") {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Ubicación (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFE91E63))
                        },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.DarkGray,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }

                Column {
                    Text(
                        "Prioridad:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = priority == "low",
                            onClick = { priority = "low" },
                            label = { Text("Baja", fontSize = 13.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.Green)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFE8F5E9),
                                selectedLabelColor = Color(0xFF2E7D32)
                            )
                        )
                        FilterChip(
                            selected = priority == "medium",
                            onClick = { priority = "medium" },
                            label = { Text("Media", fontSize = 13.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(OrangeAccent)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFF3E0),
                                selectedLabelColor = Color(0xFFE65100)
                            )
                        )
                        FilterChip(
                            selected = priority == "high",
                            onClick = { priority = "high" },
                            label = { Text("Alta", fontSize = 13.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.Red)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFEBEE),
                                selectedLabelColor = Color(0xFFC62828)
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        titleError = "El título es obligatorio"
                        return@Button
                    }

                    val finalDescription = if (activity.type == "shopping") {
                        "cantidad: $quantity $unit" +
                                if (notes.isNotBlank()) " | notas: $notes" else ""
                    } else {
                        description.ifBlank { null }
                    }

                    val activityRequest = ActivityRequest(
                        title = title,
                        description = finalDescription,
                        type = activity.type,
                        date = date,
                        time = time.ifBlank { null },
                        location = location.ifBlank { null },
                        priority = priority,
                        completed = activity.completed
                    )
                    onConfirm(activityRequest)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

// Función para formatear fecha
fun formatDate(dateString: String): String {
    return try {
        val parts = dateString.split("-")
        if (parts.size == 3) {
            "${parts[2]}/${parts[1]}/${parts[0]}"
        } else {
            dateString
        }
    } catch (e: Exception) {
        dateString
    }
}