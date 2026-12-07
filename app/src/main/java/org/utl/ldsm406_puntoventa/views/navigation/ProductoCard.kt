package org.utl.ldsm406_puntoventa.views.navigation

import android.graphics.BitmapFactory
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.Producto
import java.io.File

private fun formatearPrecioCard(valor: Double): String {
    val limpio = if (valor < 0.0) 0.0 else valor
    return if (limpio % 1.0 == 0.0) {
        limpio.toInt().toString()
    } else {
        "%.2f".format(limpio)
    }
}

private fun cargarImagenProductoCard(rutaGuardada: String): ImageBitmap? {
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
fun ProductoCard(
    producto: Producto,
    onAbrirAcciones: () -> Unit,
    onCambiarFoto: () -> Unit,
    modifier: Modifier = Modifier
) {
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
    val ambar = colorResource(id = R.color.acento_ambar)
    val rojo = colorResource(id = R.color.estado_error)

    var presionada by remember { mutableStateOf(false) }
    var fotoAmpliadaAbierta by remember { mutableStateOf(false) }

    val escala by animateFloatAsState(
        targetValue = if (presionada) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "escalaProductoCard"
    )

    val imagenBitmap = remember(producto.fotoUri) {
        cargarImagenProductoCard(producto.fotoUri)
    }

    val agotado = producto.existencia <= 0
    val pocoStock = !agotado && producto.existencia <= 5

    val colorBadgeStock = when {
        agotado -> rojo
        pocoStock -> ambar
        else -> verde
    }
    val fondoBadgeStock = when {
        agotado -> naranjaSuave
        pocoStock -> naranjaSuave
        else -> verdeSuave
    }
    val textoBadgeStock = when {
        agotado -> "Agotado"
        pocoStock -> "Stock ${producto.existencia}"
        else -> "Stock ${producto.existencia}"
    }

    if (fotoAmpliadaAbierta && imagenBitmap != null) {
        AlertDialog(
            onDismissRequest = { fotoAmpliadaAbierta = false },
            containerColor = tarjeta.copy(alpha = 0.97f),
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = producto.nombre,
                    fontWeight = FontWeight.Bold,
                    color = tintaPrincipal
                )
            },
            text = {
                Image(
                    bitmap = imagenBitmap,
                    contentDescription = producto.nombre,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 320.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(campo)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        fotoAmpliadaAbierta = false
                        onCambiarFoto()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = naranja,
                        contentColor = textoClaro
                    )
                ) {
                    Text("Cambiar foto", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { fotoAmpliadaAbierta = false }) {
                    Text("Cerrar", color = tintaSecundaria)
                }
            }
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(escala)
            .animateContentSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        presionada = true
                        tryAwaitRelease()
                        presionada = false
                    },
                    onTap = { onAbrirAcciones() },
                    onLongPress = { onAbrirAcciones() }
                )
            },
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
            // Reflejo superior sutil tipo cristal líquido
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
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (imagenBitmap != null) {
                                fotoAmpliadaAbierta = true
                            } else {
                                onCambiarFoto()
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(campo.copy(alpha = 0.85f)),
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
                                imageVector = Icons.Outlined.PhotoCamera,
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
                            text = "$${formatearPrecioCard(producto.precio)}",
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
                            text = textoBadgeStock,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorBadgeStock,
                            modifier = Modifier
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            brilloCristal.copy(alpha = 0.5f),
                                            fondoBadgeStock.copy(alpha = 0.92f)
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

                IconButton(
                    onClick = onAbrirAcciones,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = null,
                        tint = tintaSecundaria
                    )
                }
            }
        }
    }
}