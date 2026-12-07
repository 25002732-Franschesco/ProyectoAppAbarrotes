package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.components.EntradaEscalonada
import org.utl.ldsm406_puntoventa.data.producto.ItemCarrito
import org.utl.ldsm406_puntoventa.data.producto.Producto
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel

private data class CuentaFiadaLocal(
    val id: Int,
    val cliente: String,
    val detalleProductos: String,
    val totalOriginal: Double,
    val saldoPendiente: Double
)

private data class TicketCobrado(
    val metodoPago: String,
    val cliente: String,
    val subtotal: Double,
    val descuento: Double,
    val totalCobrado: Double,
    val pagoCliente: Double,
    val cambio: Double,
    val articulos: Int
)

private fun formatearMonto(valor: Double): String {
    val limpio = if (valor < 0.0) 0.0 else valor
    return if (limpio % 1.0 == 0.0) {
        limpio.toInt().toString()
    } else {
        "%.2f".format(limpio)
    }
}

@Composable
private fun TarjetaCristalCaja(
    fondoTarjeta: Color,
    brilloCristal: Color,
    borde: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            fondoTarjeta.copy(alpha = 0.95f),
                            fondoTarjeta.copy(alpha = 0.85f)
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content
            )
        }
    }
}

@Composable
fun VentasView(
    productoViewModel: ProductoViewModel = viewModel(),
    pestanaInicial: Int = 0 // 0 = Caja, 1 = Fiados
) {
    val listaProductos by productoViewModel.productos.collectAsState()
    val historial = productoViewModel.historialVentas
    val cuentasVm by productoViewModel.cuentasFiadas.collectAsState()

    var vistaActiva by remember(pestanaInicial) { mutableStateOf(pestanaInicial) }
    var pasoCaja by remember { mutableStateOf(0) } // 0 = Agregar, 1 = Pago
    var textoBuscar by remember { mutableStateOf("") }
    var buscarClienteFiado by remember { mutableStateOf("") }
    var soloConDeuda by remember { mutableStateOf(true) }

    var carrito by remember { mutableStateOf(listOf<ItemCarrito>()) }
    var pagoTexto by remember { mutableStateOf("") }
    var descuento by remember { mutableStateOf(0.0) }
    var metodoPago by remember { mutableStateOf("Efectivo") } // "Efectivo" o "Fiado"
    var nombreClienteFiado by remember { mutableStateOf("") }
    var cuentasLocales by remember { mutableStateOf(listOf<CuentaFiadaLocal>()) }
    var siguienteIdFiado by remember { mutableStateOf(1) }
    var mensaje by remember { mutableStateOf("") }
    var ultimoTicket by remember { mutableStateOf<TicketCobrado?>(null) }

    var cuentaAbono by remember { mutableStateOf<CuentaFiadaLocal?>(null) }
    var montoAbonoTexto by remember { mutableStateOf("") }

    val cuentasVisibles = remember(cuentasVm, cuentasLocales) {
        if (cuentasVm.isNotEmpty() || cuentasLocales.isEmpty()) {
            cuentasVm.map { c ->
                CuentaFiadaLocal(
                    id = c.id,
                    cliente = c.cliente,
                    detalleProductos = c.detalleProductos,
                    totalOriginal = c.totalOriginal,
                    saldoPendiente = c.saldoPendiente
                )
            }
        } else {
            cuentasLocales
        }
    }

    val cuentasFiltradas = remember(cuentasVisibles, buscarClienteFiado, soloConDeuda) {
        val consultaCliente = buscarClienteFiado.trim().lowercase()
        cuentasVisibles.filter { cuenta ->
            val pasaDeuda = if (soloConDeuda) cuenta.saldoPendiente > 0.0 else true
            val pasaNombre = consultaCliente.isEmpty() || cuenta.cliente.lowercase().contains(consultaCliente)
            pasaDeuda && pasaNombre
        }
    }

    var subtotal = 0.0
    var totalArticulos = 0
    for (item in carrito) {
        subtotal += item.producto.precio * item.cantidad
        totalArticulos += item.cantidad
    }

    val descuentoAplicado = if (descuento > subtotal) subtotal else descuento
    val total = if (subtotal - descuentoAplicado > 0.0) subtotal - descuentoAplicado else 0.0

    var totalCobradoSesion = 0.0
    for (venta in historial) {
        totalCobradoSesion += venta.total
    }

    var totalPorCobrar = 0.0
    var clientesConSaldo = 0
    for (cuenta in cuentasVisibles) {
        if (cuenta.saldoPendiente > 0.0) {
            totalPorCobrar += cuenta.saldoPendiente
            clientesConSaldo += 1
        }
    }

    val tienePagoIngresado = pagoTexto.trim().isNotEmpty()
    val pagoCliente = pagoTexto.toDoubleOrNull() ?: 0.0

    val pagoInsuficiente = metodoPago == "Efectivo" && total > 0.0 && tienePagoIngresado && pagoCliente < total
    val faltante = if (pagoInsuficiente) total - pagoCliente else 0.0
    val cambio = if (metodoPago == "Efectivo" && pagoCliente >= total && total > 0.0) pagoCliente - total else 0.0

    val billetesRapidos = listOf(20.0, 50.0, 100.0, 200.0, 500.0)
    val descuentosRapidos = listOf(0.0, 5.0, 10.0, 20.0)

    val fondoPantalla = colorResource(id = R.color.base_arena)
    val tarjeta = colorResource(id = R.color.superficie_lino)
    val brilloCristal = colorResource(id = R.color.superficie_lino)
    val campo = colorResource(id = R.color.superficie_piedra)
    val borde = colorResource(id = R.color.dock_borde)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val textoClaro = colorResource(id = R.color.superficie_lino)
    val naranja = colorResource(id = R.color.acento_primario)
    val naranjaSuave = colorResource(id = R.color.acento_primario_suave)
    val verde = colorResource(id = R.color.acento_verde)
    val verdeSuave = colorResource(id = R.color.acento_verde_suave)
    val rojo = colorResource(id = R.color.estado_error)

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = campo.copy(alpha = 0.88f),
        labelColor = tintaPrincipal,
        selectedContainerColor = naranja,
        selectedLabelColor = textoClaro
    )

    val campoColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = tarjeta.copy(alpha = 0.94f),
        unfocusedContainerColor = tarjeta.copy(alpha = 0.82f),
        focusedBorderColor = naranja,
        unfocusedBorderColor = borde,
        focusedLabelColor = naranja,
        unfocusedLabelColor = tintaSecundaria,
        cursorColor = naranja,
        focusedTextColor = tintaPrincipal,
        unfocusedTextColor = tintaPrincipal
    )

    fun sumarBillete(monto: Double) {
        val actual = pagoTexto.toDoubleOrNull() ?: 0.0
        pagoTexto = formatearMonto(actual + monto)
    }

    fun agregarUnidad(prod: Producto) {
        mensaje = ""
        ultimoTicket = null
        if (prod.existencia <= 0) {
            mensaje = "Sin existencia disponible de ${prod.nombre}"
            return
        }
        val nuevaLista = mutableListOf<ItemCarrito>()
        var encontrado = false
        for (item in carrito) {
            if (item.producto.id == prod.id) {
                encontrado = true
                if (item.cantidad < prod.existencia) {
                    nuevaLista.add(item.copy(cantidad = item.cantidad + 1))
                } else {
                    nuevaLista.add(item)
                    mensaje = "Stock máximo alcanzado en ${prod.nombre}"
                }
            } else {
                nuevaLista.add(item)
            }
        }
        if (!encontrado) {
            nuevaLista.add(ItemCarrito(producto = prod, cantidad = 1))
        }
        carrito = nuevaLista
    }

    fun quitarUnidad(prodId: Int) {
        mensaje = ""
        val nuevaLista = mutableListOf<ItemCarrito>()
        for (item in carrito) {
            if (item.producto.id == prodId) {
                val nuevaCant = item.cantidad - 1
                if (nuevaCant > 0) {
                    nuevaLista.add(item.copy(cantidad = nuevaCant))
                }
            } else {
                nuevaLista.add(item)
            }
        }
        carrito = nuevaLista
        if (carrito.isEmpty()) {
            pasoCaja = 0
        }
    }

    fun aplicarAbonoACuenta(cuentaId: Int, montoAbonar: Double) {
        if (montoAbonar <= 0.0) {
            mensaje = "Escribe un monto mayor a 0"
            return
        }
        val actualizadas = cuentasVisibles.map { c ->
            if (c.id == cuentaId) {
                val restante = if (c.saldoPendiente - montoAbonar > 0.0) c.saldoPendiente - montoAbonar else 0.0
                c.copy(saldoPendiente = restante)
            } else {
                c
            }
        }
        cuentasLocales = actualizadas

        val entidadOriginal = cuentasVm.find { it.id == cuentaId }
        if (entidadOriginal != null) {
            try {
                productoViewModel.abonarCuentaFiada(entidadOriginal, montoAbonar)
            } catch (_: Throwable) {
            }
        }

        cuentaAbono = null
        montoAbonoTexto = ""
        mensaje = "Abono registrado ($${formatearMonto(montoAbonar)})"
    }

    val consulta = textoBuscar.trim().lowercase()
    val productosFiltrados = mutableListOf<Producto>()
    for (prod in listaProductos) {
        if (consulta.isEmpty() ||
            prod.nombre.lowercase().contains(consulta) ||
            prod.categoria.lowercase().contains(consulta)
        ) {
            productosFiltrados.add(prod)
        }
    }

    if (cuentaAbono != null) {
        val actualCuenta = cuentaAbono!!
        AlertDialog(
            onDismissRequest = {
                cuentaAbono = null
                montoAbonoTexto = ""
            },
            containerColor = tarjeta.copy(alpha = 0.97f),
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Abonar · ${actualCuenta.cliente}",
                    fontWeight = FontWeight.Bold,
                    color = tintaPrincipal
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Debe actualmente: $${formatearMonto(actualCuenta.saldoPendiente)}",
                        fontWeight = FontWeight.Bold,
                        color = rojo
                    )
                    Text(
                        text = actualCuenta.detalleProductos,
                        fontSize = 12.sp,
                        color = tintaSecundaria
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (rapido in listOf(10.0, 20.0, 50.0, 100.0)) {
                            if (rapido < actualCuenta.saldoPendiente) {
                                OutlinedButton(
                                    onClick = { aplicarAbonoACuenta(actualCuenta.id, rapido) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, borde),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("+$${rapido.toInt()}", color = naranja, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Button(
                            onClick = { aplicarAbonoACuenta(actualCuenta.id, actualCuenta.saldoPendiente) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = verde, contentColor = textoClaro),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Saldar todo", fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedTextField(
                        value = montoAbonoTexto,
                        onValueChange = { montoAbonoTexto = it },
                        label = { Text("Monto a abonar") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = campoColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val monto = montoAbonoTexto.trim().toDoubleOrNull() ?: 0.0
                        aplicarAbonoACuenta(actualCuenta.id, monto)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = naranja, contentColor = textoClaro)
                ) {
                    Text("Abonar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        cuentaAbono = null
                        montoAbonoTexto = ""
                    }
                ) {
                    Text("Cancelar", color = tintaSecundaria)
                }
            }
        )
    }

    if (ultimoTicket != null) {
        val tk = ultimoTicket!!
        AlertDialog(
            onDismissRequest = { ultimoTicket = null },
            containerColor = tarjeta.copy(alpha = 0.97f),
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = if (tk.metodoPago == "Fiado") "Fiado anotado" else "Venta cobrada en efectivo",
                    fontWeight = FontWeight.Bold,
                    color = if (tk.metodoPago == "Fiado") naranja else verde
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (tk.metodoPago == "Fiado") {
                        Text("Cliente: ${tk.cliente}", color = tintaPrincipal, fontWeight = FontWeight.Bold)
                    }
                    Text("Artículos: ${tk.articulos}", color = tintaPrincipal, fontWeight = FontWeight.Medium)
                    Text("Subtotal: $${formatearMonto(tk.subtotal)}", color = tintaSecundaria)
                    if (tk.descuento > 0.0) {
                        Text("Descuento: -$${formatearMonto(tk.descuento)}", color = naranja, fontWeight = FontWeight.Bold)
                    }
                    Text("Total: $${formatearMonto(tk.totalCobrado)}", color = tintaPrincipal, fontWeight = FontWeight.Bold)
                    if (tk.metodoPago == "Efectivo") {
                        Text("Pagó: $${formatearMonto(tk.pagoCliente)}", color = tintaSecundaria)
                        Text("Cambio: $${formatearMonto(tk.cambio)}", color = verde, fontWeight = FontWeight.Bold)
                    } else {
                        Text("Abono inicial: $${formatearMonto(tk.pagoCliente)}", color = verde, fontWeight = FontWeight.Bold)
                        val saldoRestante = if (tk.totalCobrado - tk.pagoCliente > 0.0) tk.totalCobrado - tk.pagoCliente else 0.0
                        Text("Queda a deber: $${formatearMonto(saldoRestante)}", color = rojo, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { ultimoTicket = null },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = naranja, contentColor = textoClaro)
                ) {
                    Text("Listo", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EntradaEscalonada(indice = 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (vistaActiva == 0) "Caja" else "Fiados",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = tintaPrincipal
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                brilloCristal.copy(alpha = 0.85f),
                                naranja.copy(alpha = 0.35f)
                            )
                        )
                    ),
                    shadowElevation = 3.dp,
                    modifier = Modifier.animateContentSize()
                ) {
                    Text(
                        text = if (vistaActiva == 0) {
                            "$totalArticulos art. · $${formatearMonto(totalCobradoSesion)}"
                        } else {
                            "$clientesConSaldo con deuda · $${formatearMonto(totalPorCobrar)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = naranja,
                        modifier = Modifier
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        brilloCristal.copy(alpha = 0.55f),
                                        naranjaSuave.copy(alpha = 0.92f)
                                    )
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        EntradaEscalonada(indice = 1) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            brilloCristal.copy(alpha = 0.92f),
                            borde.copy(alpha = 0.85f)
                        )
                    )
                ),
                shadowElevation = 5.dp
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
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val enCaja = vistaActiva == 0
                    Button(
                        onClick = { vistaActiva = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (enCaja) naranja else Color.Transparent,
                            contentColor = if (enCaja) textoClaro else tintaPrincipal
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (enCaja) 3.dp else 0.dp)
                    ) {
                        Text("Caja", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { vistaActiva = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!enCaja) verde else Color.Transparent,
                            contentColor = if (!enCaja) textoClaro else tintaPrincipal
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (!enCaja) 3.dp else 0.dp)
                    ) {
                        Text("Fiados ($clientesConSaldo)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        AnimatedVisibility(visible = mensaje.isNotEmpty()) {
            val esError = mensaje.contains("Sin") ||
                    mensaje.contains("menor") ||
                    mensaje.contains("Agrega") ||
                    mensaje.contains("Escribe") ||
                    mensaje.contains("nombre") ||
                    mensaje.contains("Revisa")
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (esError) naranjaSuave.copy(alpha = 0.9f) else verdeSuave.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, if (esError) rojo.copy(alpha = 0.55f) else verde.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (esError) rojo else verde,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        AnimatedContent(
            targetState = vistaActiva,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "vistaCajaFiados",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { modo ->
            if (modo == 1) {
                TarjetaCristalCaja(
                    fondoTarjeta = tarjeta,
                    brilloCristal = brilloCristal,
                    borde = borde,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Por cobrar",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = tintaPrincipal
                        )
                        Text(
                            text = "$${formatearMonto(totalPorCobrar)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = rojo
                        )
                    }

                    OutlinedTextField(
                        value = buscarClienteFiado,
                        onValueChange = { buscarClienteFiado = it },
                        label = { Text("Buscar cliente...") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = verde)
                        },
                        trailingIcon = if (buscarClienteFiado.isNotEmpty()) {
                            {
                                IconButton(onClick = { buscarClienteFiado = "" }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = null, tint = tintaSecundaria)
                                }
                            }
                        } else {
                            null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = campoColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = soloConDeuda,
                            onClick = { soloConDeuda = true },
                            label = { Text("Con deuda") },
                            colors = chipColors
                        )
                        FilterChip(
                            selected = !soloConDeuda,
                            onClick = { soloConDeuda = false },
                            label = { Text("Todas") },
                            colors = chipColors
                        )
                    }

                    if (cuentasFiltradas.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (cuentasVisibles.isEmpty()) {
                                    "Nadie tiene cuenta de fiado registrada."
                                } else {
                                    "No hay cuentas que coincidan con el filtro."
                                },
                                color = tintaSecundaria,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                count = cuentasFiltradas.size,
                                key = { index -> cuentasFiltradas[index].id }
                            ) { i ->
                                val cuenta = cuentasFiltradas[i]
                                val saldada = cuenta.saldoPendiente <= 0.0

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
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
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize()
                                        .animateItem(
                                            fadeInSpec = tween(200),
                                            fadeOutSpec = tween(150),
                                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .background(campo.copy(alpha = 0.88f))
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = cuenta.cliente,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = tintaPrincipal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (saldada) "Saldada" else "Debe $${formatearMonto(cuenta.saldoPendiente)}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (saldada) verde else rojo,
                                                modifier = Modifier
                                                    .background(
                                                        if (saldada) verdeSuave else naranjaSuave,
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }

                                        Text(
                                            text = cuenta.detalleProductos,
                                            fontSize = 12.sp,
                                            color = tintaSecundaria
                                        )

                                        Text(
                                            text = "Total original: $${formatearMonto(cuenta.totalOriginal)}",
                                            fontSize = 11.sp,
                                            color = tintaSecundaria
                                        )

                                        if (!saldada) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        montoAbonoTexto = ""
                                                        cuentaAbono = cuenta
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, naranja)
                                                ) {
                                                    Text("Abonar", color = naranja, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }

                                                Button(
                                                    onClick = {
                                                        aplicarAbonoACuenta(cuenta.id, cuenta.saldoPendiente)
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = verde,
                                                        contentColor = textoClaro
                                                    )
                                                ) {
                                                    Text("Saldar de una", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = pasoCaja == 0,
                            onClick = { pasoCaja = 0 },
                            label = { Text("1. Agregar") },
                            colors = chipColors
                        )
                        FilterChip(
                            selected = pasoCaja == 1,
                            onClick = {
                                if (carrito.isNotEmpty()) {
                                    pasoCaja = 1
                                } else {
                                    mensaje = "Agrega al menos un producto"
                                }
                            },
                            label = { Text("2. Pago ($totalArticulos)") },
                            colors = chipColors
                        )
                    }

                    AnimatedContent(
                        targetState = pasoCaja,
                        transitionSpec = {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        },
                        label = "pasoCajaAnimado",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { paso ->
                        if (paso == 0) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = textoBuscar,
                                    onValueChange = { textoBuscar = it },
                                    label = { Text("Buscar producto...") },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Search, contentDescription = null, tint = naranja)
                                    },
                                    trailingIcon = if (textoBuscar.isNotEmpty()) {
                                        {
                                            IconButton(onClick = { textoBuscar = "" }) {
                                                Icon(Icons.Outlined.Clear, contentDescription = null, tint = tintaSecundaria)
                                            }
                                        }
                                    } else {
                                        null
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = campoColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                TarjetaCristalCaja(
                                    fondoTarjeta = tarjeta,
                                    brilloCristal = brilloCristal,
                                    borde = borde,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(
                                            count = productosFiltrados.size,
                                            key = { index -> productosFiltrados[index].id }
                                        ) { i ->
                                            val prod = productosFiltrados[i]
                                            var cantEnCarrito = 0
                                            for (item in carrito) {
                                                if (item.producto.id == prod.id) {
                                                    cantEnCarrito = item.cantidad
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .animateItem(
                                                        fadeInSpec = tween(180),
                                                        fadeOutSpec = tween(140),
                                                        placementSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                                    )
                                                    .padding(vertical = 3.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = prod.nombre,
                                                        fontWeight = FontWeight.Bold,
                                                        color = tintaPrincipal,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "$${formatearMonto(prod.precio)} · Stock ${prod.existencia}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = tintaSecundaria
                                                    )
                                                }

                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (cantEnCarrito > 0) {
                                                        OutlinedButton(
                                                            onClick = { quitarUnidad(prod.id) },
                                                            modifier = Modifier.size(32.dp),
                                                            shape = RoundedCornerShape(10.dp),
                                                            border = BorderStroke(1.dp, borde),
                                                            contentPadding = PaddingValues(0.dp)
                                                        ) {
                                                            Text("-", fontWeight = FontWeight.Bold, color = tintaPrincipal)
                                                        }
                                                        Text(
                                                            text = "$cantEnCarrito",
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = verde,
                                                            modifier = Modifier.padding(horizontal = 2.dp)
                                                        )
                                                        OutlinedButton(
                                                            onClick = { agregarUnidad(prod) },
                                                            modifier = Modifier.size(32.dp),
                                                            shape = RoundedCornerShape(10.dp),
                                                            border = BorderStroke(1.dp, naranja),
                                                            contentPadding = PaddingValues(0.dp)
                                                        ) {
                                                            Text("+", fontWeight = FontWeight.Bold, color = naranja)
                                                        }
                                                    } else {
                                                        Button(
                                                            onClick = { agregarUnidad(prod) },
                                                            shape = RoundedCornerShape(12.dp),
                                                            colors = ButtonDefaults.buttonColors(
                                                                containerColor = naranjaSuave,
                                                                contentColor = naranja
                                                            ),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                            modifier = Modifier.height(34.dp)
                                                        ) {
                                                            Text("Agregar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Surface(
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
                                    shadowElevation = 5.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(
                                                        tarjeta.copy(alpha = 0.95f),
                                                        tarjeta.copy(alpha = 0.84f)
                                                    )
                                                )
                                            )
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "$totalArticulos en carrito",
                                                fontSize = 12.sp,
                                                color = tintaSecundaria
                                            )
                                            Text(
                                                text = "$${formatearMonto(total)}",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = naranja
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (carrito.isNotEmpty()) {
                                                TextButton(
                                                    onClick = {
                                                        carrito = emptyList()
                                                        pagoTexto = ""
                                                        descuento = 0.0
                                                        mensaje = ""
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                                ) {
                                                    Text("Vaciar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = rojo)
                                                }
                                            }
                                            Button(
                                                onClick = {
                                                    if (carrito.isNotEmpty()) {
                                                        pasoCaja = 1
                                                    } else {
                                                        mensaje = "Agrega al menos un producto"
                                                    }
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = naranja,
                                                    contentColor = textoClaro
                                                )
                                            ) {
                                                Text("Ir a pago", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                item {
                                    TarjetaCristalCaja(
                                        fondoTarjeta = tarjeta,
                                        brilloCristal = brilloCristal,
                                        borde = borde,
                                        modifier = Modifier.animateContentSize()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Detalle a cobrar ($totalArticulos art.)",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = tintaPrincipal
                                            )
                                            TextButton(
                                                onClick = { pasoCaja = 0 },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                            ) {
                                                Text("Editar en Agregar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = naranja)
                                            }
                                        }

                                        for (i in carrito.indices) {
                                            val item = carrito[i]
                                            val subItem = item.producto.precio * item.cantidad
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(campo.copy(alpha = 0.88f), RoundedCornerShape(12.dp))
                                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${item.cantidad}x ${item.producto.nombre}",
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.sp,
                                                    color = tintaPrincipal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "$${formatearMonto(subItem)}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = tintaPrincipal
                                                )
                                            }
                                        }
                                    }
                                }

                                item {
                                    TarjetaCristalCaja(
                                        fondoTarjeta = tarjeta,
                                        brilloCristal = brilloCristal,
                                        borde = borde,
                                        modifier = Modifier.animateContentSize()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            for (m in listOf("Efectivo", "Fiado")) {
                                                FilterChip(
                                                    selected = metodoPago == m,
                                                    onClick = { metodoPago = m },
                                                    label = { Text(m) },
                                                    colors = chipColors
                                                )
                                            }
                                        }

                                        AnimatedVisibility(visible = metodoPago == "Fiado") {
                                            OutlinedTextField(
                                                value = nombreClienteFiado,
                                                onValueChange = { nombreClienteFiado = it },
                                                label = { Text("Nombre del cliente que fía") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = campoColors,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        if (subtotal > 0.0) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Desc:",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = tintaSecundaria
                                                )
                                                for (d in descuentosRapidos) {
                                                    FilterChip(
                                                        selected = descuento == d,
                                                        onClick = { descuento = d },
                                                        label = { Text(if (d == 0.0) "$0" else "-$${d.toInt()}") },
                                                        colors = chipColors
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Total ($metodoPago)",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = tintaPrincipal
                                                )
                                                if (descuentoAplicado > 0.0) {
                                                    Text(
                                                        text = "Sub $${formatearMonto(subtotal)} · Desc -$${formatearMonto(descuentoAplicado)}",
                                                        fontSize = 11.sp,
                                                        color = tintaSecundaria
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "$${formatearMonto(total)}",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = naranja
                                            )
                                        }

                                        OutlinedTextField(
                                            value = pagoTexto,
                                            onValueChange = { pagoTexto = it },
                                            label = {
                                                Text(if (metodoPago == "Efectivo") "Pago del cliente" else "Abono inicial (opcional)")
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = campoColors,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        if (total > 0.0 && metodoPago == "Efectivo") {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                FilterChip(
                                                    selected = false,
                                                    onClick = { pagoTexto = formatearMonto(total) },
                                                    label = { Text("Exacto") },
                                                    colors = chipColors
                                                )
                                                for (i in billetesRapidos.indices) {
                                                    val billete = billetesRapidos[i]
                                                    FilterChip(
                                                        selected = false,
                                                        onClick = { sumarBillete(billete) },
                                                        label = { Text("+$${billete.toInt()}") },
                                                        colors = chipColors
                                                    )
                                                }
                                                if (pagoTexto.isNotEmpty()) {
                                                    FilterChip(
                                                        selected = false,
                                                        onClick = { pagoTexto = "" },
                                                        label = { Text("Borrar") },
                                                        colors = chipColors
                                                    )
                                                }
                                            }
                                        }

                                        if (pagoInsuficiente) {
                                            Text(
                                                text = "Faltan $${formatearMonto(faltante)}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = rojo
                                            )
                                        } else if (metodoPago == "Efectivo") {
                                            Text(
                                                text = "Cambio: $${formatearMonto(cambio)}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = verde
                                            )
                                        } else {
                                            val abonoInicial = if (pagoCliente > total) total else pagoCliente
                                            val deudaInicial = if (total - abonoInicial > 0.0) total - abonoInicial else 0.0
                                            Text(
                                                text = "Quedará a deber: $${formatearMonto(deudaInicial)}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = rojo
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                if (carrito.isEmpty()) {
                                                    mensaje = "Agrega al menos un producto"
                                                    return@Button
                                                }
                                                if (metodoPago == "Fiado") {
                                                    val clienteLimpio = nombreClienteFiado.trim()
                                                    if (clienteLimpio.isEmpty()) {
                                                        mensaje = "Escribe el nombre del cliente que fía"
                                                        return@Button
                                                    }
                                                    val abonoInicial = if (pagoCliente > total) total else pagoCliente
                                                    val deudaInicial = if (total - abonoInicial > 0.0) total - abonoInicial else 0.0

                                                    productoViewModel.registrarVenta(carrito) { ok ->
                                                        if (ok) {
                                                            val resumenProd = carrito.joinToString(", ") {
                                                                "${it.cantidad}x ${it.producto.nombre}"
                                                            }
                                                            val nuevaCuenta = CuentaFiadaLocal(
                                                                id = siguienteIdFiado,
                                                                cliente = clienteLimpio,
                                                                detalleProductos = resumenProd,
                                                                totalOriginal = total,
                                                                saldoPendiente = deudaInicial
                                                            )
                                                            siguienteIdFiado += 1
                                                            cuentasLocales = listOf(nuevaCuenta) + cuentasLocales

                                                            ultimoTicket = TicketCobrado(
                                                                metodoPago = "Fiado",
                                                                cliente = clienteLimpio,
                                                                subtotal = subtotal,
                                                                descuento = descuentoAplicado,
                                                                totalCobrado = total,
                                                                pagoCliente = abonoInicial,
                                                                cambio = 0.0,
                                                                articulos = totalArticulos
                                                            )
                                                            carrito = emptyList()
                                                            pagoTexto = ""
                                                            descuento = 0.0
                                                            nombreClienteFiado = ""
                                                            mensaje = ""
                                                            pasoCaja = 0
                                                        } else {
                                                            mensaje = "Revisa existencias antes de anotar el fiado"
                                                        }
                                                    }
                                                } else {
                                                    if (total > 0.0 && (!tienePagoIngresado || pagoCliente < total)) {
                                                        mensaje = if (!tienePagoIngresado) {
                                                            "Escribe con cuánto paga el cliente"
                                                        } else {
                                                            "El pago es menor al total (faltan $${formatearMonto(faltante)})"
                                                        }
                                                        return@Button
                                                    }

                                                    productoViewModel.registrarVenta(carrito) { ok ->
                                                        if (ok) {
                                                            ultimoTicket = TicketCobrado(
                                                                metodoPago = "Efectivo",
                                                                cliente = "",
                                                                subtotal = subtotal,
                                                                descuento = descuentoAplicado,
                                                                totalCobrado = total,
                                                                pagoCliente = pagoCliente,
                                                                cambio = cambio,
                                                                articulos = totalArticulos
                                                            )
                                                            carrito = emptyList()
                                                            pagoTexto = ""
                                                            descuento = 0.0
                                                            mensaje = ""
                                                            pasoCaja = 0
                                                        } else {
                                                            mensaje = "Revisa existencias antes de cobrar"
                                                        }
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (metodoPago == "Fiado") verde else naranja,
                                                contentColor = textoClaro
                                            ),
                                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                        ) {
                                            Text(
                                                text = if (metodoPago == "Fiado") {
                                                    "Anotar fiado · $${formatearMonto(total)}"
                                                } else {
                                                    "Cobrar · $${formatearMonto(total)}"
                                                },
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}