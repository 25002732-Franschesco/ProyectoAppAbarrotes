package org.utl.ldsm406_puntoventa.views.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.utl.ldsm406_puntoventa.R

@Composable
fun CatalogoView() {
    var pestanaActiva by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(id = R.color.crema_1))
    ) {
        Surface(
            color = colorResource(id = R.color.crema_fondo),
            shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val esProductos = pestanaActiva == 0
                val esSurtidores = pestanaActiva == 1

                Button(
                    onClick = { pestanaActiva = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (esProductos) {
                            colorResource(id = R.color.naranja_4)
                        } else {
                            colorResource(id = R.color.crema_2)
                        },
                        contentColor = if (esProductos) {
                            colorResource(id = R.color.crema_fondo)
                        } else {
                            colorResource(id = R.color.cafe_5)
                        }
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Productos", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { pestanaActiva = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (esSurtidores) {
                            colorResource(id = R.color.verde_4)
                        } else {
                            colorResource(id = R.color.crema_2)
                        },
                        contentColor = if (esSurtidores) {
                            colorResource(id = R.color.crema_fondo)
                        } else {
                            colorResource(id = R.color.cafe_5)
                        }
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Factory,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Surtidores", fontWeight = FontWeight.Bold)
                }
            }
        }

        AnimatedContent(
            targetState = pestanaActiva,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) { tab ->
            if (tab == 0) {
                ProductosView()
            } else {
                SurtidoresView()
            }
        }
    }
}