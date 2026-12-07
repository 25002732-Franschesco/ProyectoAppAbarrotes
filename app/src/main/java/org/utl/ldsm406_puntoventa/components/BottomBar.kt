package org.utl.ldsm406_puntoventa.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AppRegistration
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AppRegistration
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.utl.ldsm406_puntoventa.R

private data class ItemBarra(
    val index: Int,
    val titulo: String,
    val iconoActivo: ImageVector,
    val iconoInactivo: ImageVector
)

@Composable
fun BottonBar(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val fondoBarra = colorResource(id = R.color.dock_fondo)
    val bordeBarra = colorResource(id = R.color.dock_borde)
    val pildoraActiva = colorResource(id = R.color.acento_primario_suave)
    val colorActivo = colorResource(id = R.color.dock_texto_activo)
    val colorInactivo = colorResource(id = R.color.dock_texto_inactivo)
    val brilloCristal = colorResource(id = R.color.superficie_lino)

    val formaDock = RoundedCornerShape(24.dp)
    val formaPildora = RoundedCornerShape(16.dp)

    val items = listOf(
        ItemBarra(0, stringResource(id = R.string.nav_home), Icons.Rounded.Home, Icons.Outlined.Home),
        ItemBarra(1, stringResource(id = R.string.nav_register), Icons.Rounded.AppRegistration, Icons.Outlined.AppRegistration),
        ItemBarra(2, stringResource(id = R.string.nav_catalog), Icons.Rounded.Inventory2, Icons.Outlined.Inventory2),
        ItemBarra(3, stringResource(id = R.string.nav_cart), Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
        ItemBarra(4, stringResource(id = R.string.nav_dashboard), Icons.Rounded.Analytics, Icons.Outlined.Analytics)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = formaDock,
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        brilloCristal.copy(alpha = 0.85f),
                        bordeBarra.copy(alpha = 0.9f)
                    )
                )
            ),
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                fondoBarra.copy(alpha = 0.90f),
                                fondoBarra.copy(alpha = 0.80f)
                            )
                        )
                    )
            ) {
                // Reflejo superior sutil tipo cristal líquido
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    brilloCristal.copy(alpha = 0.42f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in items.indices) {
                        val item = items[i]
                        val activa = selectedItem == item.index
                        val interaccion = remember { MutableInteractionSource() }

                        Box(
                            modifier = Modifier
                                .height(46.dp)
                                .clip(formaPildora)
                                .background(
                                    if (activa) {
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                brilloCristal.copy(alpha = 0.55f),
                                                pildoraActiva.copy(alpha = 0.95f)
                                            )
                                        )
                                    } else {
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Transparent)
                                        )
                                    }
                                )
                                .clickable(
                                    interactionSource = interaccion,
                                    indication = null,
                                    onClick = { onItemSelected(item.index) }
                                )
                                .padding(horizontal = if (activa) 12.dp else 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (activa) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = item.iconoActivo,
                                        contentDescription = item.titulo,
                                        tint = colorActivo,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = item.titulo,
                                        color = colorActivo,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = item.iconoInactivo,
                                    contentDescription = item.titulo,
                                    tint = colorInactivo,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBottonBar() {
    BottonBar(selectedItem = 0, onItemSelected = {})
}