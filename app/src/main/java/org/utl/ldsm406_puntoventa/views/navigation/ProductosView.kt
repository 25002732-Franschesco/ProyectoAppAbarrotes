package org.utl.ldsm406_puntoventa.views.navigation

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.components.EntradaEscalonada
import org.utl.ldsm406_puntoventa.data.producto.Producto
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel
import org.utl.ldsm406_puntoventa.data.surtidor.SurtidorViewModel
import org.utl.ldsm406_puntoventa.views.modulo_producto.ProductoFormView
import java.io.File
import java.io.InputStream

private fun crearArchivoFotoProducto(context: Context): Pair<File, Uri> {
    val carpeta = File(context.filesDir, "fotos")
    if (!carpeta.exists()) carpeta.mkdirs()
    val archivo = File(carpeta, "producto_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", archivo)
    return Pair(archivo, uri)
}

private fun copiarUriAGaleriaInternaProducto(context: Context, uriOrigen: Uri): String? {
    return try {
        val carpeta = File(context.filesDir, "fotos")
        if (!carpeta.exists()) carpeta.mkdirs()
        val destino = File(carpeta, "producto_gal_${System.currentTimeMillis()}.jpg")
        val input: InputStream = context.contentResolver.openInputStream(uriOrigen) ?: return null
        input.use { entrada ->
            destino.outputStream().use { salida ->
                entrada.copyTo(salida)
            }
        }
        if (destino.exists() && destino.length() > 0L) destino.absolutePath else null
    } catch (_: Exception) {
        null
    }
}

private fun borrarFotoInternaProducto(context: Context, rutaGuardada: String) {
    if (rutaGuardada.isBlank()) return
    try {
        val carpetaInterna = File(context.filesDir, "fotos").canonicalPath
        val archivo = when {
            rutaGuardada.startsWith("file://") -> File(rutaGuardada.toUri().path ?: return)
            rutaGuardada.startsWith("/") -> File(rutaGuardada)
            else -> {
                val nombre = rutaGuardada.toUri().lastPathSegment ?: return
                File(File(context.filesDir, "fotos"), nombre)
            }
        }
        if (archivo.exists() && archivo.canonicalPath.startsWith(carpetaInterna)) {
            archivo.delete()
        }
    } catch (_: Exception) {
    }
}

