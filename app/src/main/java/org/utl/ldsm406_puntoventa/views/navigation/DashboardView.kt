package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.components.EntradaEscalonada
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel

private fun formatearMontoDash(valor: Double): String {
    val limpio = if (valor < 0.0) 0.0 else valor
    return if (limpio % 1.0 == 0.0) {
        limpio.toInt().toString()
    } else {
        "%.2f".format(limpio)
    }
}

@Composable
private fun MiniMetricaCristal(
    etiqueta: String,
    valor: String,
    colorValor: Color,
    fondoTarjeta: Color,
    brilloCristal: Color,
    borde: Color,
    tintaSecundaria: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    brilloCristal.copy(alpha = 0.85f),
                    borde.copy(alpha = 0.85f)
                )
            )
        ),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            fondoTarjeta.copy(alpha = 0.94f),
                            fondoTarjeta.copy(alpha = 0.82f)
                        )
                    )
                )
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = etiqueta,
                fontSize = 11.sp,
                color = tintaSecundaria,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = valor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colorValor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TarjetaDashCristal(
    titulo: String,
    valor: String,
    subtitulo: String,
    colorAcento: Color,
    fondoAcento: Color,
    icono: ImageVector,
    fondoTarjeta: Color,
    brilloCristal: Color,
    borde: Color,
    tintaPrincipal: Color,
    tintaSecundaria: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    brilloCristal.copy(alpha = 0.92f),
                    borde.copy(alpha = 0.88f)
                )
            )
        ),
        shadowElevation = 5.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            fondoTarjeta.copy(alpha = 0.95f),
                            fondoTarjeta.copy(alpha = 0.84f)
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                brilloCristal.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = titulo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tintaSecundaria,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        brilloCristal.copy(alpha = 0.55f),
                                        fondoAcento.copy(alpha = 0.95f)
                                    )
                                ),
                                shape = RoundedCornerShape(9.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icono,
                            contentDescription = null,
                            tint = colorAcento,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = valor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorAcento,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitulo,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tintaPrincipal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun DashboardView(
    productoViewModel: ProductoViewModel = viewModel()
) {
    val listaProductos by productoViewModel.productos.collectAsState()
    val historialVentas by productoViewModel.historialVentasFlow.collectAsState()
    val cuentasFiadas by productoViewModel.cuentasFiadas.collectAsState()

    var totalVentas = 0.0
    var articulosVendidos = 0
    for (venta in historialVentas) {
        totalVentas += venta.total
        articulosVendidos += venta.totalArticulos
    }
    val ticketPromedio = if (historialVentas.isNotEmpty()) totalVentas / historialVentas.size else 0.0

    var valorInventario = 0.0
    var unidadesTotales = 0
    var agotados = 0
    var stockBajo = 0
    val valorPorCategoria = mutableMapOf<String, Double>()

    for (prod in listaProductos) {
        val exist = prod.existencia.coerceAtLeast(0)
        unidadesTotales += exist
        if (exist == 0) agotados += 1
        if (exist <= 5) stockBajo += 1

        if (prod.precio > 0.0 && exist > 0) {
            val subtotalProd = prod.precio * exist
            valorInventario += subtotalProd
            val cat = prod.categoria.trim().ifEmpty { "General" }
            valorPorCategoria[cat] = (valorPorCategoria[cat] ?: 0.0) + subtotalProd
        }
    }

    var saldoFiado = 0.0
    var cuentasActivas = 0
    for (cuenta in cuentasFiadas) {
        if (cuenta.saldoPendiente > 0.0) {
            saldoFiado += cuenta.saldoPendiente
            cuentasActivas += 1
        }
    }

    val categoriasOrdenadas = valorPorCategoria.entries
        .sortedByDescending { it.value }
        .take(4)

    val fondoPantalla = colorResource(id = R.color.base_arena)
    val tarjeta = colorResource(id = R.color.superficie_lino)
    val brilloCristal = colorResource(id = R.color.superficie_lino)
    val campo = colorResource(id = R.color.superficie_piedra)
    val borde = colorResource(id = R.color.dock_borde)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val textoClaro = colorResource(id = R.color.superficie_lino)
    val naranja = colorResource(id = R.color.acento_primario)
    val naranjaFuerte = colorResource(id = R.color.acento_primario_fuerte)
    val naranjaVivo = colorResource(id = R.color.acento_primario_vivo)
    val naranjaSuave = colorResource(id = R.color.acento_primario_suave)
    val verde = colorResource(id = R.color.acento_verde)
    val verdeSuave = colorResource(id = R.color.acento_verde_suave)
    val ambar = colorResource(id = R.color.acento_ambar)
    val rojo = colorResource(id = R.color.estado_error)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EntradaEscalonada(indice = 0) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            brilloCristal.copy(alpha = 0.72f),
                            naranjaVivo.copy(alpha = 0.55f)
                        )
                    )
                ),
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    naranja.copy(alpha = 0.92f),
                                    naranjaFuerte.copy(alpha = 0.86f)
                                )
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        brilloCristal.copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Analytics,
                                contentDescription = null,
                                tint = textoClaro,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.dashboard_title),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textoClaro
                            )
                        }

                        Text(
                            text = "$${formatearMontoDash(totalVentas)}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = textoClaro
                        )

                        Text(
                            text = "${historialVentas.size} ventas · $articulosVendidos art. · Promedio $${formatearMontoDash(ticketPromedio)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textoClaro.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        EntradaEscalonada(indice = 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TarjetaDashCristal(
                    titulo = "Inventario",
                    valor = "$${formatearMontoDash(valorInventario)}",
                    subtitulo = "${listaProductos.size} prod. · $unidadesTotales pzas",
                    colorAcento = verde,
                    fondoAcento = verdeSuave,
                    icono = Icons.Outlined.Inventory2,
                    fondoTarjeta = tarjeta,
                    brilloCristal = brilloCristal,
                    borde = borde,
                    tintaPrincipal = tintaPrincipal,
                    tintaSecundaria = tintaSecundaria,
                    modifier = Modifier.weight(1f)
                )

                TarjetaDashCristal(
                    titulo = "Por cobrar",
                    valor = "$${formatearMontoDash(saldoFiado)}",
                    subtitulo = "$cuentasActivas clientes con deuda",
                    colorAcento = if (saldoFiado > 0.0) rojo else verde,
                    fondoAcento = if (saldoFiado > 0.0) naranjaSuave else verdeSuave,
                    icono = Icons.Outlined.PointOfSale,
                    fondoTarjeta = tarjeta,
                    brilloCristal = brilloCristal,
                    borde = borde,
                    tintaPrincipal = tintaPrincipal,
                    tintaSecundaria = tintaSecundaria,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        EntradaEscalonada(indice = 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniMetricaCristal(
                    etiqueta = "Stock bajo (≤5)",
                    valor = stockBajo.toString(),
                    colorValor = if (stockBajo > 0) ambar else verde,
                    fondoTarjeta = tarjeta,
                    brilloCristal = brilloCristal,
                    borde = borde,
                    tintaSecundaria = tintaSecundaria,
                    modifier = Modifier.weight(1f)
                )
                MiniMetricaCristal(
                    etiqueta = "Agotados",
                    valor = agotados.toString(),
                    colorValor = if (agotados > 0) rojo else verde,
                    fondoTarjeta = tarjeta,
                    brilloCristal = brilloCristal,
                    borde = borde,
                    tintaSecundaria = tintaSecundaria,
                    modifier = Modifier.weight(1f)
                )
                MiniMetricaCristal(
                    etiqueta = "Unidades",
                    valor = unidadesTotales.toString(),
                    colorValor = tintaPrincipal,
                    fondoTarjeta = tarjeta,
                    brilloCristal = brilloCristal,
                    borde = borde,
                    tintaSecundaria = tintaSecundaria,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        EntradaEscalonada(indice = 3) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            brilloCristal.copy(alpha = 0.94f),
                            borde.copy(alpha = 0.88f)
                        )
                    )
                ),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    tarjeta.copy(alpha = 0.95f),
                                    tarjeta.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Category,
                            contentDescription = null,
                            tint = naranja,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Valor de inventario por categoría",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = tintaPrincipal
                        )
                    }

                    if (categoriasOrdenadas.isEmpty()) {
                        Text(
                            text = "Aún no hay valor en inventario registrado.",
                            fontSize = 12.sp,
                            color = tintaSecundaria
                        )
                    } else {
                        for ((cat, montoCat) in categoriasOrdenadas) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(campo.copy(alpha = 0.88f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tintaPrincipal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$${formatearMontoDash(montoCat)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = naranja
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}