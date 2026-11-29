package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AppRegistration
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.utl.ldsm406_puntoventa.R

@Composable
fun InicioView(
    onItemSelected: (Int) -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val fondo = colorResource(id = R.color.crema_1)
    val tarjeta = colorResource(id = R.color.crema_fondo)
    val cafe = colorResource(id = R.color.cafe_5)
    val cafeSuave = colorResource(id = R.color.cafe_4)
    val naranjaOscuro = colorResource(id = R.color.naranja_5)
    val naranja = colorResource(id = R.color.naranja_4)
    val naranjaClaro = colorResource(id = R.color.naranja_3)
    val verde = colorResource(id = R.color.verde_4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(naranjaOscuro, naranja, naranjaClaro)
                    )
                )
                .padding(24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.2f),
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.home_title),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Text(
                text = stringResource(id = R.string.home_welcome),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.home_subtitle),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.home_quick_access),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = cafe
                )
                Text(
                    text = stringResource(id = R.string.home_options),
                    fontSize = 13.sp,
                    color = cafeSuave
                )
            }

            TarjetaMenu(
                titulo = stringResource(id = R.string.home_card_products_title),
                desc = stringResource(id = R.string.home_card_products_desc),
                icono = Icons.Default.ShoppingCart,
                color = naranja,
                fondoTarjeta = tarjeta,
                textoOscuro = cafe,
                textoSuave = cafeSuave,
                onClick = { onItemSelected(2) }
            )

            TarjetaMenu(
                titulo = stringResource(id = R.string.home_card_suppliers_title),
                desc = stringResource(id = R.string.home_card_suppliers_desc),
                icono = Icons.Default.Factory,
                color = verde,
                fondoTarjeta = tarjeta,
                textoOscuro = cafe,
                textoSuave = cafeSuave,
                onClick = { onItemSelected(3) }
            )

            TarjetaMenu(
                titulo = stringResource(id = R.string.home_card_register_title),
                desc = stringResource(id = R.string.home_card_register_desc),
                icono = Icons.Default.AppRegistration,
                color = Color(0xFF3B82F6),
                fondoTarjeta = tarjeta,
                textoOscuro = cafe,
                textoSuave = cafeSuave,
                onClick = { onItemSelected(1) }
            )

            TarjetaMenu(
                titulo = stringResource(id = R.string.home_card_logout_title),
                desc = stringResource(id = R.string.home_card_logout_desc),
                icono = Icons.AutoMirrored.Filled.ExitToApp,
                color = Color(0xFFD97706),
                fondoTarjeta = tarjeta,
                textoOscuro = cafe,
                textoSuave = cafeSuave,
                onClick = onCerrarSesion
            )
        }
    }
}

@Composable
fun TarjetaMenu(
    titulo: String,
    desc: String,
    icono: ImageVector,
    color: Color,
    fondoTarjeta: Color,
    textoOscuro: Color,
    textoSuave: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = fondoTarjeta)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textoOscuro
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = desc,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    color = textoSuave
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(textoSuave.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = textoSuave,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewInicio() {
    InicioView()
}