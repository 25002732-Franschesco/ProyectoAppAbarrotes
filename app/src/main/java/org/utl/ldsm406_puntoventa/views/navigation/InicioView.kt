package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AppRegistration
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import kotlinx.coroutines.delay
import org.utl.ldsm406_puntoventa.R

@Composable
fun InicioView(
    onItemSelected: (Int) -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val fondo = colorResource(id = R.color.crema_1)
    val tarjeta = colorResource(id = R.color.crema_fondo)
    val bordeSuave = colorResource(id = R.color.crema_3)
    val cafe = colorResource(id = R.color.cafe_5)
    val cafeSuave = colorResource(id = R.color.cafe_4)
    val naranjaOscuro = colorResource(id = R.color.naranja_5)
    val naranja = colorResource(id = R.color.naranja_4)
    val naranjaClaro = colorResource(id = R.color.naranja_3)
    val verde = colorResource(id = R.color.verde_4)

    var visibleBanner by remember { mutableStateOf(false) }
    var visibleLista by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visibleBanner = true
        delay(90)
        visibleLista = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(fondo, colorResource(id = R.color.crema_2))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        AnimatedVisibility(
            visible = visibleBanner,
            enter = fadeIn(animationSpec = tween(420)) + slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                initialOffsetY = { -it / 4 }
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(naranjaOscuro, naranja, naranjaClaro)
                        )
                    )
                    .padding(22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 28.dp, y = (-28).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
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
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = stringResource(id = R.string.home_title),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        IconButton(
                            onClick = onCerrarSesion,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = stringResource(id = R.string.home_card_logout_title),
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(id = R.string.home_welcome),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = stringResource(id = R.string.home_subtitle),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Color.White.copy(alpha = 0.94f)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = visibleLista,
            enter = fadeIn(animationSpec = tween(450)) + slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                initialOffsetY = { it / 5 }
            )
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.home_quick_access),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = cafe
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = naranja.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = stringResource(id = R.string.home_options),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = naranjaOscuro,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                TarjetaMenu(
                    titulo = "Caja / Venta rápida",
                    desc = "Agrega productos al carrito, calcula cambio y descuenta existencia",
                    icono = Icons.Default.PointOfSale,
                    color = verde,
                    fondoTarjeta = tarjeta,
                    bordeTarjeta = bordeSuave,
                    textoOscuro = cafe,
                    textoSuave = cafeSuave,
                    onClick = { onItemSelected(3) }
                )

                TarjetaMenu(
                    titulo = "Catálogo (Productos y Surtidores)",
                    desc = "Consulta y administra tus productos y proveedores desde un solo lugar",
                    icono = Icons.Default.Inventory2,
                    color = naranja,
                    fondoTarjeta = tarjeta,
                    bordeTarjeta = bordeSuave,
                    textoOscuro = cafe,
                    textoSuave = cafeSuave,
                    onClick = { onItemSelected(2) }
                )

                TarjetaMenu(
                    titulo = stringResource(id = R.string.home_card_register_title),
                    desc = stringResource(id = R.string.home_card_register_desc),
                    icono = Icons.Default.AppRegistration,
                    color = naranjaOscuro,
                    fondoTarjeta = tarjeta,
                    bordeTarjeta = bordeSuave,
                    textoOscuro = cafe,
                    textoSuave = cafeSuave,
                    onClick = { onItemSelected(1) }
                )
            }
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
    bordeTarjeta: Color,
    textoOscuro: Color,
    textoSuave: Color,
    onClick: () -> Unit
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionada by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionada) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    )

    Card(
        onClick = onClick,
        interactionSource = interaccion,
        modifier = Modifier
            .fillMaxWidth()
            .scale(escala)
            .shadow(6.dp, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, bordeTarjeta),
        colors = CardDefaults.cardColors(containerColor = fondoTarjeta)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                color.copy(alpha = 0.20f),
                                color.copy(alpha = 0.08f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(23.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textoOscuro
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = desc,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = textoSuave
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = color,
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