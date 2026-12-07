package org.utl.ldsm406_puntoventa.views.modulo_register

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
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

    val fondoNaranja = colorResource(id = R.color.acento_primario)
    val naranjaFuerte = colorResource(id = R.color.acento_primario_fuerte)
    val naranjaVivo = colorResource(id = R.color.acento_primario_vivo)
    val naranjaSuave = colorResource(id = R.color.acento_primario_suave)

    val tarjetaBlanca = colorResource(id = R.color.superficie_lino)
    val brilloCristal = colorResource(id = R.color.superficie_lino)
    val bordeCampo = colorResource(id = R.color.dock_borde)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val textoClaro = colorResource(id = R.color.superficie_lino)
    val rojo = colorResource(id = R.color.estado_error)
    val rojoSuave = colorResource(id = R.color.estado_error_suave)

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = tarjetaBlanca.copy(alpha = 0.92f),
        unfocusedContainerColor = tarjetaBlanca.copy(alpha = 0.78f),
        focusedBorderColor = fondoNaranja,
        unfocusedBorderColor = bordeCampo,
        focusedLabelColor = fondoNaranja,
        unfocusedLabelColor = tintaSecundaria,
        cursorColor = fondoNaranja,
        focusedTextColor = tintaPrincipal,
        unfocusedTextColor = tintaPrincipal
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        naranjaVivo,
                        fondoNaranja,
                        naranjaFuerte
                    )
                )
            )
    ) {
        // Reflejo luminoso superior tipo cristal líquido
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.TopCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            brilloCristal.copy(alpha = 0.22f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Insignia circular translúcida con borde de cristal
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            brilloCristal.copy(alpha = 0.9f),
                            brilloCristal.copy(alpha = 0.35f)
                        )
                    )
                ),
                shadowElevation = 8.dp,
                modifier = Modifier.size(72.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    brilloCristal.copy(alpha = 0.96f),
                                    naranjaSuave.copy(alpha = 0.88f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = null,
                        tint = fondoNaranja,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(id = R.string.register_user_title),
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = textoClaro
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Tarjeta principal con acabado Liquid Glass
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            brilloCristal.copy(alpha = 0.95f),
                            bordeCampo.copy(alpha = 0.85f)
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
                                    tarjetaBlanca.copy(alpha = 0.95f),
                                    tarjetaBlanca.copy(alpha = 0.86f)
                                )
                            )
                        )
                ) {
                    // Reflejo superior dentro de la tarjeta
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        brilloCristal.copy(alpha = 0.5f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = {
                                nombre = it
                                error = null
                            },
                            label = { Text(stringResource(id = R.string.field_full_name)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = fondoNaranja
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = coloresCampo,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = user,
                            onValueChange = {
                                user = it
                                error = null
                            },
                            label = { Text(stringResource(id = R.string.field_username)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = fondoNaranja
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = coloresCampo,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = pass,
                            onValueChange = {
                                pass = it
                                error = null
                            },
                            label = { Text(stringResource(id = R.string.field_password)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = fondoNaranja
                                )
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(16.dp),
                            colors = coloresCampo,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = pass2,
                            onValueChange = {
                                pass2 = it
                                error = null
                            },
                            label = { Text(stringResource(id = R.string.field_confirm_password)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = fondoNaranja
                                )
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(16.dp),
                            colors = coloresCampo,
                            modifier = Modifier.fillMaxWidth()
                        )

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

                        Spacer(modifier = Modifier.height(2.dp))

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
                                containerColor = fondoNaranja,
                                contentColor = textoClaro
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.nav_register),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onCancelar,
                            border = BorderStroke(1.dp, bordeCampo.copy(alpha = 0.9f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = tarjetaBlanca.copy(alpha = 0.72f),
                                contentColor = tintaPrincipal
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.action_cancel),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}