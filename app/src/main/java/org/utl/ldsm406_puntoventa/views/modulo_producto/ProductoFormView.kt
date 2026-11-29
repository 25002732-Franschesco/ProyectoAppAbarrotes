package org.utl.ldsm406_puntoventa.views.modulo_producto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.Producto

private class OpcionCatProd(
    val nombre: String,
    val icono: ImageVector
)

private val listaCatsProd = listOf(
    OpcionCatProd("Bebidas", Icons.Default.LocalDrink),
    OpcionCatProd("Botanas y Dulces", Icons.Default.Cookie),
    OpcionCatProd("Lácteos", Icons.Default.EggAlt),
    OpcionCatProd("Abarrotes", Icons.Default.Inventory2),
    OpcionCatProd("Panadería", Icons.Default.BakeryDining),
    OpcionCatProd("Frutas y Verduras", Icons.Default.Eco),
    OpcionCatProd("Carnes y Embutidos", Icons.Default.SetMeal),
    OpcionCatProd("Limpieza", Icons.Default.CleaningServices),
    OpcionCatProd("Cuidado Personal", Icons.Default.Sanitizer),
    OpcionCatProd("Congelados", Icons.Default.AcUnit),
    OpcionCatProd("Mascotas", Icons.Default.Pets),
    OpcionCatProd("Varios", Icons.Default.Category)
)

private val preciosRapidos = listOf(5.0, 10.0, 15.0, 20.0, 25.0, 50.0)

private fun limpiarPrecio(texto: String): String {
    val limpio = texto.replace(',', '.')
    var salida = ""
    var yaHayPunto = false

    for (i in limpio.indices) {
        val c = limpio[i]
        if (c.isDigit()) {
            salida += c
        } else if (c == '.' && !yaHayPunto) {
            salida += c
            yaHayPunto = true
        }
    }

    val partes = salida.split('.')
    if (partes.size == 2 && partes[1].length > 2) {
        return partes[0] + "." + partes[1].substring(0, 2)
    }
    return salida
}

@Composable
fun ProductoFormView(
    productoEditar: Producto? = null,
    onGuardar: (Producto) -> Unit,
    onEliminar: () -> Unit = {},
    onCancelar: () -> Unit
) {
    var nombre by rememberSaveable(productoEditar) { mutableStateOf(productoEditar?.nombre ?: "") }
    var desc by rememberSaveable(productoEditar) { mutableStateOf(productoEditar?.descripcion ?: "") }
    var precio by rememberSaveable(productoEditar) { mutableStateOf(productoEditar?.precio?.toString() ?: "") }
    var stock by rememberSaveable(productoEditar) { mutableStateOf(productoEditar?.existencia?.toString() ?: "") }
    var cat by rememberSaveable(productoEditar) { mutableStateOf(productoEditar?.categoria ?: "") }
    var error by rememberSaveable { mutableStateOf<Int?>(null) }

    val naranja = colorResource(id = R.color.naranja_4)
    val fondoPantalla = colorResource(id = R.color.crema_1)
    val fondoCampo = colorResource(id = R.color.crema_fondo)
    val bordeSuave = colorResource(id = R.color.crema_3)
    val cafeOscuro = colorResource(id = R.color.cafe_5)
    val cafeClaro = colorResource(id = R.color.cafe_4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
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
                    val titulo = if (productoEditar == null) {
                        R.string.product_form_new_title
                    } else {
                        R.string.product_form_edit_title
                    }
                    Text(
                        text = stringResource(id = titulo),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = cafeOscuro
                    )
                    Text(
                        text = stringResource(id = R.string.product_form_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = cafeClaro
                    )
                }
            }

            IconButton(
                onClick = onCancelar,
                modifier = Modifier
                    .size(40.dp)
                    .background(bordeSuave.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(id = R.string.action_cancel),
                    tint = cafeOscuro
                )
            }
        }

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text(stringResource(id = R.string.field_name)) },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.ShoppingBag, null, tint = naranja) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = desc,
            onValueChange = { desc = it },
            label = { Text(stringResource(id = R.string.field_description)) },
            leadingIcon = { Icon(Icons.Default.Description, null, tint = naranja) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = precio,
                onValueChange = { precio = limpiarPrecio(it) },
                label = { Text(stringResource(id = R.string.field_price)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = { Icon(Icons.Default.LocalOffer, null, tint = naranja) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(preciosRapidos.size) { i ->
                    val monto = preciosRapidos[i]
                    Surface(
                        onClick = {
                            val actual = precio.toDoubleOrNull() ?: 0.0
                            val suma = actual + monto
                            precio = if (suma % 1.0 == 0.0) {
                                suma.toInt().toString()
                            } else {
                                "%.2f".format(suma)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = fondoCampo,
                        border = BorderStroke(1.dp, bordeSuave)
                    ) {
                        Text(
                            text = "+$" + monto.toInt(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = naranja,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = stock,
            onValueChange = { texto ->
                var soloNums = ""
                for (i in texto.indices) {
                    if (texto[i].isDigit()) {
                        soloNums += texto[i]
                    }
                }
                stock = soloNums
            },
            label = { Text(stringResource(id = R.string.field_stock)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            leadingIcon = { Icon(Icons.Default.ProductionQuantityLimits, null, tint = naranja) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Category,
                    contentDescription = null,
                    tint = naranja,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(id = R.string.field_category),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = cafeOscuro
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(listaCatsProd.size) { i ->
                    val item = listaCatsProd[i]
                    val elegida = cat.equals(item.nombre, ignoreCase = true)
                    val fondo = if (elegida) naranja else fondoCampo
                    val borde = if (elegida) naranja else bordeSuave
                    val colorIcono = if (elegida) Color.White else naranja
                    val colorTexto = if (elegida) Color.White else cafeOscuro

                    Surface(
                        onClick = { cat = item.nombre },
                        shape = RoundedCornerShape(12.dp),
                        color = fondo,
                        border = BorderStroke(1.dp, borde)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = item.icono,
                                contentDescription = item.nombre,
                                tint = colorIcono,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = item.nombre,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorTexto
                            )
                        }
                    }
                }
            }
        }

        if (error != null) {
            Text(
                text = stringResource(id = error!!),
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (productoEditar != null) {
                Button(
                    onClick = onEliminar,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = fondoCampo
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = stringResource(id = R.string.action_delete))
                }
            }

            Button(
                onClick = {
                    val precioNum = precio.toDoubleOrNull()
                    val stockNum = stock.toIntOrNull()

                    if (nombre.trim().isEmpty()) {
                        error = R.string.error_product_name_required
                    } else if (desc.trim().isEmpty()) {
                        error = R.string.error_product_description_required
                    } else if (precioNum == null) {
                        error = R.string.error_product_price_invalid
                    } else if (stockNum == null) {
                        error = R.string.error_product_stock_invalid
                    } else if (cat.trim().isEmpty()) {
                        error = R.string.error_product_category_required
                    } else {
                        error = null
                        val idActual = if (productoEditar != null) productoEditar.id else 0
                        onGuardar(
                            Producto(
                                id = idActual,
                                nombre = nombre.trim(),
                                descripcion = desc.trim(),
                                precio = precioNum,
                                existencia = stockNum,
                                categoria = cat.trim()
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = naranja,
                    contentColor = fondoCampo
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                val textoBoton = if (productoEditar == null) {
                    R.string.action_save
                } else {
                    R.string.action_update
                }
                Text(text = stringResource(id = textoBoton), fontWeight = FontWeight.Bold)
            }
        }
    }
}