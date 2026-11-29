package org.utl.ldsm406_puntoventa.views.modulo_register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.usuario.Usuario

@Composable
fun RegisterFormView(
    onGuardar: (Usuario) -> Unit,
    onCancelar: () -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var user by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var pass2 by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<Int?>(null) }

    val naranjaOscuro = colorResource(id = R.color.naranja_5)
    val naranja = colorResource(id = R.color.naranja_4)
    val naranjaClaro = colorResource(id = R.color.naranja_3)
    val fondoCrema = colorResource(id = R.color.crema_1)
    val blancoCrema = colorResource(id = R.color.crema_fondo)
    val bordeSuave = colorResource(id = R.color.crema_3)
    val cafeOscuro = colorResource(id = R.color.cafe_5)
    val cafeClaro = colorResource(id = R.color.cafe_4)

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = naranja,
        unfocusedBorderColor = bordeSuave,
        focusedLabelColor = naranja,
        unfocusedLabelColor = cafeClaro,
        focusedTextColor = cafeOscuro,
        unfocusedTextColor = cafeOscuro
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(naranjaOscuro, naranjaClaro)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = fondoCrema,
            shadowElevation = 4.dp,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = naranja,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(id = R.string.register_user_title),
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = blancoCrema,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = fondoCrema),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text(stringResource(id = R.string.field_full_name)) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = naranja) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = coloresCampo
                )

                OutlinedTextField(
                    value = user,
                    onValueChange = { user = it },
                    label = { Text(stringResource(id = R.string.field_username)) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = naranja) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = coloresCampo
                )

                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text(stringResource(id = R.string.field_password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = naranja) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = coloresCampo
                )

                OutlinedTextField(
                    value = pass2,
                    onValueChange = { pass2 = it },
                    label = { Text(stringResource(id = R.string.field_confirm_password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = naranja) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = coloresCampo
                )

                if (error != null) {
                    Text(
                        text = stringResource(id = error!!),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (nombre.trim().isEmpty()) {
                            error = R.string.error_full_name_required
                        } else if (user.trim().isEmpty()) {
                            error = R.string.error_username_required
                        } else if (pass.trim().isEmpty()) {
                            error = R.string.error_password_required
                        } else if (pass2.trim().isEmpty()) {
                            error = R.string.error_confirm_password_required
                        } else if (pass.trim() != pass2.trim()) {
                            error = R.string.error_passwords_mismatch
                        } else {
                            error = null
                            onGuardar(
                                Usuario(
                                    id = 0,
                                    nombre = nombre.trim(),
                                    usuario = user.trim(),
                                    password = pass.trim()
                                )
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = naranja,
                        contentColor = blancoCrema
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(text = stringResource(id = R.string.nav_register), fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onCancelar,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = cafeClaro),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(text = stringResource(id = R.string.action_cancel), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}