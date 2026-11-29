package org.utl.ldsm406_puntoventa.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AppRegistration
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.utl.ldsm406_puntoventa.R

private class OpcionMenu(
    val titulo: Int,
    val icono: ImageVector
)

@Composable
fun BottonBar(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit,
    onCerrarSesion: () -> Unit = {}
) {
    val naranja = colorResource(id = R.color.naranja_4)
    val fondo = colorResource(id = R.color.crema_fondo)
    val cafe = colorResource(id = R.color.cafe_4)

    val opciones = listOf(
        OpcionMenu(R.string.nav_home, Icons.Default.Home),
        OpcionMenu(R.string.nav_register, Icons.Default.AppRegistration),
        OpcionMenu(R.string.nav_products, Icons.Default.ShoppingCart),
        OpcionMenu(R.string.nav_suppliers, Icons.Default.Factory),
        OpcionMenu(R.string.nav_exit, Icons.AutoMirrored.Filled.ExitToApp)
    )

    val forma = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, forma)
            .clip(forma),
        shape = forma,
        color = fondo
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in opciones.indices) {
                val opcion = opciones[i]
                val esSalir = i == opciones.size - 1
                val elegido = selectedItem == i
                val texto = stringResource(id = opcion.titulo)

                val fondoBoton = if (elegido) naranja.copy(alpha = 0.14f) else Color.Transparent
                val colorIcono = if (elegido) naranja else cafe

                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(fondoBoton)
                        .clickable {
                            if (esSalir) {
                                onCerrarSesion()
                            } else {
                                onItemSelected(i)
                            }
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = opcion.icono,
                        contentDescription = texto,
                        tint = colorIcono,
                        modifier = Modifier.size(22.dp)
                    )

                    AnimatedVisibility(visible = elegido) {
                        Text(
                            text = texto,
                            color = naranja,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBottonBar() {
    BottonBar(selectedItem = 0, onItemSelected = {}, onCerrarSesion = {})
}