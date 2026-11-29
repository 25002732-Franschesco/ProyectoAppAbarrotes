package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.Producto
import org.utl.ldsm406_puntoventa.data.producto.ProductoViewModel
import org.utl.ldsm406_puntoventa.views.modulo_producto.ProductoFormView

@Composable
fun ProductosView(productoViewModel: ProductoViewModel = viewModel()) {
    val listaProductos by productoViewModel.productos.collectAsState()
    var prodEditar by remember { mutableStateOf<Producto?>(null) }

    val fondo = colorResource(id = R.color.crema_1)
    val naranja = colorResource(id = R.color.naranja_4)
    val cafeOscuro = colorResource(id = R.color.cafe_5)
    val cafeClaro = colorResource(id = R.color.cafe_4)

    if (prodEditar != null) {
        ProductoFormView(
            productoEditar = prodEditar,
            onGuardar = { prodGuardado ->
                productoViewModel.guardar(prodGuardado) {
                    prodEditar = null
                }
            },
            onEliminar = {
                if (prodEditar != null) {
                    productoViewModel.eliminar(prodEditar!!)
                    prodEditar = null
                }
            },
            onCancelar = {
                prodEditar = null
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(fondo)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = naranja.copy(alpha = 0.15f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = naranja
                        )
                    }
                }
                Column {
                    Text(
                        text = stringResource(id = R.string.products_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = cafeOscuro
                    )
                    Text(
                        text = stringResource(id = R.string.products_registered_count, listaProductos.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = cafeClaro
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(listaProductos.size) { i ->
                    val producto = listaProductos[i]
                    ProductoCard(
                        producto = producto,
                        onClick = { prodEditar = producto },
                        onDelete = { productoViewModel.eliminar(producto) }
                    )
                }
            }
        }
    }
}