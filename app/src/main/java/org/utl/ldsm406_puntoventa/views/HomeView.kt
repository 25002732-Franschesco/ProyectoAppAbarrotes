package org.utl.ldsm406_puntoventa.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.components.DockOverlayContainer
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel
import org.utl.ldsm406_puntoventa.data.surtidor.SurtidorViewModel
import org.utl.ldsm406_puntoventa.views.modeulo_surtidor.SurtidorFormView
import org.utl.ldsm406_puntoventa.views.modulo_producto.ProductoFormView
import org.utl.ldsm406_puntoventa.views.navigation.*

@Composable
fun HomeView(
    onCerrarSesion: () -> Unit = {},
    productoViewModel: ProductoViewModel = viewModel(),
    surtidorViewModel: SurtidorViewModel = viewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var mostrarCorteCaja by remember { mutableStateOf(false) }
    var formularioAlta by remember { mutableIntStateOf(0) } // 0 = producto, 1 = surtidor

    val fondoArena = colorResource(id = R.color.base_arena)
    val tarjeta = colorResource(id = R.color.superficie_lino)
    val brilloCristal = colorResource(id = R.color.superficie_lino)
    val bordeCristal = colorResource(id = R.color.dock_borde)
    val naranja = colorResource(id = R.color.acento_primario)
    val naranjaFuerte = colorResource(id = R.color.acento_primario_fuerte)
    val verde = colorResource(id = R.color.acento_verde)
    val verdeFuerte = colorResource(id = R.color.acento_verde_fuerte)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val textoClaro = colorResource(id = R.color.superficie_lino)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoArena)
            .statusBarsPadding()
    ) {
        DockOverlayContainer(
            selectedItem = selectedTab,
            onItemSelected = { index ->
                mostrarCorteCaja = false
                selectedTab = index
            },
            modifier = Modifier.fillMaxSize()
        ) {
            if (mostrarCorteCaja) {
                CorteCajaView(
                    productoViewModel = productoViewModel,
                    onVolver = { mostrarCorteCaja = false }
                )
            } else {
                when (selectedTab) {
                    0 -> InicioView(
                        onItemSelected = { destino -> selectedTab = destino },
                        onIrACorteCaja = { mostrarCorteCaja = true },
                        onCerrarSesion = onCerrarSesion,
                        productoViewModel = productoViewModel,
                        surtidorViewModel = surtidorViewModel
                    )

                    1 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = Color.Transparent,
                                border = BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            brilloCristal.copy(alpha = 0.92f),
                                            bordeCristal.copy(alpha = 0.85f)
                                        )
                                    )
                                ),
                                shadowElevation = 6.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    tarjeta.copy(alpha = 0.94f),
                                                    tarjeta.copy(alpha = 0.82f)
                                                )
                                            )
                                        )
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val esProd = formularioAlta == 0
                                    val esSurt = formularioAlta == 1

                                    Surface(
                                        onClick = { formularioAlta = 0 },
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.Transparent,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    if (esProd) brilloCristal.copy(alpha = 0.7f) else Color.Transparent,
                                                    if (esProd) naranjaFuerte else Color.Transparent
                                                )
                                            )
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    if (esProd) {
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                naranja.copy(alpha = 0.94f),
                                                                naranjaFuerte.copy(alpha = 0.90f)
                                                            )
                                                        )
                                                    } else {
                                                        Brush.verticalGradient(
                                                            colors = listOf(Color.Transparent, Color.Transparent)
                                                        )
                                                    }
                                                )
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Producto",
                                                fontWeight = FontWeight.Bold,
                                                color = if (esProd) textoClaro else tintaPrincipal
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = { formularioAlta = 1 },
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.Transparent,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    if (esSurt) brilloCristal.copy(alpha = 0.7f) else Color.Transparent,
                                                    if (esSurt) verdeFuerte else Color.Transparent
                                                )
                                            )
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    if (esSurt) {
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                verde.copy(alpha = 0.94f),
                                                                verdeFuerte.copy(alpha = 0.90f)
                                                            )
                                                        )
                                                    } else {
                                                        Brush.verticalGradient(
                                                            colors = listOf(Color.Transparent, Color.Transparent)
                                                        )
                                                    }
                                                )
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Surtidor",
                                                fontWeight = FontWeight.Bold,
                                                color = if (esSurt) textoClaro else tintaPrincipal
                                            )
                                        }
                                    }
                                }
                            }

                            if (formularioAlta == 0) {
                                ProductoFormView(
                                    onGuardar = { producto ->
                                        productoViewModel.guardar(producto) {
                                            selectedTab = 2
                                        }
                                    },
                                    onCancelar = { selectedTab = 0 }
                                )
                            } else {
                                SurtidorFormView(
                                    onGuardar = { surtidor ->
                                        surtidorViewModel.guardar(surtidor) {
                                            selectedTab = 2
                                        }
                                    },
                                    onCancelar = { selectedTab = 0 }
                                )
                            }
                        }
                    }

                    2 -> ProductosYSurtidoresView(
                        productoViewModel = productoViewModel,
                        surtidorViewModel = surtidorViewModel
                    )

                    3 -> VentasView(
                        productoViewModel = productoViewModel
                    )

                    4 -> DashboardView(
                        productoViewModel = productoViewModel
                    )
                }
            }
        }
    }
}