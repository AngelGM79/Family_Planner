package com.example.family_planner.ui.screen.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.family_planner.ui.theme.BluePrimary
import com.example.family_planner.ui.theme.OrangeAccent
import com.example.family_planner.ui.theme.LightGray
import kotlinx.coroutines.launch

data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    // Descomentar cuando agregues tus propias imágenes en res/drawable
    // val imageRes: Int? = null
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onNavigateToLogin: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            title = "Organiza tu Familia",
            description = "Mantén a todos sincronizados con calendarios compartidos, tareas y recordatorios",
            icon = Icons.Default.DateRange

        ),
        OnboardingPage(
            title = "Ubicación en Tiempo Real",
            description = "Conoce dónde están los miembros de tu familia de forma segura",
            icon = Icons.Default.Place

        ),
        OnboardingPage(
            title = "Clima y Planificación",
            description = "Planifica actividades con información del clima en tiempo real",
            icon = Icons.Default.Star

        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGray)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                OnboardingPageContent(pages[page])
            }

            // Page indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (pagerState.currentPage == index) 12.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == index) BluePrimary
                                else Color.Gray.copy(alpha = 0.3f)
                            )
                    )
                }
            }

            // Navigation buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalArrangement = if (pagerState.currentPage == pages.size - 1) {
                    Arrangement.Center
                } else {
                    Arrangement.SpaceBetween
                }
            ) {
                if (pagerState.currentPage < pages.size - 1) {
                    OutlinedButton(
                        onClick = { onNavigateToLogin() },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = BluePrimary
                        )
                    ) {
                        Text("Saltar")
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BluePrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Siguiente")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = onNavigateToLogin,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BluePrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Comenzar", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Opción 1: Usar ícono (actual)
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .background(BluePrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                page.icon,
                contentDescription = null,
                modifier = Modifier.size(120.dp),
                tint = BluePrimary
            )
        }

        /* Opción 2: Usar imagen personalizada (descomentar cuando agregues imágenes)
        if (page.imageRes != null) {
            Image(
                painter = painterResource(id = page.imageRes),
                contentDescription = page.title,
                modifier = Modifier
                    .size(250.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            // Fallback al ícono si no hay imagen
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(BluePrimary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    page.icon,
                    contentDescription = null,
                    modifier = Modifier.size(120.dp),
                    tint = BluePrimary
                )
            }
        }
        */

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = page.title,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = BluePrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = page.description,
            fontSize = 16.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}

/*
CÓMO AGREGAR TUS PROPIAS IMÁGENES AL ONBOARDING:

1. PREPARAR LAS IMÁGENES:
   - Crea 3 imágenes (una por cada página del onboarding)
   - Tamaño recomendado: 512x512px o 1024x1024px
   - Formato: PNG o JPG
   - Nombres sugeridos: onboarding_1.png, onboarding_2.png, onboarding_3.png

2. AGREGAR LAS IMÁGENES A TU PROYECTO:
   - En Android Studio, ve a: res → drawable
   - Click derecho en "drawable" → New → Image Asset
   - O simplemente arrastra tus imágenes a la carpeta res/drawable/

3. MODIFICAR EL CÓDIGO:
   a) En la data class OnboardingPage, descomenta:
      val imageRes: Int? = null

   b) En la lista de pages, agrega tus imágenes:
      OnboardingPage(
          title = "Organiza tu Familia",
          description = "...",
          icon = Icons.Default.DateRange,
          imageRes = R.drawable.onboarding_1  // <-- Agrega esto
      )

   c) En OnboardingPageContent, descomenta el bloque:
      if (page.imageRes != null) { ... }
      Y comenta/elimina el Box con el ícono

4. RECURSOS GRATUITOS PARA IMÁGENES:
   - Undraw: https://undraw.co/illustrations (ilustraciones SVG/PNG)
   - Freepik: https://www.freepik.com/ (vectores gratis)
   - Flaticon: https://www.flaticon.com/ (íconos)
   - Storyset: https://storyset.com/ (ilustraciones animadas)

5. ALTERNATIVA: USAR ILUSTRACIONES DESDE URL (requiere Coil):

   En build.gradle:
   implementation("io.coil-kt:coil-compose:2.5.0")

   En el código:
   AsyncImage(
       model = "https://tu-url-de-imagen.com/imagen.png",
       contentDescription = page.title,
       modifier = Modifier.size(250.dp)
   )

6. TEMAS SUGERIDOS PARA TUS IMÁGENES:
   - Página 1: Familia unida, calendario, planificación
   - Página 2: Mapa, ubicación, GPS, seguridad familiar
   - Página 3: Clima, sol, nubes, pronóstico del tiempo

7. TIPS DE DISEÑO:
   - Usa colores que coincidan con tu paleta (BluePrimary, OrangeAccent)
   - Mantén un estilo consistente en las 3 imágenes
   - Evita texto en las imágenes (usa solo el título y descripción)
   - Asegúrate que las imágenes sean claras y simples
*/