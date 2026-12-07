package org.utl.ldsm406_puntoventa.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.utl.ldsm406_puntoventa.R

class CategoriaProducto(
    val nombre: String,
    val icono: ImageVector
)

val categoriasTienda = listOf(
    CategoriaProducto("Bebidas", Icons.Rounded.LocalDrink),
    CategoriaProducto("Botanas y Dulces", Icons.Rounded.Cookie),
    CategoriaProducto("Lácteos", Icons.Rounded.EggAlt),
    CategoriaProducto("Abarrotes", Icons.Rounded.Inventory2),
    CategoriaProducto("Panadería", Icons.Rounded.BakeryDining),
    CategoriaProducto("Frutas y Verduras", Icons.Rounded.Eco),
    CategoriaProducto("Carnes y Embutidos", Icons.Rounded.SetMeal),
    CategoriaProducto("Limpieza", Icons.Rounded.CleaningServices),
    CategoriaProducto("Cuidado Personal", Icons.Rounded.Sanitizer),
    CategoriaProducto("Congelados", Icons.Rounded.AcUnit),
    CategoriaProducto("Mascotas", Icons.Rounded.Pets),
    CategoriaProducto("Varios", Icons.Rounded.Category)
)

@Composable
fun CategoriaSelector(
    categoriaSeleccionada: String,
    onCategoriaSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val terracota = colorResource(id = R.color.acento_primario)
    val terracotaVivo = colorResource(id = R.color.acento_primario_vivo)
    val terracotaSuave = colorResource(id = R.color.acento_primario_suave)
    val tarjeta = colorResource(id = R.color.superficie_lino)
    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val textoActivo = colorResource(id = R.color.dock_texto_activo)
    val bordeSuave = colorResource(id = R.color.borde_sutil)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Categoría",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = tintaSecundaria
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(categoriasTienda.size) { i ->
                val cat = categoriasTienda[i]
                val elegida = categoriaSeleccionada == cat.nombre

                val escala by animateFloatAsState(
                    targetValue = if (elegida) 1.04f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
                val borde by animateColorAsState(
                    targetValue = if (elegida) terracota else bordeSuave,
                    animationSpec = tween(180)
                )
                val colorContenido by animateColorAsState(
                    targetValue = if (elegida) textoActivo else tintaPrincipal,
                    animationSpec = tween(180)
                )

                Surface(
                    onClick = { onCategoriaSelected(cat.nombre) },
                    shape = RoundedCornerShape(15.dp),
                    color = if (elegida) Color.Transparent else tarjeta,
                    border = BorderStroke(1.5.dp, borde),
                    shadowElevation = if (elegida) 5.dp else 1.dp,
                    modifier = Modifier.scale(escala)
                ) {
                    Row(
                        modifier = Modifier
                            .then(
                                if (elegida) {
                                    Modifier.background(Brush.horizontalGradient(listOf(terracota, terracotaVivo)))
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(
                                    color = if (elegida) textoActivo.copy(alpha = 0.2f) else terracotaSuave,
                                    shape = RoundedCornerShape(7.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = cat.icono,
                                contentDescription = cat.nombre,
                                tint = if (elegida) textoActivo else terracota,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = cat.nombre,
                            fontSize = 13.sp,
                            fontWeight = if (elegida) FontWeight.Bold else FontWeight.Medium,
                            color = colorContenido
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCategoriaSelector() {
    CategoriaSelector(
        categoriaSeleccionada = "Bebidas",
        onCategoriaSelected = {}
    )
}