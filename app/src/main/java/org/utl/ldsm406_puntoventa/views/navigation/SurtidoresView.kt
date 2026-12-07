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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import org.utl.ldsm406_puntoventa.data.surtidor.Surtidor
import org.utl.ldsm406_puntoventa.data.surtidor.SurtidorViewModel
import org.utl.ldsm406_puntoventa.views.modeulo_surtidor.SurtidorFormView
import java.io.File
import java.io.InputStream

private fun crearArchivoFotoSurtidor(context: Context): Pair<File, Uri> {
    val carpeta = File(context.filesDir, "fotos")
    if (!carpeta.exists()) carpeta.mkdirs()
    val archivo = File(carpeta, "surtidor_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", archivo)
    return Pair(archivo, uri)
}

private fun copiarUriAGaleriaInternaSurtidor(context: Context, uriOrigen: Uri): String? {
    return try {
        val carpeta = File(context.filesDir, "fotos")
        if (!carpeta.exists()) carpeta.mkdirs()
        val destino = File(carpeta, "surt_gal_${System.currentTimeMillis()}.jpg")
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

private fun borrarFotoInternaSurtidor(context: Context, rutaGuardada: String) {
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

private fun cargarBitmapSurtidor(rutaGuardada: String): ImageBitmap? {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurtidoresView(
    surtidorViewModel: SurtidorViewModel = viewModel()
) {
    val listaSurtidores by surtidorViewModel.listaSurtidores.collectAsState()
    val context = LocalContext.current

    var textoBuscar by remember { mutableStateOf("") }
    var surtEditar by remember { mutableStateOf<Surtidor?>(null) }
    var abrirFormulario by remember { mutableStateOf(false) }

    var surtOpciones by remember { mutableStateOf<Surtidor?>(null) }
    var surtConfirmarBorrar by remember { mutableStateOf<Surtidor?>(null) }

    var archivoFotoTemp by remember { mutableStateOf<File?>(null) }
    var surtFotoObjetivo by remember { mutableStateOf<Surtidor?>(null) }
    var aviso by remember { mutableStateOf("") }

    val lanzarCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { tomada ->
        val archivo = archivoFotoTemp
        val objetivo = surtFotoObjetivo
        if (tomada && archivo != null && archivo.exists() && archivo.length() > 0L && objetivo != null) {
            borrarFotoInternaSurtidor(context, objetivo.fotoUri)
            surtidorViewModel.guardar(objetivo.copy(fotoUri = archivo.absolutePath)) {
                aviso = "Foto actualizada en ${objetivo.nombre}"
            }
        } else if (archivo != null && archivo.exists()) {
            archivo.delete()
        }
        archivoFotoTemp = null
        surtFotoObjetivo = null
    }

    val lanzarGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val objetivo = surtFotoObjetivo
        if (uri != null && objetivo != null) {
            val nuevaRuta = copiarUriAGaleriaInternaSurtidor(context, uri)
            if (nuevaRuta != null) {
                borrarFotoInternaSurtidor(context, objetivo.fotoUri)
                surtidorViewModel.guardar(objetivo.copy(fotoUri = nuevaRuta)) {
                    aviso = "Foto de galería guardada en ${objetivo.nombre}"
                }
            } else {
                aviso = "No se pudo cargar la imagen de galería"
            }
        }
        surtFotoObjetivo = null
    }

    fun abrirCamara(objetivo: Surtidor) {
        val (nuevoArchivo, nuevaUri) = crearArchivoFotoSurtidor(context)
        archivoFotoTemp = nuevoArchivo
        surtFotoObjetivo = objetivo
        try {
            lanzarCamara.launch(nuevaUri)
        } catch (_: Exception) {
            if (nuevoArchivo.exists()) nuevoArchivo.delete()
            archivoFotoTemp = null
            surtFotoObjetivo = null
            aviso = "No se pudo abrir la cámara"
        }
    }

    fun abrirGaleria(objetivo: Surtidor) {
        surtFotoObjetivo = objetivo
        try {
            lanzarGaleria.launch("image/*")
        } catch (_: Exception) {
            surtFotoObjetivo = null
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
    val verde = colorResource(id = R.color.acento_verde)
    val rojo = colorResource(id = R.color.estado_error)

    val surtidoresFiltrados = remember(listaSurtidores, textoBuscar) {
        val consulta = textoBuscar.trim().lowercase()
        listaSurtidores.filter { s ->
            consulta.isEmpty() ||
                    s.nombre.lowercase().contains(consulta) ||
                    s.categoria.lowercase().contains(consulta) ||
                    s.ubicacion.lowercase().contains(consulta)
        }
    }

    val campoColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = tarjeta.copy(alpha = 0.94f),
        unfocusedContainerColor = tarjeta.copy(alpha = 0.82f),
        focusedBorderColor = verde,
        unfocusedBorderColor = borde,
        focusedLabelColor = verde,
        unfocusedLabelColor = tintaSecundaria,
        cursorColor = verde,
        focusedTextColor = tintaPrincipal,
        unfocusedTextColor = tintaPrincipal
    )

    if (abrirFormulario) {
        SurtidorFormView(
            surtidorEditar = surtEditar,
            onGuardar = { guardado ->
                surtidorViewModel.guardar(guardado) {
                    abrirFormulario = false
                    surtEditar = null
                    aviso = "Surtidor guardado"
                }
            },
            onEliminar = {
                if (surtEditar != null) {
                    borrarFotoInternaSurtidor(context, surtEditar!!.fotoUri)
                    surtidorViewModel.eliminar(surtEditar!!)
                    abrirFormulario = false
                    surtEditar = null
                    aviso = "Surtidor eliminado"
                }
            },
            onCancelar = {
                abrirFormulario = false
                surtEditar = null
            }
        )
        return
    }

    if (surtOpciones != null) {
        val actual = surtOpciones!!
        ModalBottomSheet(
            onDismissRequest = { surtOpciones = null },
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
                    text = actual.ubicacion.ifBlank { actual.categoria },
                    fontSize = 12.sp,
                    color = tintaSecundaria
                )

                HorizontalDivider(color = borde)

                ListItem(
                    headlineContent = { Text("Editar surtidor", fontWeight = FontWeight.SemiBold, color = tintaPrincipal) },
                    leadingContent = { Icon(Icons.Outlined.Edit, contentDescription = null, tint = verde) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            surtOpciones = null
                            surtEditar = actual
                            abrirFormulario = true
                        }
                )

                ListItem(
                    headlineContent = { Text("Tomar foto con cámara", fontWeight = FontWeight.SemiBold, color = tintaPrincipal) },
                    leadingContent = { Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = verde) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            surtOpciones = null
                            abrirCamara(actual)
                        }
                )

                ListItem(
                    headlineContent = { Text("Elegir de galería", fontWeight = FontWeight.SemiBold, color = tintaPrincipal) },
                    leadingContent = { Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = verde) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            surtOpciones = null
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
                                surtOpciones = null
                                borrarFotoInternaSurtidor(context, actual.fotoUri)
                                surtidorViewModel.guardar(actual.copy(fotoUri = "")) {
                                    aviso = "Foto eliminada de ${actual.nombre}"
                                }
                            }
                    )
                }

                ListItem(
                    headlineContent = { Text("Eliminar surtidor", fontWeight = FontWeight.Bold, color = rojo) },
                    leadingContent = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = rojo) },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            surtOpciones = null
                            surtConfirmarBorrar = actual
                        }
                )
            }
        }
    }

    if (surtConfirmarBorrar != null) {
        val borrarObj = surtConfirmarBorrar!!
        AlertDialog(
            onDismissRequest = { surtConfirmarBorrar = null },
            containerColor = tarjeta.copy(alpha = 0.98f),
            shape = RoundedCornerShape(22.dp),
            title = { Text("Eliminar surtidor", fontWeight = FontWeight.Bold, color = rojo) },
            text = { Text("¿Seguro que deseas eliminar \"${borrarObj.nombre}\"?", color = tintaPrincipal) },
            confirmButton = {
                Button(
                    onClick = {
                        borrarFotoInternaSurtidor(context, borrarObj.fotoUri)
                        surtidorViewModel.eliminar(borrarObj)
                        surtConfirmarBorrar = null
                        aviso = "Surtidor eliminado"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = rojo, contentColor = textoClaro),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { surtConfirmarBorrar = null }) {
                    Text("Cancelar", color = tintaSecundaria)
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
            Column {
                Text(
                    text = stringResource(id = R.string.suppliers_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = tintaPrincipal
                )
                Text(
                    text = "${surtidoresFiltrados.size} de ${listaSurtidores.size} surtidores",
                    fontSize = 12.sp,
                    color = tintaSecundaria
                )
            }
        }

        EntradaEscalonada(indice = 1) {
            OutlinedTextField(
                value = textoBuscar,
                onValueChange = { textoBuscar = it },
                label = { Text("Buscar surtidor...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = verde) },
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

        AnimatedVisibility(visible = aviso.isNotEmpty()) {
            Text(
                text = aviso,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = verde,
                modifier = Modifier.animateContentSize()
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                count = surtidoresFiltrados.size,
                key = { index -> surtidoresFiltrados[index].id }
            ) { i ->
                val surtidor = surtidoresFiltrados[i]
                val bmp = remember(surtidor.fotoUri) { cargarBitmapSurtidor(surtidor.fotoUri) }

                EntradaEscalonada(indice = (i + 2).coerceAtMost(12)) {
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
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(campo.copy(alpha = 0.9f))
                                        .clickable { abrirCamara(surtidor) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = surtidor.nombre,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.LocalShipping,
                                            contentDescription = null,
                                            tint = verde
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = surtidor.nombre,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tintaPrincipal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (surtidor.categoria.isNotBlank()) {
                                        Text(
                                            text = surtidor.categoria,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = verde,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (surtidor.numerotelefonico.isNotBlank() || surtidor.ubicacion.isNotBlank()) {
                                        Text(
                                            text = listOfNotNull(
                                                surtidor.numerotelefonico.ifBlank { null },
                                                surtidor.ubicacion.ifBlank { null }
                                            ).joinToString(" · "),
                                            fontSize = 11.sp,
                                            color = tintaSecundaria,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                IconButton(onClick = { surtOpciones = surtidor }) {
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