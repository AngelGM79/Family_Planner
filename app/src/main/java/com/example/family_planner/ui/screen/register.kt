package com.example.family_planner.ui.screen.register

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.family_planner.data.repository.FamilyPlannerRepository
import com.example.family_planner.ui.theme.BluePrimary
import com.example.family_planner.ui.theme.OrangeAccent
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { FamilyPlannerRepository(context) }

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp)
            .padding(top = 20.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Regresar", tint = BluePrimary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Crear Cuenta",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = BluePrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Únete a nuestra comunidad familiar",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(36.dp))

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = null
            },
            label = { Text("Nombre completo *") },
            placeholder = { Text("Juan Pérez") },
            leadingIcon = {
                Icon(Icons.Default.Person, contentDescription = "Name", tint = BluePrimary)
            },
            modifier = Modifier.fillMaxWidth(),
            isError = nameError != null,
            supportingText = {
                if (nameError != null) {
                    Text(nameError!!, color = MaterialTheme.colorScheme.error)
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = BluePrimary,
                focusedLabelColor = BluePrimary,
                unfocusedLabelColor = Color.Gray,
                cursorColor = BluePrimary,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.DarkGray,
                containerColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                emailError = null
            },
            label = { Text("Correo electrónico *") },
            placeholder = { Text("ejemplo@correo.com") },
            leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = "Email", tint = BluePrimary)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            isError = emailError != null,
            supportingText = {
                if (emailError != null) {
                    Text(emailError!!, color = MaterialTheme.colorScheme.error)
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = BluePrimary,
                focusedLabelColor = BluePrimary,
                unfocusedLabelColor = Color.Gray,
                cursorColor = BluePrimary,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.DarkGray,
                containerColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                passwordError = null
            },
            label = { Text("Contraseña *") },
            placeholder = { Text("Mínimo 8 caracteres") },
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = "Password", tint = BluePrimary)
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible) "Ocultar" else "Mostrar"
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            isError = passwordError != null,
            supportingText = {
                if (passwordError != null) {
                    Text(passwordError!!, color = MaterialTheme.colorScheme.error)
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = BluePrimary,
                focusedLabelColor = BluePrimary,
                unfocusedLabelColor = Color.Gray,
                cursorColor = BluePrimary,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.DarkGray,
                containerColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                confirmPasswordError = null
            },
            label = { Text("Confirmar contraseña *") },
            placeholder = { Text("Repite tu contraseña") },
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = "Confirm Password", tint = BluePrimary)
            },
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (confirmPasswordVisible) "Ocultar" else "Mostrar"
                    )
                }
            },
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            isError = confirmPasswordError != null,
            supportingText = {
                if (confirmPasswordError != null) {
                    Text(confirmPasswordError!!, color = MaterialTheme.colorScheme.error)
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = BluePrimary,
                focusedLabelColor = BluePrimary,
                unfocusedLabelColor = Color.Gray,
                cursorColor = BluePrimary,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.DarkGray,
                containerColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                nameError = when {
                    name.isBlank() -> "El nombre es obligatorio"
                    else -> null
                }

                emailError = when {
                    email.isBlank() -> "El correo es obligatorio"
                    !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Correo inválido"
                    else -> null
                }

                passwordError = when {
                    password.isBlank() -> "La contraseña es obligatoria"
                    password.length < 8 -> "Mínimo 8 caracteres"
                    else -> null
                }

                confirmPasswordError = when {
                    confirmPassword.isBlank() -> "Confirma tu contraseña"
                    password != confirmPassword -> "Las contraseñas no coinciden"
                    else -> null
                }

                val hasError = listOf(nameError, emailError, passwordError, confirmPasswordError)
                    .any { it != null }

                if (!hasError) {
                    isLoading = true
                    scope.launch {
                        val result = repository.register(name, email, password, confirmPassword)

                        result.onSuccess { authData ->
                            Toast.makeText(
                                context,
                                "Registro exitoso. Bienvenido ${authData.user.name}",
                                Toast.LENGTH_SHORT
                            ).show()
                            onNavigateToHome()
                        }.onFailure { error ->
                            Toast.makeText(
                                context,
                                error.message ?: "Error al registrar usuario",
                                Toast.LENGTH_LONG
                            ).show()
                            isLoading = false
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
            shape = RoundedCornerShape(12.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = "Registrarse",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "¿Ya tienes cuenta?",
                color = Color.Gray,
                fontSize = 14.sp
            )
            TextButton(onClick = onNavigateBack) {
                Text(
                    "Inicia sesión",
                    color = BluePrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = BluePrimary.copy(alpha = 0.05f)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = BluePrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Los campos con * son obligatorios",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}