private fun cargarBitmapProducto(rutaGuardada: String): ImageBitmap? {
    if (rutaGuardada.isBlank()) return null
    return try {
        val archivo = when {
            rutaGuardada.startsWith("file://") -> File(rutaGuardada.toUri().path ?: return null)
            rutaGuardada.startsWith("/") -> File(rutaGuardada)
            else -> null
        }
        if (archivo != null && archivo.exists() && archivo.length() > 0L) {
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            BitmapFactory.decodeFile(archivo.absolutePath, opts)?.asImageBitmap()
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

private fun formatearPrecioProd(valor: Double): String {
    val limpio = if (valor < 0.0) 0.0 else valor
    return if (limpio % 1.0 == 0.0) limpio.toInt().toString() else "%.2f".format(limpio)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosView(
    productoViewModel: ProductoViewModel = viewModel(),
    surtidorViewModel: SurtidorViewModel = viewModel()
) {
    val listaProductos by productoViewModel.productos.collectAsState()
    val listaSurtidores by surtidorViewModel.listaSurtidores.collectAsState()
    val context = LocalContext.current

    var textoBuscar by remember { mutableStateOf("") }
    var categoriaElegida by remember { mutableStateOf("Todas") }
    var soloStockBajo by remember { mutableStateOf(false) }

    var prodEditar by remember { mutableStateOf<Producto?>(null) }
    var abrirFormulario by remember { mutableStateOf(false) }

    var prodOpciones by remember { mutableStateOf<Producto?>(null) }
    var prodAsignarSurtidor by remember { mutableStateOf<Producto?>(null) }
    var prodConfirmarBorrar by remember { mutableStateOf<Producto?>(null) }
    var fotoAmpliadaRuta by remember { mutableStateOf<String?>(null) }

    var archivoFotoTemp by remember { mutableStateOf<File?>(null) }
    var prodFotoObjetivo by remember { mutableStateOf<Producto?>(null) }
    var aviso by remember { mutableStateOf("") }

    val lanzarCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { tomada ->
        val archivo = archivoFotoTemp
        val objetivo = prodFotoObjetivo
        if (tomada && archivo != null && archivo.exists() && archivo.length() > 0L && objetivo != null) {
            borrarFotoInternaProducto(context, objetivo.fotoUri)
            productoViewModel.guardar(objetivo.copy(fotoUri = archivo.absolutePath)) {
                aviso = "Foto actualizada en ${objetivo.nombre}"
            }
        } else if (archivo != null && archivo.exists()) {
            archivo.delete()
        }
        archivoFotoTemp = null
        prodFotoObjetivo = null
    }

    val lanzarGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val objetivo = prodFotoObjetivo
        if (uri != null && objetivo != null) {
            val nuevaRuta = copiarUriAGaleriaInternaProducto(context, uri)
            if (nuevaRuta != null) {
                borrarFotoInternaProducto(context, objetivo.fotoUri)
                productoViewModel.guardar(objetivo.copy(fotoUri = nuevaRuta)) {
                    aviso = "Foto de galería guardada en ${objetivo.nombre}"
                }
            } else {
                aviso = "No se pudo cargar la imagen de galería"
            }
        }
        prodFotoObjetivo = null
    }

    fun abrirCamara(objetivo: Producto) {
        val (nuevoArchivo, nuevaUri) = crearArchivoFotoProducto(context)
        archivoFotoTemp = nuevoArchivo
        prodFotoObjetivo = objetivo
        try {
            lanzarCamara.launch(nuevaUri)
        } catch (_: Exception) {
            if (nuevoArchivo.exists()) nuevoArchivo.delete()
            archivoFotoTemp = null
            prodFotoObjetivo = null
            aviso = "No se pudo abrir la cámara"
        }
    }

    fun abrirGaleria(objetivo: Producto) {
        prodFotoObjetivo = objetivo
        try {
            lanzarGaleria.launch("image/*")
        } catch (_: Exception) {
            prodFotoObjetivo = null
            aviso = "No se pudo abrir la galería"
        }
    }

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
    val naranjaSuave = colorResource(id = R.color.acento_primario_suave)
    val verde = colorResource(id = R.color.acento_verde)
    val verdeSuave = colorResource(id = R.color.acento_verde_suave)
    val ambar = colorResource(id = R.color.acento_ambar)
    val rojo = colorResource(id = R.color.estado_error)

    val categorias = remember(listaProductos) {
        val lista = mutableListOf("Todas")
        for (p in listaProductos) {
            val cat = p.categoria.trim()
            if (cat.isNotEmpty() && !lista.contains(cat)) lista.add(cat)
        }
        lista
    }

    val productosFiltrados = remember(listaProductos, textoBuscar, categoriaElegida, soloStockBajo) {
        val consulta = textoBuscar.trim().lowercase()
        listaProductos.filter { p ->
            val pasaStock = if (soloStockBajo) p.existencia <= 5 else true
            val pasaCat = if (categoriaElegida == "Todas") true else p.categoria.trim().equals(categoriaElegida, ignoreCase = true)
            val pasaTexto = if (consulta.isEmpty()) true else {
                p.nombre.lowercase().contains(consulta) ||
                        p.categoria.lowercase().contains(consulta) ||
                        p.surtidorNombre.lowercase().contains(consulta)
            }
            pasaStock && pasaCat && pasaTexto
        }
    }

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

    if (abrirFormulario) {
        ProductoFormView(
            productoEditar = prodEditar,
            onGuardar = { guardado ->
                productoViewModel.guardar(guardado) {
                    abrirFormulario = false
                    prodEditar = null
                    aviso = "Producto guardado"
                }
            },
            onEliminar = {
                if (prodEditar != null) {
                    borrarFotoInternaProducto(context, prodEditar!!.fotoUri)
                    productoViewModel.eliminar(prodEditar!!)
                    abrirFormulario = false
                    prodEditar = null
                    aviso = "Producto eliminado"
                }
            },
            onCancelar = {
                abrirFormulario = false
                prodEditar = null
            }
        )
        return
    }

    // Menú de 3 puntos para producto
    if (prodOpciones != null) {
        val actual = prodOpciones!!
        ModalBottomSheet(
            onDismissRequest = { prodOpciones = null },
            containerColor = tarjeta.copy(alpha = 0.98f),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = actual.nombre,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = tintaPrincipal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Surtidor: ${actual.surtidorNombre.ifBlank { "Sin asignar" }}",
                    fontSize = 12.sp,
                    color = tintaSecundaria
                )

                HorizontalDivider(color = borde)

                ListItem(
                    headlineContent = { Text("Editar producto", fontWeight = FontWeight.SemiBold, color = tintaPrincipal) },
                    leadingContent = { Icon(Icons.Outlined.Edit, contentDescription = null, tint = naranja) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            prodOpciones = null
                            prodEditar = actual
                            abrirFormulario = true
                        }
                )

                ListItem(
                    headlineContent = { Text("Asignar surtidor", fontWeight = FontWeight.SemiBold, color = tintaPrincipal) },
                    leadingContent = { Icon(Icons.Outlined.LocalShipping, contentDescription = null, tint = verde) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            prodOpciones = null
                            prodAsignarSurtidor = actual
                        }
                )

                ListItem(
                    headlineContent = { Text("Tomar foto con cámara", fontWeight = FontWeight.SemiBold, color = tintaPrincipal) },
                    leadingContent = { Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = naranja) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            prodOpciones = null
                            abrirCamara(actual)
                        }
                )

                ListItem(
                    headlineContent = { Text("Elegir de galería", fontWeight = FontWeight.SemiBold, color = tintaPrincipal) },
                    leadingContent = { Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = naranja) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            prodOpciones = null
                            abrirGaleria(actual)
                        }
                )

                if (actual.fotoUri.isNotBlank()) {
                    ListItem(
                        headlineContent = { Text("Borrar foto", fontWeight = FontWeight.SemiBold, color = rojo) },
                        leadingContent = { Icon(Icons.Outlined.HideImage, contentDescription = null, tint = rojo) },
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                prodOpciones = null
                                borrarFotoInternaProducto(context, actual.fotoUri)
                                productoViewModel.guardar(actual.copy(fotoUri = "")) {
                                    aviso = "Foto eliminada de ${actual.nombre}"
                                }
                            }
                    )
                }

                ListItem(
                    headlineContent = { Text("Eliminar producto", fontWeight = FontWeight.Bold, color = rojo) },
                    leadingContent = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = rojo) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            prodOpciones = null
                            prodConfirmarBorrar = actual
                        }
                )
            }
        }
    }

    // Diálogo asignar surtidor
    if (prodAsignarSurtidor != null) {
        val objetivo = prodAsignarSurtidor!!
        AlertDialog(
            onDismissRequest = { prodAsignarSurtidor = null },
            containerColor = tarjeta.copy(alpha = 0.98f),
            shape = RoundedCornerShape(22.dp),
            title = {
                Text("Asignar surtidor", fontWeight = FontWeight.Bold, color = tintaPrincipal)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Producto: ${objetivo.nombre}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tintaSecundaria
                    )
                    OutlinedButton(
                        onClick = {
                            productoViewModel.guardar(objetivo.copy(surtidorNombre = "")) {
                                aviso = "Surtidor quitado de ${objetivo.nombre}"
                            }
                            prodAsignarSurtidor = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, borde),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sin surtidor", color = tintaSecundaria)
                    }

                    for (surt in listaSurtidores) {
                        val seleccionado = objetivo.surtidorNombre.equals(surt.nombre, ignoreCase = true)
                        Button(
                            onClick = {
                                productoViewModel.guardar(objetivo.copy(surtidorNombre = surt.nombre)) {
                                    aviso = "Surtidor ${surt.nombre} asignado a ${objetivo.nombre}"
                                }
                                prodAsignarSurtidor = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (seleccionado) verde else campo,
                                contentColor = if (seleccionado) textoClaro else tintaPrincipal
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(surt.nombre, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { prodAsignarSurtidor = null }) {
                    Text("Cerrar", color = tintaSecundaria)
                }
            }
        )
    }

    // Confirmación borrar producto
    if (prodConfirmarBorrar != null) {
        val borrarObj = prodConfirmarBorrar!!
        AlertDialog(
            onDismissRequest = { prodConfirmarBorrar = null },
            containerColor = tarjeta.copy(alpha = 0.98f),
            shape = RoundedCornerShape(22.dp),
            title = { Text("Eliminar producto", fontWeight = FontWeight.Bold, color = rojo) },
            text = { Text("¿Seguro que deseas eliminar \"${borrarObj.nombre}\"?", color = tintaPrincipal) },
            confirmButton = {
                Button(
                    onClick = {
                        borrarFotoInternaProducto(context, borrarObj.fotoUri)
                        productoViewModel.eliminar(borrarObj)
                        prodConfirmarBorrar = null
                        aviso = "Producto eliminado"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = rojo, contentColor = textoClaro),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { prodConfirmarBorrar = null }) {
                    Text("Cancelar", color = tintaSecundaria)
                }
            }
        )
    }

    // Foto ampliada
    if (fotoAmpliadaRuta != null) {
        val bmp = remember(fotoAmpliadaRuta) { cargarBitmapProducto(fotoAmpliadaRuta!!) }
        AlertDialog(
            onDismissRequest = { fotoAmpliadaRuta = null },
            containerColor = tarjeta.copy(alpha = 0.98f),
            shape = RoundedCornerShape(22.dp),
            title = { Text("Vista previa", fontWeight = FontWeight.Bold, color = tintaPrincipal) },
            text = {
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { fotoAmpliadaRuta = null }) {
                    Text("Cerrar", color = naranja, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EntradaEscalonada(indice = 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.products_title),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = tintaPrincipal
                    )
                    Text(
                        text = "${productosFiltrados.size} de ${listaProductos.size} productos",
                        fontSize = 12.sp,
                        color = tintaSecundaria
                    )
                }
            }
        }

        EntradaEscalonada(indice = 1) {
            OutlinedTextField(
                value = textoBuscar,
                onValueChange = { textoBuscar = it },
                label = { Text("Buscar producto o surtidor...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = naranja) },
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
                shape = RoundedCornerShape(16.dp),
                colors = campoColors,
                modifier = Modifier.fillMaxWidth()
            )
        }

        EntradaEscalonada(indice = 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = soloStockBajo,
                    onClick = { soloStockBajo = !soloStockBajo },
                    label = { Text("Stock bajo (≤5)") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = campo.copy(alpha = 0.88f),
                        labelColor = tintaPrincipal,
                        selectedContainerColor = ambar,
                        selectedLabelColor = textoClaro
                    )
                )
                for (cat in categorias) {
                    val sel = categoriaElegida == cat
                    FilterChip(
                        selected = sel,
                        onClick = { categoriaElegida = cat },
                        label = { Text(cat, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = campo.copy(alpha = 0.88f),
                            labelColor = tintaPrincipal,
                            selectedContainerColor = naranja,
                            selectedLabelColor = textoClaro
                        )
                    )
                }
            }
        }

        AnimatedVisibility(visible = aviso.isNotEmpty()) {
            Text(
                text = aviso,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = naranja,
                modifier = Modifier.animateContentSize()
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                count = productosFiltrados.size,
                key = { index -> productosFiltrados[index].id }
            ) { i ->
                val producto = productosFiltrados[i]
                val bmp = remember(producto.fotoUri) { cargarBitmapProducto(producto.fotoUri) }
                val agotado = producto.existencia <= 0
                val bajo = !agotado && producto.existencia <= 5

                EntradaEscalonada(indice = (i + 3).coerceAtMost(12)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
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
                                            tarjeta.copy(alpha = 0.95f),
                                            tarjeta.copy(alpha = 0.84f)
                                        )
                                    )
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(campo.copy(alpha = 0.9f))
                                        .clickable {
                                            if (bmp != null) fotoAmpliadaRuta = producto.fotoUri
                                            else abrirCamara(producto)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = producto.nombre,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.Inventory2,
                                            contentDescription = null,
                                            tint = tintaSecundaria
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = producto.nombre,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tintaPrincipal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "$${formatearPrecioProd(producto.precio)}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = naranja
                                        )
                                    }

                                    Text(
                                        text = if (agotado) "Agotado" else "Stock: ${producto.existencia}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            agotado -> rojo
                                            bajo -> ambar
                                            else -> verde
                                        }
                                    )

                                    Text(
                                        text = "Surtidor: ${producto.surtidorNombre.ifBlank { "Sin asignar" }}",
                                        fontSize = 11.sp,
                                        color = tintaSecundaria,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(onClick = { prodOpciones = producto }) {
                                    Icon(
                                        imageVector = Icons.Outlined.MoreVert,
                                        contentDescription = "Opciones",
                                        tint = tintaPrincipal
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