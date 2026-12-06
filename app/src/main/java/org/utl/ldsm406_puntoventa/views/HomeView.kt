package org.utl.ldsm406_puntoventa.views

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.components.BottonBar
import org.utl.ldsm406_puntoventa.views.navigation.CatalogoView
import org.utl.ldsm406_puntoventa.views.navigation.DashboardView
import org.utl.ldsm406_puntoventa.views.navigation.InicioView
import org.utl.ldsm406_puntoventa.views.navigation.ProductosYSurtidoresView
import org.utl.ldsm406_puntoventa.views.navigation.VentasView

@Composable
fun HomeView(
    onCerrarSesion: () -> Unit
) {
    var selectedItem by remember { mutableStateOf(0) }
    var mostrarDialogoSalir by remember { mutableStateOf(false) }

    val pedirConfirmacionSalir = {
        mostrarDialogoSalir = true
    }

    if (mostrarDialogoSalir) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoSalir = false },
            containerColor = colorResource(id = R.color.crema_fondo),
            shape = RoundedCornerShape(22.dp),
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = colorResource(id = R.color.naranja_4)
                )
            },
            title = {
                Text(
                    text = "Cerrar sesión",
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.cafe_5)
                )
            },
            text = {
                Text(
                    text = "¿En realidad quieres salir e ir a la pantalla de inicio de sesión?",
                    color = colorResource(id = R.color.cafe_4)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoSalir = false
                        onCerrarSesion()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(id = R.color.naranja_4),
                        contentColor = colorResource(id = R.color.crema_fondo)
                    )
                ) {
                    Text(
                        text = "Sí, salir",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { mostrarDialogoSalir = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Cancelar",
                        color = colorResource(id = R.color.cafe_5)
                    )
                }
            }
        )
    }

    Scaffold(
        containerColor = colorResource(id = R.color.crema_1),
        bottomBar = {
            BottonBar(
                selectedItem = selectedItem,
                onItemSelected = { index ->
                    selectedItem = index
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = selectedItem,
                transitionSpec = { fadeIn() togetherWith fadeOut() }
            ) { destino ->
                when (destino) {
                    0 -> InicioView(
                        onItemSelected = { nuevoIndice -> selectedItem = nuevoIndice },
                        onCerrarSesion = pedirConfirmacionSalir
                    )
                    1 -> ProductosYSurtidoresView()
                    2 -> CatalogoView()
                    3 -> VentasView()
                    4 -> DashboardView()
                }
            }
        }
    }
}

@Composable
@Preview
fun PreviewHomeView() {
    HomeView(onCerrarSesion = {})
}