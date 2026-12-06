package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.ItemCarrito
import org.utl.ldsm406_puntoventa.data.producto.Producto
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel

@Composable
fun VentasView(
    productoViewModel: ProductoViewModel = viewModel()
) {
    val listaProductos by productoViewModel.productos.collectAsState()
    val historial = productoViewModel.historialVentas

    var carrito by remember { mutableStateOf(listOf<ItemCarrito>()) }
    var pagoTexto by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    var total = 0.0
    var totalArticulos = 0
    for (item in carrito) {
        total = total + (item.producto.precio * item.cantidad)
        totalArticulos = totalArticulos + item.cantidad
    }

    var totalCobradoSesion = 0.0
    for (venta in historial) {
        totalCobradoSesion = totalCobradoSesion + venta.total
    }

    val pagoCliente = pagoTexto.toDoubleOrNull() ?: 0.0
    val cambio = if (pagoCliente >= total && total > 0.0) pagoCliente - total else 0.0

    fun agregarAlCarrito(prod: Producto) {
        mensaje = ""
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
                    mensaje = "Ya alcanzaste el stock máximo de ${prod.nombre}"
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

    fun cambiarCantidad(prodId: Int, delta: Int) {
        mensaje = ""
        val nuevaLista = mutableListOf<ItemCarrito>()

        for (item in carrito) {
            if (item.producto.id == prodId) {
                val nuevaCant = item.cantidad + delta
                if (nuevaCant > 0 && nuevaCant <= item.producto.existencia) {
                    nuevaLista.add(item.copy(cantidad = nuevaCant))
                } else if (nuevaCant > item.producto.existencia) {
                    nuevaLista.add(item)
                    mensaje = "No hay más existencia de ${item.producto.nombre}"
                }
            } else {
                nuevaLista.add(item)
            }
        }

        carrito = nuevaLista
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(id = R.color.crema_1))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colorResource(id = R.color.crema_fondo),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colorResource(id = R.color.naranja_4).copy(alpha = 0.15f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PointOfSale,
                            contentDescription = null,
                            tint = colorResource(id = R.color.naranja_4)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Caja / Venta rápida",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.cafe_5)
                    )
                    Text(
                        text = "$totalArticulos art. en carrito  •  Ventas hoy: ${historial.size} ($$totalCobradoSesion)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(id = R.color.naranja_5)
                    )
                }
            }
        }

        AnimatedVisibility(visible = mensaje.isNotEmpty()) {
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, colorResource(id = R.color.crema_3)),
            colors = CardDefaults.cardColors(containerColor = colorResource(id = R.color.crema_fondo))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Productos disponibles",
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.cafe_5)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(listaProductos.size) { i ->
                        val prod = listaProductos[i]
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colorResource(id = R.color.crema_2),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = prod.nombre,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(id = R.color.cafe_5),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$${prod.precio}  •  Stock: ${prod.existencia}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorResource(id = R.color.cafe_4)
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { agregarAlCarrito(prod) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = colorResource(id = R.color.verde_4)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, colorResource(id = R.color.crema_3)),
            colors = CardDefaults.cardColors(containerColor = colorResource(id = R.color.crema_fondo))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Carrito (${carrito.size})",
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.cafe_5)
                    )
                    if (carrito.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                carrito = emptyList()
                                pagoTexto = ""
                                mensaje = ""
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "Vaciar",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(carrito.size) { i ->
                        val item = carrito[i]
                        val subtotal = item.producto.precio * item.cantidad
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colorResource(id = R.color.crema_2),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.producto.nombre,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(id = R.color.cafe_5),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Cant: ${item.cantidad}  •  Subtotal: $$subtotal",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorResource(id = R.color.cafe_4)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { cambiarCantidad(item.producto.id, -1) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, null, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { cambiarCantidad(item.producto.id, 1) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            val copia = carrito.toMutableList()
                                            copia.removeAt(i)
                                            carrito = copia
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, colorResource(id = R.color.crema_3)),
            colors = CardDefaults.cardColors(containerColor = colorResource(id = R.color.crema_fondo))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.cafe_5)
                    )
                    Text(
                        text = "$$total",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.naranja_4)
                    )
                }

                OutlinedTextField(
                    value = pagoTexto,
                    onValueChange = { pagoTexto = it },
                    label = { Text("Pago del cliente ($)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Cambio: $$cambio",
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(id = R.color.verde_4)
                )

                Button(
                    onClick = {
                        if (carrito.isEmpty()) {
                            mensaje = "Agrega al menos un producto al carrito"
                        } else {
                            productoViewModel.registrarVenta(
                                carrito = carrito,
                                pagoCliente = pagoCliente,
                                cambio = cambio
                            ) { exito ->
                                if (exito) {
                                    carrito = emptyList()
                                    pagoTexto = ""
                                    mensaje = "Venta registrada y stock actualizado"
                                } else {
                                    mensaje = "Revisa la existencia de los productos"
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(id = R.color.naranja_4),
                        contentColor = colorResource(id = R.color.crema_fondo)
                    )
                ) {
                    Text("Cobrar venta", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}