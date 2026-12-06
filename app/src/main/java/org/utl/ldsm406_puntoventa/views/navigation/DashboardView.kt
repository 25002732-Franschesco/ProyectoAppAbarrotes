package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel
import org.utl.ldsm406_puntoventa.data.producto.VentaRegistro

@Composable
fun DashboardView(
    productoViewModel: ProductoViewModel = viewModel()
) {
    val ventasHoy = productoViewModel.historialVentas

    var totalVendidoDia = 0.0
    var totalArticulosDia = 0
    for (venta in ventasHoy) {
        totalVendidoDia = totalVendidoDia + venta.total
        totalArticulosDia = totalArticulosDia + venta.totalArticulos
    }

    val cantidadVentas = ventasHoy.size
    val ticketPromedio = if (cantidadVentas > 0) totalVendidoDia / cantidadVentas else 0.0

    val fondo = colorResource(id = R.color.crema_1)
    val tarjeta = colorResource(id = R.color.crema_fondo)
    val borde = colorResource(id = R.color.crema_3)
    val cafeOscuro = colorResource(id = R.color.cafe_5)
    val cafeClaro = colorResource(id = R.color.cafe_4)
    val naranjaOscuro = colorResource(id = R.color.naranja_5)
    val naranja = colorResource(id = R.color.naranja_4)
    val naranjaClaro = colorResource(id = R.color.naranja_3)
    val verde = colorResource(id = R.color.verde_4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(naranjaOscuro, naranja, naranjaClaro)
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.20f),
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dashboard de ventas del día",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Resumen acumulado de cobros y artículos entregados",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricaCard(
                titulo = "Ventas del día",
                valor = "$$totalVendidoDia",
                icono = Icons.Default.AttachMoney,
                acento = verde,
                fondoTarjeta = tarjeta,
                bordeTarjeta = borde,
                textoOscuro = cafeOscuro,
                textoSuave = cafeClaro,
                modifier = Modifier.weight(1f)
            )
            MetricaCard(
                titulo = "Tickets cobrados",
                valor = cantidadVentas.toString(),
                icono = Icons.Default.ReceiptLong,
                acento = naranja,
                fondoTarjeta = tarjeta,
                bordeTarjeta = borde,
                textoOscuro = cafeOscuro,
                textoSuave = cafeClaro,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricaCard(
                titulo = "Artículos vendidos",
                valor = totalArticulosDia.toString(),
                icono = Icons.Default.Inventory2,
                acento = naranjaOscuro,
                fondoTarjeta = tarjeta,
                bordeTarjeta = borde,
                textoOscuro = cafeOscuro,
                textoSuave = cafeClaro,
                modifier = Modifier.weight(1f)
            )
            MetricaCard(
                titulo = "Ticket promedio",
                valor = "$$ticketPromedio",
                icono = Icons.Default.Analytics,
                acento = verde,
                fondoTarjeta = tarjeta,
                bordeTarjeta = borde,
                textoOscuro = cafeOscuro,
                textoSuave = cafeClaro,
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = "Detalle de ventas del día ($cantidadVentas)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = cafeOscuro,
            modifier = Modifier.padding(top = 2.dp)
        )

        if (ventasHoy.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, borde),
                colors = CardDefaults.cardColors(containerColor = tarjeta)
            ) {
                Text(
                    text = "Aún no hay ventas registradas hoy. Cobra desde Caja o usa \"Vender 1 unidad\" en Catálogo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cafeClaro,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(ventasHoy.size) { i ->
                    VentaDiaCard(
                        venta = ventasHoy[i],
                        fondoTarjeta = tarjeta,
                        bordeTarjeta = borde,
                        textoOscuro = cafeOscuro,
                        textoSuave = cafeClaro,
                        acentoMonto = verde
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricaCard(
    titulo: String,
    valor: String,
    icono: ImageVector,
    acento: Color,
    fondoTarjeta: Color,
    bordeTarjeta: Color,
    textoOscuro: Color,
    textoSuave: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, bordeTarjeta),
        colors = CardDefaults.cardColors(containerColor = fondoTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = textoSuave,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = acento.copy(alpha = 0.14f),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icono,
                            contentDescription = null,
                            tint = acento,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = textoOscuro,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VentaDiaCard(
    venta: VentaRegistro,
    fondoTarjeta: Color,
    bordeTarjeta: Color,
    textoOscuro: Color,
    textoSuave: Color,
    acentoMonto: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, bordeTarjeta),
        colors = CardDefaults.cardColors(containerColor = fondoTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Venta #${venta.id}  •  ${venta.totalArticulos} art.",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = textoOscuro
                )
                Text(
                    text = venta.resumenProductos,
                    style = MaterialTheme.typography.bodySmall,
                    color = textoSuave,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (venta.pagoCliente > 0.0) {
                    Text(
                        text = "Pagó: $${venta.pagoCliente}  •  Cambio: $${venta.cambio}",
                        style = MaterialTheme.typography.bodySmall,
                        color = textoSuave
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "$${venta.total}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = acentoMonto
            )
        }
    }
}