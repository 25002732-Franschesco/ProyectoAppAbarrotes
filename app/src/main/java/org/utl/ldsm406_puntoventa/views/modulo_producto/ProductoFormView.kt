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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.producto.Producto

private val listaCatsProd = listOf(
    "Bebidas",
    "Botanas y Dulces",
    "Lácteos",
    "Abarrotes",
    "Panadería",
    "Frutas y Verduras",
    "Carnes y Embutidos",
    "Limpieza",
    "Cuidado Personal",
    "Congelados",
    "Mascotas",
    "Varios"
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

    val fondoPantalla = colorResource(id = R.color.base_arena)
    val tarjeta = colorResource(id = R.color.superficie_lino)
    val brilloCristal = colorResource(id = R.color.superficie_lino)
    val borde = colorResource(id = R.color.dock_borde)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val textoClaro = colorResource(id = R.color.superficie_lino)
    val naranja = colorResource(id = R.color.acento_primario)
    val naranjaFuerte = colorResource(id = R.color.acento_primario_fuerte)
    val naranjaSuave = colorResource(id = R.color.acento_primario_suave)
    val rojo = colorResource(id = R.color.estado_error)
    val rojoSuave = colorResource(id = R.color.estado_error_suave)

    val campoColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = tarjeta.copy(alpha = 0.92f),
        unfocusedContainerColor = tarjeta.copy(alpha = 0.78f),
        focusedBorderColor = naranja,
        unfocusedBorderColor = borde,
        focusedLabelColor = naranja,
        unfocusedLabelColor = tintaSecundaria,
        cursorColor = naranja,
        focusedTextColor = tintaPrincipal,
        unfocusedTextColor = tintaPrincipal
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val titulo = if (productoEditar == null) {
                    R.string.product_form_new_title
                } else {
                    R.string.product_form_edit_title
                }
                Text(
                    text = stringResource(id = titulo),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = tintaPrincipal
                )
                Text(
                    text = stringResource(id = R.string.product_form_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = tintaSecundaria
                )
            }

            Surface(
                onClick = onCancelar,
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            brilloCristal.copy(alpha = 0.9f),
                            borde.copy(alpha = 0.85f)
                        )
                    )
                ),
                shadowElevation = 3.dp
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    tarjeta.copy(alpha = 0.94f),
                                    tarjeta.copy(alpha = 0.82f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(id = R.string.action_cancel),
                        tint = tintaSecundaria
                    )
                }
            }
        }

        // Tarjeta de formulario con acabado Liquid Glass
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        brilloCristal.copy(alpha = 0.95f),
                        borde.copy(alpha = 0.88f)
                    )
                )
            ),
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                tarjeta.copy(alpha = 0.95f),
                                tarjeta.copy(alpha = 0.85f)
                            )
                        )
                    )
            ) {
                // Reflejo superior tipo cristal líquido
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    brilloCristal.copy(alpha = 0.52f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            nombre = it
                            error = null
                        },
                        label = { Text(stringResource(id = R.string.field_name)) },
                        leadingIcon = { Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = naranja) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = campoColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = desc,
                        onValueChange = {
                            desc = it
                            error = null
                        },
                        label = { Text(stringResource(id = R.string.field_description)) },
                        leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null, tint = naranja) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = campoColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = precio,
                        onValueChange = {
                            precio = limpiarPrecio(it)
                            error = null
                        },
                        label = { Text(stringResource(id = R.string.field_price)) },
                        leadingIcon = { Icon(Icons.Outlined.Sell, contentDescription = null, tint = naranja) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = campoColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    error = null
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Transparent,
                                border = BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            brilloCristal.copy(alpha = 0.85f),
                                            naranja.copy(alpha = 0.25f)
                                        )
                                    )
                                ),
                                shadowElevation = 2.dp
                            ) {
                                Box(
                                    modifier = Modifier.background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                brilloCristal.copy(alpha = 0.5f),
                                                naranjaSuave.copy(alpha = 0.92f)
                                            )
                                        )
                                    )
                                ) {
                                    Text(
                                        text = "+$" + monto.toInt(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = naranja,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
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
                            error = null
                        },
                        label = { Text(stringResource(id = R.string.field_stock)) },
                        leadingIcon = { Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = naranja) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = campoColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = stringResource(id = R.string.field_category),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = tintaSecundaria
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listaCatsProd.size) { i ->
                            val nombreCat = listaCatsProd[i]
                            val elegida = cat.equals(nombreCat, ignoreCase = true)
                            Surface(
                                onClick = {
                                    cat = nombreCat
                                    error = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Transparent,
                                border = BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            if (elegida) brilloCristal.copy(alpha = 0.7f) else brilloCristal.copy(alpha = 0.85f),
                                            if (elegida) naranjaFuerte else borde
                                        )
                                    )
                                ),
                                shadowElevation = if (elegida) 4.dp else 2.dp
                            ) {
                                Box(
                                    modifier = Modifier.background(
                                        brush = Brush.verticalGradient(
                                            colors = if (elegida) {
                                                listOf(naranja.copy(alpha = 0.94f), naranjaFuerte.copy(alpha = 0.90f))
                                            } else {
                                                listOf(tarjeta.copy(alpha = 0.92f), tarjeta.copy(alpha = 0.80f))
                                            }
                                        )
                                    )
                                ) {
                                    Text(
                                        text = nombreCat,
                                        fontSize = 13.sp,
                                        fontWeight = if (elegida) FontWeight.Bold else FontWeight.Medium,
                                        color = if (elegida) textoClaro else tintaPrincipal,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (error != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = rojoSuave.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, rojo.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(id = error!!),
                                color = rojo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (productoEditar != null) {
                            OutlinedButton(
                                onClick = onEliminar,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, rojo.copy(alpha = 0.85f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = rojoSuave.copy(alpha = 0.45f),
                                    contentColor = rojo
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(text = stringResource(id = R.string.action_delete), fontWeight = FontWeight.Bold)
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
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = naranja, contentColor = textoClaro),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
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
        }
    }
}