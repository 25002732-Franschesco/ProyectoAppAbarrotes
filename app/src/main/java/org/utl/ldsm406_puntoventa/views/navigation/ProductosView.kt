package org.utl.ldsm406_puntoventa.views.navigation

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.ItemCarrito
import org.utl.ldsm406_puntoventa.data.producto.Producto
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel
import org.utl.ldsm406_puntoventa.data.surtidor.SurtidorViewModel
import org.utl.ldsm406_puntoventa.views.modulo_producto.ProductoFormView
import java.io.File

private fun crearUriProducto(context: Context): Uri {
    val carpeta = File(context.filesDir, "fotos")
    if (!carpeta.exists()) {
        carpeta.mkdirs()
    }
    val archivo = File(carpeta, "producto_" + System.currentTimeMillis() + ".jpg")
    return FileProvider.getUriForFile(context, context.packageName + ".provider", archivo)
}

@Composable
fun ProductosView(
    productoViewModel: ProductoViewModel = viewModel(),
    surtidorViewModel: SurtidorViewModel = viewModel()
) {
    val listaProductos by productoViewModel.productos.collectAsState()
    val listaSurtidores by surtidorViewModel.listaSurtidores.collectAsState()

    var prodEditar by remember { mutableStateOf<Producto?>(null) }
    var prodOpciones by remember { mutableStateOf<Producto?>(null) }
    var prodSurtidor by remember { mutableStateOf<Producto?>(null) }
    var prodEliminar by remember { mutableStateOf<Producto?>(null) }
    var avisoVenta by remember { mutableStateOf("") }

    var textoBuscar by remember { mutableStateOf("") }
    var soloPocoStock by remember { mutableStateOf(false) }
    var categoriaElegida by remember { mutableStateOf("Todas") }
    var surtidorElegido by remember { mutableStateOf("Todos") }

    val context = LocalContext.current
    var uriFoto by remember { mutableStateOf<Uri?>(null) }
    var prodFoto by remember { mutableStateOf<Producto?>(null) }

    val lanzarCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { tomada ->
        if (tomada && uriFoto != null && prodFoto != null) {
            val prodActualizado = prodFoto!!.copy(fotoUri = uriFoto.toString())
            productoViewModel.guardar(prodActualizado) {}
        }
        uriFoto = null
        prodFoto = null
    }

    if (prodEliminar != null) {
        val actualBorrar = prodEliminar!!
        AlertDialog(
            onDismissRequest = { prodEliminar = null },
            containerColor = colorResource(id = R.color.crema_fondo),
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Eliminar producto",
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.cafe_5)
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres eliminar \"${actualBorrar.nombre}\"? Esta acción no se puede deshacer.",
                    color = colorResource(id = R.color.cafe_4)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        productoViewModel.eliminar(actualBorrar)
                        prodEliminar = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = colorResource(id = R.color.crema_fondo)
                    )
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { prodEliminar = null },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancelar", color = colorResource(id = R.color.cafe_5))
                }
            }
        )
    }

    if (prodOpciones != null) {
        val actual = prodOpciones!!
        AlertDialog(
            onDismissRequest = { prodOpciones = null },
            containerColor = colorResource(id = R.color.crema_fondo),
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = actual.nombre,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.cafe_5)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                prodOpciones = null
                                if (actual.existencia > 0) {
                                    productoViewModel.registrarVenta(
                                        listOf(ItemCarrito(producto = actual, cantidad = 1))
                                    ) { ok ->
                                        avisoVenta = if (ok) {
                                            "Venta rápida de 1 ${actual.nombre}"
                                        } else {
                                            "Sin stock de ${actual.nombre}"
                                        }
                                    }
                                } else {
                                    avisoVenta = "Sin stock de ${actual.nombre}"
                                }
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddShoppingCart,
                            contentDescription = null,
                            tint = colorResource(id = R.color.verde_4)
                        )
                        Text(
                            text = "Vender 1 unidad",
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(id = R.color.cafe_5)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                prodOpciones = null
                                prodEditar = actual
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = colorResource(id = R.color.naranja_4)
                        )
                        Text(
                            text = "Modificar producto",
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(id = R.color.cafe_5)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                prodOpciones = null
                                val nuevaUri = crearUriProducto(context)
                                uriFoto = nuevaUri
                                prodFoto = actual
                                lanzarCamara.launch(nuevaUri)
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = colorResource(id = R.color.naranja_4)
                        )
                        Text(
                            text = if (actual.fotoUri.isEmpty()) "Tomar foto" else "Cambiar foto",
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(id = R.color.cafe_5)
                        )
                    }

                    if (actual.fotoUri.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    prodOpciones = null
                                    val sinFoto = actual.copy(fotoUri = "")
                                    productoViewModel.guardar(sinFoto) {}
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HideImage,
                                contentDescription = null,
                                tint = colorResource(id = R.color.cafe_4)
                            )
                            Text(
                                text = "Quitar foto",
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(id = R.color.cafe_4)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                prodOpciones = null
                                prodSurtidor = actual
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Factory,
                            contentDescription = null,
                            tint = colorResource(id = R.color.verde_4)
                        )
                        Text(
                            text = if (actual.surtidorNombre.isEmpty()) {
                                "Asignar surtidor"
                            } else {
                                "Cambiar surtidor"
                            },
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(id = R.color.cafe_5)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                prodOpciones = null
                                prodEliminar = actual
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Eliminar producto",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { prodOpciones = null }) {
                    Text("Cerrar", color = colorResource(id = R.color.cafe_5))
                }
            }
        )
    }

    if (prodSurtidor != null) {
        val actualSurt = prodSurtidor!!
        AlertDialog(
            onDismissRequest = { prodSurtidor = null },
            containerColor = colorResource(id = R.color.crema_fondo),
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Surtidor de ${actualSurt.nombre}",
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.cafe_5)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (listaSurtidores.isEmpty()) {
                        Text(
                            text = "Aún no tienes surtidores registrados.",
                            color = colorResource(id = R.color.cafe_4)
                        )
                    } else {
                        for (i in listaSurtidores.indices) {
                            val surt = listaSurtidores[i]
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (actualSurt.surtidorNombre == surt.nombre) {
                                    colorResource(id = R.color.verde_4).copy(alpha = 0.16f)
                                } else {
                                    colorResource(id = R.color.crema_2)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val actualizado = actualSurt.copy(surtidorNombre = surt.nombre)
                                        productoViewModel.guardar(actualizado) {}
                                        prodSurtidor = null
                                    }
                            ) {
                                Text(
                                    text = surt.nombre,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorResource(id = R.color.cafe_5),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    if (actualSurt.surtidorNombre.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                val actualizado = actualSurt.copy(surtidorNombre = "")
                                productoViewModel.guardar(actualizado) {}
                                prodSurtidor = null
                            }
                        ) {
                            Text(
                                text = "Quitar surtidor actual",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { prodSurtidor = null }) {
                    Text("Cerrar", color = colorResource(id = R.color.cafe_5))
                }
            }
        )
    }

    val categorias = mutableListOf("Todas")
    val surtidoresFiltro = mutableListOf("Todos")
    for (prod in listaProductos) {
        val catLimpia = prod.categoria.trim()
        if (catLimpia.isNotEmpty() && !categorias.contains(catLimpia)) {
            categorias.add(catLimpia)
        }
        val surtLimpio = prod.surtidorNombre.trim()
        if (surtLimpio.isNotEmpty() && !surtidoresFiltro.contains(surtLimpio)) {
            surtidoresFiltro.add(surtLimpio)
        }
    }

    var cantidadPocoStock = 0
    val productosFiltrados = mutableListOf<Producto>()
    val consulta = textoBuscar.trim().lowercase()

    for (prod in listaProductos) {
        if (prod.existencia <= 5) {
            cantidadPocoStock = cantidadPocoStock + 1
        }

        val pasaStock = if (soloPocoStock) prod.existencia <= 5 else true
        val pasaCategoria = if (categoriaElegida == "Todas") {
            true
        } else {
            prod.categoria.trim().equals(categoriaElegida, ignoreCase = true)
        }
        val pasaSurtidor = if (surtidorElegido == "Todos") {
            true
        } else {
            prod.surtidorNombre.trim().equals(surtidorElegido, ignoreCase = true)
        }
        val pasaTexto = if (consulta.isEmpty()) {
            true
        } else {
            prod.nombre.lowercase().contains(consulta) ||
                    prod.categoria.lowercase().contains(consulta) ||
                    prod.surtidorNombre.lowercase().contains(consulta)
        }

        if (pasaStock && pasaCategoria && pasaSurtidor && pasaTexto) {
            productosFiltrados.add(prod)
        }
    }

    if (prodEditar != null) {
        ProductoFormView(
            productoEditar = prodEditar,
            onGuardar = { prodGuardado ->
                productoViewModel.guardar(prodGuardado) {
                    prodEditar = null
                }
            },
            onEliminar = {
                if (prodEditar != null) {
                    productoViewModel.eliminar(prodEditar!!)
                    prodEditar = null
                }
            },
            onCancelar = {
                prodEditar = null
            }
        )
    } else {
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
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = null,
                                tint = colorResource(id = R.color.naranja_4)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.products_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(id = R.color.cafe_5)
                        )
                        Text(
                            text = stringResource(id = R.string.products_registered_count, productosFiltrados.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(id = R.color.cafe_4)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = cantidadPocoStock > 0) {
                Card(
                    onClick = { soloPocoStock = !soloPocoStock },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Alerta: $cantidadPocoStock producto(s) con poco stock o agotado",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = if (soloPocoStock) "Ver todos" else "Filtrar",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            OutlinedTextField(
                value = textoBuscar,
                onValueChange = { textoBuscar = it },
                placeholder = { Text("Buscar producto, categoría o surtidor...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = colorResource(id = R.color.naranja_4)
                    )
                },
                trailingIcon = {
                    if (textoBuscar.isNotEmpty()) {
                        IconButton(onClick = { textoBuscar = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = soloPocoStock,
                    onClick = { soloPocoStock = !soloPocoStock },
                    label = { Text("Poco stock (<= 5)") }
                )

                for (i in categorias.indices) {
                    val cat = categorias[i]
                    FilterChip(
                        selected = categoriaElegida == cat,
                        onClick = { categoriaElegida = cat },
                        label = { Text(cat) }
                    )
                }
            }

            if (surtidoresFiltro.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in surtidoresFiltro.indices) {
                        val surtNombre = surtidoresFiltro[i]
                        FilterChip(
                            selected = surtidorElegido == surtNombre,
                            onClick = { surtidorElegido = surtNombre },
                            label = {
                                Text(if (surtNombre == "Todos") "Surtidor: Todos" else surtNombre)
                            }
                        )
                    }
                }
            }

            AnimatedVisibility(visible = avisoVenta.isNotEmpty()) {
                Text(
                    text = avisoVenta,
                    color = colorResource(id = R.color.verde_4),
                    fontWeight = FontWeight.Bold
                )
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(productosFiltrados.size) { i ->
                    val producto = productosFiltrados[i]
                    ProductoCard(
                        producto = producto,
                        onAbrirAcciones = { prodOpciones = producto }
                    )
                }
            }
        }
    }
}