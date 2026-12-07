package org.utl.ldsm406_puntoventa.views.modeulo_surtidor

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
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Store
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
import org.utl.ldsm406_puntoventa.data.surtidor.Surtidor

private val listaCategorias = listOf(
    "Refrescos y Bebidas",
    "Botanas y Frituras",
    "Lácteos y Refrigerados",
    "Abarrotes al Mayoreo",
    "Pan y Tortillería",
    "Carnicería y Embutidos",
    "Frutas y Verduras",
    "Limpieza y Químicos",
    "Higiene y Farmacia",
    "Hielo y Congelados",
    "Alimento para Mascotas",
    "Distribuidor General"
)

@Composable
fun SurtidorFormView(
    surtidorEditar: Surtidor? = null,
    onGuardar: (Surtidor) -> Unit,
    onEliminar: () -> Unit = {},
    onCancelar: () -> Unit
) {
    var nombre by rememberSaveable(surtidorEditar) { mutableStateOf(surtidorEditar?.nombre ?: "") }
    var desc by rememberSaveable(surtidorEditar) { mutableStateOf(surtidorEditar?.descripcion ?: "") }
    var lugar by rememberSaveable(surtidorEditar) { mutableStateOf(surtidorEditar?.ubicacion ?: "") }
    var tel by rememberSaveable(surtidorEditar) {
        mutableStateOf(surtidorEditar?.numerotelefonico?.filter { it.isDigit() }?.take(10) ?: "")
    }
    var cat by rememberSaveable(surtidorEditar) { mutableStateOf(surtidorEditar?.categoria ?: "") }
    var error by rememberSaveable { mutableStateOf<Int?>(null) }

    val fondoPantalla = colorResource(id = R.color.base_arena)
    val tarjeta = colorResource(id = R.color.superficie_lino)
    val brilloCristal = colorResource(id = R.color.superficie_lino)
    val borde = colorResource(id = R.color.dock_borde)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val textoClaro = colorResource(id = R.color.superficie_lino)
    val verde = colorResource(id = R.color.acento_verde)
    val verdeFuerte = colorResource(id = R.color.acento_verde_fuerte)
    val rojo = colorResource(id = R.color.estado_error)
    val rojoSuave = colorResource(id = R.color.estado_error_suave)

    val campoColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = tarjeta.copy(alpha = 0.92f),
        unfocusedContainerColor = tarjeta.copy(alpha = 0.78f),
        focusedBorderColor = verde,
        unfocusedBorderColor = borde,
        focusedLabelColor = verde,
        unfocusedLabelColor = tintaSecundaria,
        cursorColor = verde,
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
                val titulo = if (surtidorEditar == null) {
                    R.string.supplier_form_new_title
                } else {
                    R.string.supplier_form_edit_title
                }
                Text(
                    text = stringResource(id = titulo),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = tintaPrincipal
                )
                Text(
                    text = stringResource(id = R.string.supplier_form_subtitle),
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
                        leadingIcon = { Icon(Icons.Outlined.Store, contentDescription = null, tint = verde) },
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
                        leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null, tint = verde) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = campoColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = lugar,
                        onValueChange = {
                            lugar = it
                            error = null
                        },
                        label = { Text(stringResource(id = R.string.field_location)) },
                        leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = verde) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = campoColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tel,
                        onValueChange = { texto ->
                            tel = texto.filter { it.isDigit() }.take(10)
                            error = null
                        },
                        label = { Text(stringResource(id = R.string.field_phone)) },
                        leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = verde) },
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
                        items(listaCategorias.size) { i ->
                            val nombreCat = listaCategorias[i]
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
                                            if (elegida) verdeFuerte else borde
                                        )
                                    )
                                ),
                                shadowElevation = if (elegida) 4.dp else 2.dp
                            ) {
                                Box(
                                    modifier = Modifier.background(
                                        brush = Brush.verticalGradient(
                                            colors = if (elegida) {
                                                listOf(verde.copy(alpha = 0.94f), verdeFuerte.copy(alpha = 0.90f))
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
                        if (surtidorEditar != null) {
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
                                if (nombre.trim().isEmpty()) {
                                    error = R.string.error_supplier_name_required
                                } else if (desc.trim().isEmpty()) {
                                    error = R.string.error_supplier_description_required
                                } else if (lugar.trim().isEmpty()) {
                                    error = R.string.error_supplier_location_required
                                } else if (tel.trim().isEmpty()) {
                                    error = R.string.error_supplier_phone_required
                                } else if (cat.trim().isEmpty()) {
                                    error = R.string.error_supplier_category_required
                                } else {
                                    error = null
                                    val idActual = if (surtidorEditar != null) surtidorEditar.id else 0
                                    onGuardar(
                                        Surtidor(
                                            id = idActual,
                                            nombre = nombre.trim(),
                                            descripcion = desc.trim(),
                                            ubicacion = lugar.trim(),
                                            numerotelefonico = tel.trim(),
                                            categoria = cat.trim()
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = verde, contentColor = textoClaro),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            val textoBoton = if (surtidorEditar == null) {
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