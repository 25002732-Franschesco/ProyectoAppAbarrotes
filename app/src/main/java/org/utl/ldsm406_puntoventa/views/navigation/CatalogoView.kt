package org.utl.ldsm406_puntoventa.views.navigation

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.components.EntradaEscalonada
import org.utl.ldsm406_puntoventa.data.producto.Producto
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel
import java.io.File

private fun formatearPrecioCatalogo(valor: Double): String {
    val limpio = if (valor < 0.0) 0.0 else valor
    return if (limpio % 1.0 == 0.0) {
        limpio.toInt().toString()
    } else {
        "%.2f".format(limpio)
    }
}

private fun cargarFotoCatalogo(rutaGuardada: String): ImageBitmap? {
    if (rutaGuardada.isBlank()) return null
    return try {
        val archivo = when {
            rutaGuardada.startsWith("file://") -> File(rutaGuardada.toUri().path ?: return null)
            rutaGuardada.startsWith("/") -> File(rutaGuardada)
            else -> null
        }
        if (archivo != null && archivo.exists() && archivo.length() > 0L) {
            val opciones = BitmapFactory.Options().apply {
                inSampleSize = 2
            }
            BitmapFactory.decodeFile(archivo.absolutePath, opciones)?.asImageBitmap()
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun ChipCristalCatalogo(
    texto: String,
    seleccionado: Boolean,
    colorAcento: Color,
    colorAcentoFuerte: Color,
    fondoTarjeta: Color,
    brilloCristal: Color,
    borde: Color,
    textoPrincipal: Color,
    textoClaro: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (seleccionado) brilloCristal.copy(alpha = 0.72f) else brilloCristal.copy(alpha = 0.88f),
                    if (seleccionado) colorAcentoFuerte else borde
                )
            )
        ),
        shadowElevation = if (seleccionado) 4.dp else 2.dp
    ) {
        Box(
            modifier = Modifier.background(
                brush = Brush.verticalGradient(
                    colors = if (seleccionado) {
                        listOf(colorAcento.copy(alpha = 0.94f), colorAcentoFuerte.copy(alpha = 0.90f))
                    } else {
                        listOf(fondoTarjeta.copy(alpha = 0.92f), fondoTarjeta.copy(alpha = 0.80f))
                    }
                )
            )
        ) {
            Text(
                text = texto,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                color = if (seleccionado) textoClaro else textoPrincipal,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
fun CatalogoView(
    productoViewModel: ProductoViewModel = viewModel()
) {
    val listaProductos by productoViewModel.productos.collectAsState()

    var textoBuscar by remember { mutableStateOf("") }
    var categoriaElegida by remember { mutableStateOf("Todas") }
    var soloDisponibles by remember { mutableStateOf(false) }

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
        for (prod in listaProductos) {
            val cat = prod.categoria.trim()
            if (cat.isNotEmpty() && !lista.contains(cat)) {
                lista.add(cat)
            }
        }
        lista
    }

    val productosFiltrados = remember(listaProductos, textoBuscar, categoriaElegida, soloDisponibles) {
        val consulta = textoBuscar.trim().lowercase()
        listaProductos.filter { prod ->
            val pasaStock = if (soloDisponibles) prod.existencia > 0 else true
            val pasaCategoria = if (categoriaElegida == "Todas") {
                true
            } else {
                prod.categoria.trim().equals(categoriaElegida, ignoreCase = true)
            }
            val pasaTexto = if (consulta.isEmpty()) {
                true
            } else {
                prod.nombre.lowercase().contains(consulta) ||
                        prod.categoria.lowercase().contains(consulta) ||
                        prod.surtidorNombre.lowercase().contains(consulta)
            }
            pasaStock && pasaCategoria && pasaTexto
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
                        text = "Catálogo",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = tintaPrincipal
                    )
                    Text(
                        text = "${productosFiltrados.size} productos visibles",
                        fontSize = 12.sp,
                        color = tintaSecundaria
                    )
                }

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
                    shadowElevation = 3.dp
                ) {
                    Text(
                        text = "Total: ${listaProductos.size}",
                        fontSize = 12.sp,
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
            OutlinedTextField(
                value = textoBuscar,
                onValueChange = { textoBuscar = it },
                label = { Text("Buscar en catálogo...") },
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
                ChipCristalCatalogo(
                    texto = "Disponibles",
                    seleccionado = soloDisponibles,
                    colorAcento = verde,
                    colorAcentoFuerte = verde,
                    fondoTarjeta = tarjeta,
                    brilloCristal = brilloCristal,
                    borde = borde,
                    textoPrincipal = tintaPrincipal,
                    textoClaro = textoClaro,
                    onClick = { soloDisponibles = !soloDisponibles }
                )
                for (i in categorias.indices) {
                    val cat = categorias[i]
                    ChipCristalCatalogo(
                        texto = cat,
                        seleccionado = categoriaElegida == cat,
                        colorAcento = naranja,
                        colorAcentoFuerte = naranjaFuerte,
                        fondoTarjeta = tarjeta,
                        brilloCristal = brilloCristal,
                        borde = borde,
                        textoPrincipal = tintaPrincipal,
                        textoClaro = textoClaro,
                        onClick = { categoriaElegida = cat }
                    )
                }
            }
        }

        if (productosFiltrados.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 92.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay productos que coincidan con el filtro.",
                    color = tintaSecundaria,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    count = productosFiltrados.size,
                    key = { index -> productosFiltrados[index].id }
                ) { i ->
                    val prod = productosFiltrados[i]
                    EntradaEscalonada(indice = (i + 3).coerceAtMost(12)) {
                        TarjetaCatalogoCristal(
                            producto = prod,
                            fondoTarjeta = tarjeta,
                            brilloCristal = brilloCristal,
                            campo = campo,
                            borde = borde,
                            tintaPrincipal = tintaPrincipal,
                            tintaSecundaria = tintaSecundaria,
                            naranja = naranja,
                            naranjaSuave = naranjaSuave,
                            verde = verde,
                            verdeSuave = verdeSuave,
                            ambar = ambar,
                            rojo = rojo
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaCatalogoCristal(
    producto: Producto,
    fondoTarjeta: Color,
    brilloCristal: Color,
    campo: Color,
    borde: Color,
    tintaPrincipal: Color,
    tintaSecundaria: Color,
    naranja: Color,
    naranjaSuave: Color,
    verde: Color,
    verdeSuave: Color,
    ambar: Color,
    rojo: Color
) {
    val imagenBitmap = remember(producto.fotoUri) {
        cargarFotoCatalogo(producto.fotoUri)
    }

    val agotado = producto.existencia <= 0
    val pocoStock = !agotado && producto.existencia <= 5

    val colorStock = when {
        agotado -> rojo
        pocoStock -> ambar
        else -> verde
    }
    val fondoStock = when {
        agotado -> naranjaSuave
        pocoStock -> naranjaSuave
        else -> verdeSuave
    }
    val etiquetaStock = when {
        agotado -> "Agotado"
        else -> "Stock ${producto.existencia}"
    }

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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                brilloCristal.copy(alpha = 0.85f),
                                borde.copy(alpha = 0.75f)
                            )
                        )
                    ),
                    modifier = Modifier.size(62.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(campo.copy(alpha = 0.88f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (imagenBitmap != null) {
                            Image(
                                bitmap = imagenBitmap,
                                contentDescription = producto.nombre,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = tintaSecundaria,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$${formatearPrecioCatalogo(producto.precio)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = naranja
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = etiquetaStock,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorStock,
                            modifier = Modifier
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            brilloCristal.copy(alpha = 0.5f),
                                            fondoStock.copy(alpha = 0.92f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        )

                        if (producto.categoria.isNotBlank()) {
                            Text(
                                text = producto.categoria,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = tintaSecundaria,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .background(
                                        campo.copy(alpha = 0.85f),
                                        RoundedCornerShape(9.dp)
                                    )
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (producto.surtidorNombre.isNotBlank()) {
                        Text(
                            text = "Surtidor: ${producto.surtidorNombre}",
                            fontSize = 11.sp,
                            color = tintaSecundaria,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}