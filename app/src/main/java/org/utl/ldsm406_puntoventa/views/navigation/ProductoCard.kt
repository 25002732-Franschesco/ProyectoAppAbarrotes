package org.utl.ldsm406_puntoventa.views.navigation

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.Producto

@Composable
fun ProductoCard(
    producto: Producto,
    onAbrirAcciones: () -> Unit = {}
) {
    val context = LocalContext.current
    val pocoStock = producto.existencia <= 5
    val agotado = producto.existencia <= 0

    val fotoBitmap = remember(producto.fotoUri) {
        if (producto.fotoUri.isNotEmpty()) {
            try {
                val entrada = context.contentResolver.openInputStream(Uri.parse(producto.fotoUri))
                val bmp = BitmapFactory.decodeStream(entrada)
                entrada?.close()
                bmp
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (pocoStock) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            } else {
                colorResource(id = R.color.crema_3)
            }
        ),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(id = R.color.crema_fondo)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(colorResource(id = R.color.naranja_4).copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                if (fotoBitmap != null) {
                    Image(
                        bitmap = fotoBitmap.asImageBitmap(),
                        contentDescription = producto.nombre,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = colorResource(id = R.color.naranja_4),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = producto.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.cafe_5),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (pocoStock) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (agotado) "Agotado" else "Poco stock",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(id = R.string.product_category_label, producto.categoria),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(id = R.color.cafe_4),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = stringResource(
                        id = R.string.product_price_stock_label,
                        producto.precio.toString(),
                        producto.existencia.toString()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (pocoStock) {
                        MaterialTheme.colorScheme.error
                    } else {
                        colorResource(id = R.color.verde_4)
                    }
                )

                if (producto.surtidorNombre.isNotEmpty()) {
                    Text(
                        text = "Surtidor: ${producto.surtidorNombre}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(id = R.color.cafe_4),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colorResource(id = R.color.crema_2)
            ) {
                IconButton(
                    onClick = onAbrirAcciones,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opciones",
                        tint = colorResource(id = R.color.cafe_5)
                    )
                }
            }
        }
    }
}