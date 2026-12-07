package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AppRegistration
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel
import org.utl.ldsm406_puntoventa.data.surtidor.SurtidorViewModel

private fun fmtIOS(valor: Double): String {
    val limpio = if (valor < 0.0) 0.0 else valor
    return if (limpio % 1.0 == 0.0) {
        limpio.toInt().toString()
    } else {
        "%.2f".format(limpio)
    }
}

@Composable
private fun DatoEnNegrita(
    etiqueta: String,
    valor: String,
    colorEtiqueta: Color,
    colorValor: Color,
    tamanoEtiqueta: Int = 11,
    tamanoValor: Int = 12
) {
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = colorEtiqueta,
                    fontSize = tamanoEtiqueta.sp,
                    fontWeight = FontWeight.Normal
                )
            ) {
                append(etiqueta)
            }
            withStyle(
                SpanStyle(
                    color = colorValor,
                    fontSize = tamanoValor.sp,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(valor)
            }
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun InicioView(
    onItemSelected: (Int) -> Unit = {},
    onIrACorteCaja: (() -> Unit)? = null,
    onIrAFiados: (() -> Unit)? = null,
    onCerrarSesion: () -> Unit = {},
    productoViewModel: ProductoViewModel = viewModel(),
    surtidorViewModel: SurtidorViewModel = viewModel()
) {
    var mostrarCorteCaja by remember { mutableStateOf(false) }

    if (mostrarCorteCaja) {
        CorteCajaView(
            productoViewModel = productoViewModel,
            onVolver = { mostrarCorteCaja = false }
        )
        return
    }

    val listaProductos by productoViewModel.productos.collectAsState()
    val ventasHoy by productoViewModel.historialVentasFlow.collectAsState()
    val cuentasFiadas by productoViewModel.cuentasFiadas.collectAsState()
    val listaSurtidores by surtidorViewModel.listaSurtidores.collectAsState()

    var totalHoy = 0.0
    var efectivoHoy = 0.0
    var totalArticulos = 0
    for (venta in ventasHoy) {
        totalHoy += venta.total
        totalArticulos += venta.totalArticulos
        if (!venta.metodoPago.equals("Fiado", ignoreCase = true)) {
            efectivoHoy += venta.total
        }
    }

    var stockBajo = 0
    for (prod in listaProductos) {
        if (prod.existencia <= 5) {
            stockBajo += 1
        }
    }

    var saldoFiado = 0.0
    var clientesFiado = 0
    for (cuenta in cuentasFiadas) {
        if (cuenta.saldoPendiente > 0.0) {
            saldoFiado += cuenta.saldoPendiente
            clientesFiado += 1
        }
    }

    val irAFiados = {
        if (onIrAFiados != null) {
            onIrAFiados()
        } else {
            onItemSelected(3)
        }
    }

    val irACorteCaja = {
        if (onIrACorteCaja != null) {
            onIrACorteCaja()
        } else {
            mostrarCorteCaja = true
        }
    }

    val fondoPantalla = colorResource(id = R.color.base_arena)
    val tarjeta = colorResource(id = R.color.superficie_lino)
    val borde = colorResource(id = R.color.dock_borde)
    val brilloCristal = colorResource(id = R.color.superficie_lino)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val textoClaro = colorResource(id = R.color.superficie_lino)

    val naranja = colorResource(id = R.color.acento_primario)
    val naranjaFuerte = colorResource(id = R.color.acento_primario_fuerte)
    val naranjaVivo = colorResource(id = R.color.acento_primario_vivo)
    val naranjaSuave = colorResource(id = R.color.acento_primario_suave)

    val verde = colorResource(id = R.color.acento_verde)
    val verdeSuave = colorResource(id = R.color.acento_verde_suave)

    val ambar = colorResource(id = R.color.acento_ambar)
    val ambarSuave = colorResource(id = R.color.acento_ambar_suave)

    val rojo = colorResource(id = R.color.estado_error)
    val rojoSuave = colorResource(id = R.color.estado_error_suave)

    val hoyTexto = fmtIOS(totalHoy)
    val efectivoTexto = fmtIOS(efectivoHoy)
    val fiadoTexto = fmtIOS(saldoFiado)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .padding(top = 132.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PildoraCristalMetrica(
                    titulo = "Fiados",
                    valor = "$$fiadoTexto",
                    etiqueta = "Cuentas: ",
                    valorExtra = "$clientesFiado",
                    color = ambar,
                    fondo = ambarSuave,
                    brillo = brilloCristal,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = irAFiados)
                )
                PildoraCristalMetrica(
                    titulo = "Stock bajo",
                    valor = stockBajo.toString(),
                    etiqueta = "Total: ",
                    valorExtra = "${listaProductos.size}",
                    color = if (stockBajo > 0) rojo else verde,
                    fondo = if (stockBajo > 0) rojoSuave else verdeSuave,
                    brillo = brilloCristal,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onItemSelected(2) }
                )
                PildoraCristalMetrica(
                    titulo = "Surtidores",
                    valor = listaSurtidores.size.toString(),
                    etiqueta = "Activos: ",
                    valorExtra = "${listaSurtidores.size}",
                    color = naranja,
                    fondo = naranjaSuave,
                    brillo = brilloCristal,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onItemSelected(2) }
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            TarjetaCristalAcceso(
                titulo = stringResource(id = R.string.pos_title),
                etiqueta = "Hoy: ",
                valor = "$$hoyTexto",
                badge = "${ventasHoy.size}",
                colorAcento = naranja,
                fondoAcento = naranjaSuave,
                icono = Icons.Outlined.PointOfSale,
                fondoTarjeta = tarjeta,
                brillo = brilloCristal,
                borde = borde,
                textoPrincipal = tintaPrincipal,
                textoSecundario = tintaSecundaria,
                onClick = { onItemSelected(3) }
            )

            TarjetaCristalAcceso(
                titulo = "Fiados",
                etiqueta = "Cuentas: ",
                valor = "$clientesFiado",
                badge = "$$fiadoTexto",
                colorAcento = ambar,
                fondoAcento = ambarSuave,
                icono = Icons.Outlined.AccountBalanceWallet,
                fondoTarjeta = tarjeta,
                brillo = brilloCristal,
                borde = borde,
                textoPrincipal = tintaPrincipal,
                textoSecundario = tintaSecundaria,
                onClick = irAFiados
            )

            TarjetaCristalAcceso(
                titulo = "Corte de caja",
                etiqueta = "Efectivo: ",
                valor = "$$efectivoTexto",
                badge = "Caja",
                colorAcento = verde,
                fondoAcento = verdeSuave,
                icono = Icons.Outlined.ReceiptLong,
                fondoTarjeta = tarjeta,
                brillo = brilloCristal,
                borde = borde,
                textoPrincipal = tintaPrincipal,
                textoSecundario = tintaSecundaria,
                onClick = irACorteCaja
            )

            TarjetaCristalAcceso(
                titulo = stringResource(id = R.string.home_card_products_title),
                etiqueta = "Stock bajo: ",
                valor = "$stockBajo",
                badge = "${listaProductos.size}",
                colorAcento = if (stockBajo > 0) rojo else verde,
                fondoAcento = if (stockBajo > 0) rojoSuave else verdeSuave,
                icono = Icons.Outlined.Inventory2,
                fondoTarjeta = tarjeta,
                brillo = brilloCristal,
                borde = borde,
                textoPrincipal = tintaPrincipal,
                textoSecundario = tintaSecundaria,
                onClick = { onItemSelected(2) }
            )

            TarjetaCristalAcceso(
                titulo = stringResource(id = R.string.home_card_suppliers_title),
                etiqueta = "Activos: ",
                valor = "${listaSurtidores.size}",
                badge = "${listaSurtidores.size}",
                colorAcento = naranja,
                fondoAcento = naranjaSuave,
                icono = Icons.Outlined.LocalShipping,
                fondoTarjeta = tarjeta,
                brillo = brilloCristal,
                borde = borde,
                textoPrincipal = tintaPrincipal,
                textoSecundario = tintaSecundaria,
                onClick = { onItemSelected(2) }
            )

            TarjetaCristalAcceso(
                titulo = stringResource(id = R.string.home_card_register_title),
                etiqueta = "Items: ",
                valor = "${listaProductos.size + listaSurtidores.size}",
                badge = "Altas",
                colorAcento = naranja,
                fondoAcento = naranjaSuave,
                icono = Icons.Outlined.AppRegistration,
                fondoTarjeta = tarjeta,
                brillo = brilloCristal,
                borde = borde,
                textoPrincipal = tintaPrincipal,
                textoSecundario = tintaSecundaria,
                onClick = { onItemSelected(1) }
            )

            TarjetaCristalAcceso(
                titulo = stringResource(id = R.string.dashboard_title),
                etiqueta = "Artículos: ",
                valor = "$totalArticulos",
                badge = "${ventasHoy.size}",
                colorAcento = verde,
                fondoAcento = verdeSuave,
                icono = Icons.Outlined.Analytics,
                fondoTarjeta = tarjeta,
                brillo = brilloCristal,
                borde = borde,
                textoPrincipal = tintaPrincipal,
                textoSecundario = tintaSecundaria,
                onClick = { onItemSelected(4) }
            )

            Spacer(modifier = Modifier.height(2.dp))

            TarjetaCristalAcceso(
                titulo = stringResource(id = R.string.home_card_logout_title),
                etiqueta = null,
                valor = null,
                badge = null,
                colorAcento = rojo,
                fondoAcento = rojoSuave,
                icono = Icons.AutoMirrored.Outlined.ExitToApp,
                fondoTarjeta = tarjeta,
                brillo = brilloCristal,
                borde = borde,
                textoPrincipal = rojo,
                textoSecundario = tintaSecundaria,
                onClick = onCerrarSesion
            )
        }

        // Encabezado naranja tipo Liquid Glass respetando la barra de estado
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        brilloCristal.copy(alpha = 0.72f),
                        naranjaVivo.copy(alpha = 0.55f)
                    )
                )
            ),
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                naranja.copy(alpha = 0.90f),
                                naranjaFuerte.copy(alpha = 0.84f)
                            )
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    brilloCristal.copy(alpha = 0.28f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storefront,
                                contentDescription = null,
                                tint = textoClaro,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.home_title),
                                color = textoClaro,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "${ventasHoy.size} ventas",
                            color = textoClaro,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            brilloCristal.copy(alpha = 0.28f),
                                            naranjaFuerte.copy(alpha = 0.45f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(99.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = "$$hoyTexto",
                        color = textoClaro,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DatoEnNegrita(
                            etiqueta = "Artículos: ",
                            valor = "$totalArticulos",
                            colorEtiqueta = textoClaro.copy(alpha = 0.88f),
                            colorValor = textoClaro
                        )
                        DatoEnNegrita(
                            etiqueta = "Efectivo: ",
                            valor = "$$efectivoTexto",
                            colorEtiqueta = textoClaro.copy(alpha = 0.88f),
                            colorValor = textoClaro
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PildoraCristalMetrica(
    titulo: String,
    valor: String,
    etiqueta: String,
    valorExtra: String,
    color: Color,
    fondo: Color,
    brillo: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    brillo.copy(alpha = 0.85f),
                    color.copy(alpha = 0.25f)
                )
            )
        ),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            brillo.copy(alpha = 0.45f),
                            fondo.copy(alpha = 0.92f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = titulo,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = valor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                DatoEnNegrita(
                    etiqueta = etiqueta,
                    valor = valorExtra,
                    colorEtiqueta = color.copy(alpha = 0.85f),
                    colorValor = color,
                    tamanoEtiqueta = 10,
                    tamanoValor = 11
                )
            }
        }
    }
}

