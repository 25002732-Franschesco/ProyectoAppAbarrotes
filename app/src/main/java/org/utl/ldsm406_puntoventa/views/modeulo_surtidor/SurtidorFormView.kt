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
import org.utl.ldsm406_puntoventa.data.surtidor.Surtidor

private class OpcionCategoria(
    val nombre: String,
    val icono: ImageVector
)

private val listaCategorias = listOf(
    OpcionCategoria("Refrescos y Bebidas", Icons.Default.LocalDrink),
    OpcionCategoria("Botanas y Frituras", Icons.Default.Cookie),
    OpcionCategoria("Lácteos y Refrigerados", Icons.Default.EggAlt),
    OpcionCategoria("Abarrotes al Mayoreo", Icons.Default.Inventory2),
    OpcionCategoria("Pan y Tortillería", Icons.Default.BakeryDining),
    OpcionCategoria("Carnicería y Embutidos", Icons.Default.SetMeal),
    OpcionCategoria("Frutas y Verduras", Icons.Default.Eco),
    OpcionCategoria("Limpieza y Químicos", Icons.Default.CleaningServices),
    OpcionCategoria("Higiene y Farmacia", Icons.Default.MedicalServices),
    OpcionCategoria("Hielo y Congelados", Icons.Default.AcUnit),
    OpcionCategoria("Alimento para Mascotas", Icons.Default.Pets),
    OpcionCategoria("Distribuidor General", Icons.Default.LocalShipping)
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

    val verde = colorResource(id = R.color.verde_4)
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
                    color = verde.copy(alpha = 0.15f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = verde
                        )
                    }
                }
                Column {
                    val titulo = if (surtidorEditar == null) {
                        R.string.supplier_form_new_title
                    } else {
                        R.string.supplier_form_edit_title
                    }
                    Text(
                        text = stringResource(id = titulo),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = cafeOscuro
                    )
                    Text(
                        text = stringResource(id = R.string.supplier_form_subtitle),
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
            leadingIcon = { Icon(Icons.Default.Business, null, tint = verde) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = desc,
            onValueChange = { desc = it },
            label = { Text(stringResource(id = R.string.field_description)) },
            leadingIcon = { Icon(Icons.Default.Description, null, tint = verde) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lugar,
            onValueChange = { lugar = it },
            label = { Text(stringResource(id = R.string.field_location)) },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = verde) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = tel,
            onValueChange = { texto ->
                tel = texto.filter { it.isDigit() }.take(10)
            },
            label = { Text(stringResource(id = R.string.field_phone)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            leadingIcon = { Icon(Icons.Default.Phone, null, tint = verde) },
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
                    tint = verde,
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
                items(listaCategorias.size) { i ->
                    val item = listaCategorias[i]
                    val elegida = cat.equals(item.nombre, ignoreCase = true)
                    val fondo = if (elegida) verde else fondoCampo
                    val borde = if (elegida) verde else bordeSuave
                    val colorIcono = if (elegida) Color.White else verde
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
            if (surtidorEditar != null) {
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
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = verde,
                    contentColor = fondoCampo
                ),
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