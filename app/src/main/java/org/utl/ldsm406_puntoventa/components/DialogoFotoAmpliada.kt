package org.utl.ldsm406_puntoventa.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.net.toUri
import org.utl.ldsm406_puntoventa.R
import java.io.File

fun cargarBitmapAltaCalidadSeguro(context: Context, fotoGuardada: String): Bitmap? {
    if (fotoGuardada.isBlank()) return null
    return try {
        val archivoDirecto = when {
            fotoGuardada.startsWith("/") -> File(fotoGuardada)
            fotoGuardada.startsWith("file://") -> File(fotoGuardada.toUri().path ?: "")
            else -> null
        }

        if (archivoDirecto != null) {
            if (!archivoDirecto.exists() || archivoDirecto.length() <= 0L) return null
            val bounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(archivoDirecto.absolutePath, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
            }
            BitmapFactory.decodeFile(archivoDirecto.absolutePath, opts)
        } else {
            context.contentResolver.openInputStream(fotoGuardada.toUri())?.use { entrada ->
                BitmapFactory.decodeStream(entrada)
            }
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
fun DialogoFotoAmpliada(
    titulo: String,
    fotoUri: String,
    colorAcento: Color,
    onCambiarFoto: () -> Unit,
    onCerrar: () -> Unit
) {
    val context = LocalContext.current
    val tarjeta = colorResource(id = R.color.superficie_lino)
    val fondoImagen = colorResource(id = R.color.superficie_piedra)
    val borde = colorResource(id = R.color.borde_sutil)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val textoClaro = colorResource(id = R.color.superficie_lino)

    val bitmapGrande = remember(fotoUri) {
        cargarBitmapAltaCalidadSeguro(context, fotoUri)
    }

    Dialog(onDismissRequest = onCerrar) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(180)) + scaleIn(
                initialScale = 0.9f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.92f)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = tarjeta,
                border = BorderStroke(1.dp, borde),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = titulo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tintaPrincipal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onCerrar,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Cerrar",
                                tint = tintaSecundaria
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(fondoImagen),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bitmapGrande != null) {
                            Image(
                                bitmap = bitmapGrande.asImageBitmap(),
                                contentDescription = titulo,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = "Imagen no disponible",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tintaSecundaria
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCerrar,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, borde),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cerrar", color = tintaPrincipal)
                        }
                        Button(
                            onClick = {
                                onCerrar()
                                onCambiarFoto()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorAcento,
                                contentColor = textoClaro
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cambiar", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}