@Composable
private fun TarjetaCristalAcceso(
    titulo: String,
    etiqueta: String?,
    valor: String?,
    badge: String?,
    colorAcento: Color,
    fondoAcento: Color,
    icono: ImageVector,
    fondoTarjeta: Color,
    brillo: Color,
    borde: Color,
    textoPrincipal: Color,
    textoSecundario: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    brillo.copy(alpha = 0.9f),
                    borde.copy(alpha = 0.9f)
                )
            )
        ),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            fondoTarjeta.copy(alpha = 0.94f),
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
                                brillo.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    brillo.copy(alpha = 0.55f),
                                    fondoAcento.copy(alpha = 0.95f)
                                )
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        tint = colorAcento,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = titulo,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textoPrincipal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (etiqueta != null && valor != null) {
                        DatoEnNegrita(
                            etiqueta = etiqueta,
                            valor = valor,
                            colorEtiqueta = textoSecundario,
                            colorValor = textoPrincipal,
                            tamanoEtiqueta = 11,
                            tamanoValor = 11
                        )
                    }
                }

                if (badge != null) {
                    Text(
                        text = badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorAcento,
                        maxLines = 1,
                        modifier = Modifier
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        brillo.copy(alpha = 0.5f),
                                        fondoAcento.copy(alpha = 0.95f)
                                    )
                                ),
                                shape = RoundedCornerShape(99.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = textoSecundario.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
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