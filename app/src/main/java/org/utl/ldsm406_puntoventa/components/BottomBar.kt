package org.utl.ldsm406_puntoventa.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AppRegistration
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.utl.ldsm406_puntoventa.R

@Composable
fun BottonBar(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit
) {
    val fondoBarra = colorResource(id = R.color.crema_fondo)
    val itemSeleccionado = colorResource(id = R.color.naranja_5)
    val itemNoSeleccionado = colorResource(id = R.color.cafe_4)
    val indicadorSuave = colorResource(id = R.color.naranja_3).copy(alpha = 0.22f)

    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
        containerColor = fondoBarra,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = {
                Text(
                    text = stringResource(id = R.string.nav_home),
                    fontSize = 10.sp,
                    fontWeight = if (selectedItem == 0) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            selected = selectedItem == 0,
            onClick = { onItemSelected(0) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = itemSeleccionado,
                selectedTextColor = itemSeleccionado,
                unselectedIconColor = itemNoSeleccionado,
                unselectedTextColor = itemNoSeleccionado,
                indicatorColor = indicadorSuave
            )
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.AppRegistration, contentDescription = null) },
            label = {
                Text(
                    text = stringResource(id = R.string.nav_register),
                    fontSize = 10.sp,
                    fontWeight = if (selectedItem == 1) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            selected = selectedItem == 1,
            onClick = { onItemSelected(1) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = itemSeleccionado,
                selectedTextColor = itemSeleccionado,
                unselectedIconColor = itemNoSeleccionado,
                unselectedTextColor = itemNoSeleccionado,
                indicatorColor = indicadorSuave
            )
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.Inventory2, contentDescription = null) },
            label = {
                Text(
                    text = stringResource(id = R.string.nav_catalog),
                    fontSize = 10.sp,
                    fontWeight = if (selectedItem == 2) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            selected = selectedItem == 2,
            onClick = { onItemSelected(2) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = itemSeleccionado,
                selectedTextColor = itemSeleccionado,
                unselectedIconColor = itemNoSeleccionado,
                unselectedTextColor = itemNoSeleccionado,
                indicatorColor = indicadorSuave
            )
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
            label = {
                Text(
                    text = stringResource(id = R.string.nav_cart),
                    fontSize = 10.sp,
                    fontWeight = if (selectedItem == 3) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            selected = selectedItem == 3,
            onClick = { onItemSelected(3) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = itemSeleccionado,
                selectedTextColor = itemSeleccionado,
                unselectedIconColor = itemNoSeleccionado,
                unselectedTextColor = itemNoSeleccionado,
                indicatorColor = indicadorSuave
            )
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.Analytics, contentDescription = null) },
            label = {
                Text(
                    text = "Dashboard",
                    fontSize = 10.sp,
                    fontWeight = if (selectedItem == 4) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            selected = selectedItem == 4,
            onClick = { onItemSelected(4) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = itemSeleccionado,
                selectedTextColor = itemSeleccionado,
                unselectedIconColor = itemNoSeleccionado,
                unselectedTextColor = itemNoSeleccionado,
                indicatorColor = indicadorSuave
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBottonBar() {
    BottonBar(selectedItem = 4, onItemSelected = {})
}