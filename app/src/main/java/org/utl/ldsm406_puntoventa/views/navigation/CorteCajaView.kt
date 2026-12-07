package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.components.EntradaEscalonada
import org.utl.ldsm406_puntoventa.data.producto.CorteCaja
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel

private val cortesCajaEnSesion = mutableStateListOf<CorteCaja>()
private var siguienteIdCorteEnSesion = 1

private fun fmtCorte(valor: Double): String {
    val absoluto = kotlin.math.abs(valor)
    val limpio = if (absoluto < 0.005) 0.0 else valor
    val signo = if (limpio < 0.0) "-" else ""
    val mag = kotlin.math.abs(limpio)
    val textoNumero = if (mag % 1.0 == 0.0) {
        mag.toInt().toString()
    } else {
        "%.2f".format(mag)
    }
    return "$signo$textoNumero"
}

@Composable
fun CorteCajaView(
    productoViewModel: ProductoViewModel = viewModel(),
    onVolver: (() -> Unit)? = null
) {
    val ventasHoy by productoViewModel.historialVentasFlow.collectAsState()
    val cuentasFiadas by productoViewModel.cuentasFiadas.collectAsState()

    var efectivoContadoTexto by remember { mutableStateOf("") }
    var notaCorte by remember { mutableStateOf("") }
    var mensajeCorte by remember { mutableStateOf("") }
    var revisionCortes by remember { mutableIntStateOf(0) }

    @Suppress("UNUSED_EXPRESSION")
    revisionCortes

    var totalEfectivo = 0.0
    var totalFiado = 0.0
    var totalArticulos = 0

    for (venta in ventasHoy) {
        totalArticulos += venta.totalArticulos
        if (venta.metodoPago.equals("Fiado", ignoreCase = true)) {
            totalFiado += venta.total
        } else {
            totalEfectivo += venta.total
        }
    }

    val totalVendido = totalEfectivo + totalFiado
    val totalTickets = ventasHoy.size

    var saldoPorCobrar = 0.0
    for (cuenta in cuentasFiadas) {
        if (cuenta.saldoPendiente > 0.0) {
            saldoPorCobrar += cuenta.saldoPendiente
        }
    }

    val tieneConteo = efectivoContadoTexto.trim().isNotEmpty()
    val efectivoContado = efectivoContadoTexto.trim().toDoubleOrNull() ?: 0.0
    val diferencia = efectivoContado - totalEfectivo

    val fondoPantalla = colorResource(id = R.color.base_arena)
    val tarjeta = colorResource(id = R.color.superficie_lino)
    val campo = colorResource(id = R.color.superficie_piedra)
    val borde = colorResource(id = R.color.borde_sutil)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val textoClaro = colorResource(id = R.color.superficie_lino)
    val naranja = colorResource(id = R.color.acento_primario)
    val naranjaSuave = colorResource(id = R.color.acento_primario_suave)
    val verde = colorResource(id = R.color.acento_verde)
    val verdeSuave = colorResource(id = R.color.acento_verde_suave)
    val rojo = colorResource(id = R.color.estado_error)

    val campoColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = tarjeta,
        unfocusedContainerColor = tarjeta,
        focusedBorderColor = naranja,
        unfocusedBorderColor = borde,
        focusedLabelColor = naranja,
        unfocusedLabelColor = tintaSecundaria,
        cursorColor = naranja,
        focusedTextColor = tintaPrincipal,
        unfocusedTextColor = tintaPrincipal
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EntradaEscalonada(indice = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (onVolver != null) {
                            IconButton(
                                onClick = onVolver,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = null,
                                    tint = tintaPrincipal
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Corte de caja",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = tintaPrincipal
                            )
                            Text(
                                text = "Cierre y cuadre de efectivo del turno",
                                fontSize = 12.sp,
                                color = tintaSecundaria
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = naranjaSuave,
                        border = BorderStroke(1.dp, naranja)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PointOfSale,
                                contentDescription = null,
                                tint = naranja,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "$totalTickets tickets",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = naranja
                            )
                        }
                    }
                }
            }
        }

        item {
            EntradaEscalonada(indice = 1) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, borde),
                    colors = CardDefaults.cardColors(containerColor = tarjeta),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Resumen del turno",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = tintaPrincipal
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Efectivo esperado en caja", fontSize = 13.sp, color = tintaSecundaria)
                            Text(
                                text = "$${fmtCorte(totalEfectivo)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = verde
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ventas a crédito (fiado)", fontSize = 13.sp, color = tintaSecundaria)
                            Text(
                                text = "$${fmtCorte(totalFiado)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = naranja
                            )
                        }

                        HorizontalDivider(color = borde, thickness = 0.8.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total vendido ($totalArticulos art.)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = tintaPrincipal
                            )
                            Text(
                                text = "$${fmtCorte(totalVendido)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = tintaPrincipal
                            )
                        }

                        if (saldoPorCobrar > 0.0) {
                            Text(
                                text = "Cartera total por cobrar acumulada: $${fmtCorte(saldoPorCobrar)}",
                                fontSize = 11.sp,
                                color = tintaSecundaria
                            )
                        }
                    }
                }
            }
        }

        item {
            EntradaEscalonada(indice = 2) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, borde),
                    colors = CardDefaults.cardColors(containerColor = tarjeta),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Conteo físico en caja",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = tintaPrincipal
                        )

                        OutlinedTextField(
                            value = efectivoContadoTexto,
                            onValueChange = {
                                efectivoContadoTexto = it
                                mensajeCorte = ""
                            },
                            label = { Text("Efectivo contado ($)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = campoColors,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    efectivoContadoTexto = fmtCorte(totalEfectivo)
                                    mensajeCorte = ""
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, verde)
                            ) {
                                Text("Igualar efectivo", color = verde, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            if (efectivoContadoTexto.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        efectivoContadoTexto = ""
                                        mensajeCorte = ""
                                    }
                                ) {
                                    Text("Limpiar", color = tintaSecundaria, fontSize = 12.sp)
                                }
                            }
                        }

                        if (tieneConteo) {
                            val esExacto = kotlin.math.abs(diferencia) < 0.005
                            val esSobrante = diferencia > 0.005
                            val colorDif = when {
                                esExacto -> verde
                                esSobrante -> naranja
                                else -> rojo
                            }
                            val fondoDif = when {
                                esExacto -> verdeSuave
                                else -> naranjaSuave
                            }
                            val etiquetaDif = when {
                                esExacto -> "Cuadre exacto ($0)"
                                esSobrante -> "Sobrante: +$${fmtCorte(diferencia)}"
                                else -> "Faltante: -$${fmtCorte(kotlin.math.abs(diferencia))}"
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = fondoDif,
                                border = BorderStroke(1.dp, colorDif.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = etiquetaDif,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorDif,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = notaCorte,
                            onValueChange = { notaCorte = it },
                            label = { Text("Nota de cierre (opcional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = campoColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (!tieneConteo || (efectivoContadoTexto.trim().toDoubleOrNull() == null)) {
                                    mensajeCorte = "Ingresa el monto de efectivo contado"
                                    return@Button
                                }
                                if (efectivoContado < 0.0) {
                                    mensajeCorte = "El monto contado no puede ser negativo"
                                    return@Button
                                }

                                val nuevoCorte = CorteCaja(
                                    id = siguienteIdCorteEnSesion,
                                    totalTickets = totalTickets,
                                    totalArticulos = totalArticulos,
                                    totalEfectivo = totalEfectivo,
                                    totalFiado = totalFiado,
                                    totalVendido = totalVendido,
                                    efectivoContado = efectivoContado,
                                    diferencia = diferencia,
                                    nota = notaCorte.trim()
                                )
                                cortesCajaEnSesion.add(0, nuevoCorte)
                                siguienteIdCorteEnSesion += 1
                                revisionCortes += 1
                                notaCorte = ""
                                mensajeCorte = "Corte #${nuevoCorte.id} guardado"
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = naranja,
                                contentColor = textoClaro
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("Registrar corte de caja", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = mensajeCorte.isNotEmpty()) {
                val esAvisoError = mensajeCorte.contains("Ingresa") || mensajeCorte.contains("negativo")
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (esAvisoError) naranjaSuave else verdeSuave,
                    border = BorderStroke(1.dp, if (esAvisoError) rojo else verde),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (esAvisoError) Icons.Outlined.ReceiptLong else Icons.Outlined.CheckCircleOutline,
                            contentDescription = null,
                            tint = if (esAvisoError) rojo else verde,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = mensajeCorte,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (esAvisoError) rojo else verde
                        )
                    }
                }
            }
        }

        if (cortesCajaEnSesion.isNotEmpty()) {
            item {
                Text(
                    text = "Cortes registrados (${cortesCajaEnSesion.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tintaSecundaria
                )
            }

            items(
                count = cortesCajaEnSesion.size,
                key = { index -> cortesCajaEnSesion[index].id }
            ) { idx ->
                val corte = cortesCajaEnSesion[idx]
                val difAbs = kotlin.math.abs(corte.diferencia)
                val colorEstado = when {
                    difAbs < 0.005 -> verde
                    corte.diferencia > 0.0 -> naranja
                    else -> rojo
                }
                val textoEstado = when {
                    difAbs < 0.005 -> "Exacto"
                    corte.diferencia > 0.0 -> "+$${fmtCorte(corte.diferencia)}"
                    else -> "-$${fmtCorte(difAbs)}"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, borde),
                    colors = CardDefaults.cardColors(containerColor = tarjeta),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Corte #${corte.id} · ${corte.fechaHora}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = tintaPrincipal
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = campo
                            ) {
                                Text(
                                    text = textoEstado,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorEstado,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "Efectivo esp.: $${fmtCorte(corte.totalEfectivo)} · Contado: $${fmtCorte(corte.efectivoContado)} · Fiado: $${fmtCorte(corte.totalFiado)}",
                            fontSize = 11.sp,
                            color = tintaSecundaria
                        )
                        if (corte.nota.isNotBlank()) {
                            Text(
                                text = "Nota: ${corte.nota}",
                                fontSize = 11.sp,
                                color = tintaPrincipal,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}