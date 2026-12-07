package org.utl.ldsm406_puntoventa.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.usuario.UsuarioViewModel

@Composable
fun LogginView(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    usuarioViewModel: UsuarioViewModel = viewModel()
) {
    var usuario by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<Int?>(null) }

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
    val verdeBorde = colorResource(id = R.color.acento_verde)
    val verdeSuave = colorResource(id = R.color.acento_verde_suave)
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
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo circular translúcido con borde de cristal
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
                modifier = Modifier.size(76.dp)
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
                        imageVector = Icons.Outlined.Storefront,
                        contentDescription = stringResource(R.string.login_logo_desc),
                        tint = fondoNaranja,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.login_brand_title),
                color = textoClaro,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.login_brand_subtitle),
                color = textoClaro.copy(alpha = 0.9f),
                fontSize = 14.sp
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
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.login_card_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = tintaPrincipal
                        )

                        OutlinedTextField(
                            value = usuario,
                            onValueChange = {
                                usuario = it
                                error = null
                            },
                            label = { Text(stringResource(R.string.field_username)) },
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
                            label = { Text(stringResource(R.string.field_password)) },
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
                                if (usuario.trim().isEmpty() || pass.trim().isEmpty()) {
                                    error = R.string.error_fill_all_fields
                                } else {
                                    usuarioViewModel.validarLogin(usuario.trim(), pass.trim()) { usuarioEncontrado ->
                                        if (usuarioEncontrado != null) {
                                            onLoginSuccess()
                                        } else {
                                            error = R.string.error_invalid_credentials
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = fondoNaranja,
                                contentColor = textoClaro
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_sign_in),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { onRegisterClick() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, verdeBorde.copy(alpha = 0.75f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = verdeSuave.copy(alpha = 0.45f),
                                contentColor = tintaPrincipal
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.action_create_account),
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