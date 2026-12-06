package org.utl.ldsm406_puntoventa.views.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import org.utl.ldsm406_puntoventa.R
import org.utl.ldsm406_puntoventa.data.surtidor.Surtidor
import org.utl.ldsm406_puntoventa.data.surtidor.SurtidorViewModel
import org.utl.ldsm406_puntoventa.views.modeulo_surtidor.SurtidorFormView
import java.io.File

private fun crearUriSurtidor(context: Context): Uri {
    val carpeta = File(context.filesDir, "fotos")
    if (!carpeta.exists()) {
        carpeta.mkdirs()
    }
    val archivo = File(carpeta, "surtidor_" + System.currentTimeMillis() + ".jpg")
    return FileProvider.getUriForFile(context, context.packageName + ".provider", archivo)
}

@Composable
fun SurtidoresView(surtidorViewModel: SurtidorViewModel = viewModel()) {
    val listaSurt by surtidorViewModel.listaSurtidores.collectAsState()
    var surtEditar by remember { mutableStateOf<Surtidor?>(null) }
    var surtOpciones by remember { mutableStateOf<Surtidor?>(null) }
    var surtEliminar by remember { mutableStateOf<Surtidor?>(null) }

    val context = LocalContext.current
    var uriFoto by remember { mutableStateOf<Uri?>(null) }
    var surtFoto by remember { mutableStateOf<Surtidor?>(null) }

    val lanzarCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { tomada ->
        if (tomada && uriFoto != null && surtFoto != null) {
            val surtActualizado = surtFoto!!.copy(fotoUri = uriFoto.toString())
            surtidorViewModel.guardar(surtActualizado) {}
        }
        uriFoto = null
        surtFoto = null
    }

    if (surtEliminar != null) {
        val actualBorrar = surtEliminar!!
        AlertDialog(
            onDismissRequest = { surtEliminar = null },
            containerColor = colorResource(id = R.color.crema_fondo),
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Eliminar surtidor",
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.cafe_5)
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres eliminar a \"${actualBorrar.nombre}\"? Esta acción no se puede deshacer.",
                    color = colorResource(id = R.color.cafe_4)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        surtidorViewModel.eliminar(actualBorrar)
                        surtEliminar = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = colorResource(id = R.color.crema_fondo)
                    )
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { surtEliminar = null },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancelar", color = colorResource(id = R.color.cafe_5))
                }
            }
        )
    }

    if (surtOpciones != null) {
        val actual = surtOpciones!!
        AlertDialog(
            onDismissRequest = { surtOpciones = null },
            containerColor = colorResource(id = R.color.crema_fondo),
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = actual.nombre,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.cafe_5)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (actual.numerotelefonico.trim().isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    surtOpciones = null
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:" + actual.numerotelefonico.trim())
                                    }
                                    context.startActivity(intent)
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = null,
                                tint = colorResource(id = R.color.verde_4)
                            )
                            Text(
                                text = "Llamar al surtidor",
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(id = R.color.cafe_5)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                surtOpciones = null
                                surtEditar = actual
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = colorResource(id = R.color.naranja_4)
                        )
                        Text(
                            text = "Modificar surtidor",
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(id = R.color.cafe_5)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                surtOpciones = null
                                val nuevaUri = crearUriSurtidor(context)
                                uriFoto = nuevaUri
                                surtFoto = actual
                                lanzarCamara.launch(nuevaUri)
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = colorResource(id = R.color.verde_4)
                        )
                        Text(
                            text = if (actual.fotoUri.isEmpty()) "Tomar foto" else "Cambiar foto",
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(id = R.color.cafe_5)
                        )
                    }

                    if (actual.fotoUri.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    surtOpciones = null
                                    val sinFoto = actual.copy(fotoUri = "")
                                    surtidorViewModel.guardar(sinFoto) {}
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HideImage,
                                contentDescription = null,
                                tint = colorResource(id = R.color.cafe_4)
                            )
                            Text(
                                text = "Quitar foto",
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(id = R.color.cafe_4)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                surtOpciones = null
                                surtEliminar = actual
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Eliminar surtidor",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { surtOpciones = null }) {
                    Text("Cerrar", color = colorResource(id = R.color.cafe_5))
                }
            }
        )
    }

    if (surtEditar != null) {
        SurtidorFormView(
            surtidorEditar = surtEditar,
            onGuardar = { surtGuardado ->
                surtidorViewModel.guardar(surtGuardado) {
                    surtEditar = null
                }
            },
            onEliminar = {
                if (surtEditar != null) {
                    surtidorViewModel.eliminar(surtEditar!!)
                    surtEditar = null
                }
            },
            onCancelar = {
                surtEditar = null
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(id = R.color.crema_1))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colorResource(id = R.color.crema_fondo),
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
                        color = colorResource(id = R.color.verde_4).copy(alpha = 0.15f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = colorResource(id = R.color.verde_4)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(id = R.string.suppliers_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(id = R.color.cafe_5)
                        )
                        Text(
                            text = stringResource(id = R.string.suppliers_registered_count, listaSurt.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(id = R.color.cafe_4)
                        )
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(listaSurt.size) { i ->
                    val surtidor = listaSurt[i]
                    SurtidorCard(
                        surtidor = surtidor,
                        onAbrirAcciones = { surtOpciones = surtidor }
                    )
                }
            }
        }
    }
}