package org.utl.ldsm406_puntoventa.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun DockOverlayContainer(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
        BottonBar(
            selectedItem = selectedItem,
            onItemSelected = onItemSelected,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}