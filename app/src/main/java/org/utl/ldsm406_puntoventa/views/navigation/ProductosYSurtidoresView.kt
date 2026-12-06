package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.Producto
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel
import org.utl.ldsm406_puntoventa.data.surtidor.Surtidor
import org.utl.ldsm406_puntoventa.data.surtidor.SurtidorViewModel
import org.utl.ldsm406_puntoventa.views.modulo_producto.ProductoFormView
import org.utl.ldsm406_puntoventa.views.modeulo_surtidor.SurtidorFormView

@Composable
fun ProductosYSurtidoresView(
    productoViewModel: ProductoViewModel = viewModel(),
    surtidorViewModel: SurtidorViewModel = viewModel()
) {
    val listaProd by productoViewModel.productos.collectAsState()
    val listaSurt by surtidorViewModel.listaSurtidores.collectAsState()

    var abrirFormProd by remember { mutableStateOf(false) }
    var prodEditar by remember { mutableStateOf<Producto?>(null) }

    var abrirFormSurt by remember { mutableStateOf(false) }
    var surtEditar by remember { mutableStateOf<Surtidor?>(null) }

    val fondoArriba = colorResource(id = R.color.crema_1)
    val fondoAbajo = colorResource(id = R.color.crema_3)
    val tarjeta = colorResource(id = R.color.crema_fondo)
    val borde = colorResource(id = R.color.crema_3)
    val textoBoton = colorResource(id = R.color.crema_fondo)
    val naranja = colorResource(id = R.color.naranja_4)
    val verde = colorResource(id = R.color.verde_4)
    val cafeOscuro = colorResource(id = R.color.cafe_5)
    val cafeClaro = colorResource(id = R.color.cafe_4)

    if (abrirFormProd) {
        ProductoFormView(
            productoEditar = prodEditar,
            onGuardar = { prodGuardado ->
                productoViewModel.guardar(prodGuardado) {
                    abrirFormProd = false
                    prodEditar = null
                }
            },
            onEliminar = {
                if (prodEditar != null) {
                    productoViewModel.eliminar(prodEditar!!)
                    abrirFormProd = false
                    prodEditar = null
                }
            },
            onCancelar = {
                abrirFormProd = false
                prodEditar = null
            }
        )
    } else if (abrirFormSurt) {
        SurtidorFormView(
            surtidorEditar = surtEditar,
            onGuardar = { surtGuardado ->
                surtidorViewModel.guardar(surtGuardado) {
                    abrirFormSurt = false
                    surtEditar = null
                }
            },
            onEliminar = {
                if (surtEditar != null) {
                    surtidorViewModel.eliminar(surtEditar!!)
                    abrirFormSurt = false
                    surtEditar = null
                }
            },
            onCancelar = {
                abrirFormSurt = false
                surtEditar = null
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(fondoArriba, fondoAbajo)
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = tarjeta,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = naranja.copy(alpha = 0.15f),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PlaylistAdd,
                                contentDescription = null,
                                tint = naranja
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(id = R.string.register_panel_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = cafeOscuro
                        )
                        Text(
                            text = stringResource(id = R.string.register_panel_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = cafeClaro
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, borde),
                colors = CardDefaults.cardColors(containerColor = tarjeta),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.products_section_count, listaProd.size),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cafeOscuro
                        )
                        Button(
                            onClick = {
                                prodEditar = null
                                abrirFormProd = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = naranja,
                                contentColor = textoBoton
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = stringResource(id = R.string.action_add))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(listaProd.size) { i ->
                            val producto = listaProd[i]
                            ProductoCard(
                                producto = producto,
                                onAbrirAcciones = {
                                    prodEditar = producto
                                    abrirFormProd = true
                                }
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, borde),
                colors = CardDefaults.cardColors(containerColor = tarjeta),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.suppliers_section_count, listaSurt.size),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cafeOscuro
                        )
                        Button(
                            onClick = {
                                surtEditar = null
                                abrirFormSurt = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = verde,
                                contentColor = textoBoton
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = stringResource(id = R.string.action_add))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(listaSurt.size) { i ->
                            val surtidor = listaSurt[i]
                            SurtidorCard(
                                surtidor = surtidor,
                                onAbrirAcciones = {
                                    surtEditar = surtidor
                                    abrirFormSurt = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}