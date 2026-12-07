package org.utl.ldsm406_puntoventa.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Entrada escalonada (efecto cascada) al cargar cualquier bloque o tarjeta de una vista.
 */
@Composable
fun EntradaEscalonada(
    indice: Int,
    modifier: Modifier = Modifier,
    retrasoBaseMs: Int = 55,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(28f) }
    val escala = remember { Animatable(0.95f) }

    LaunchedEffect(Unit) {
        delay((indice * retrasoBaseMs).toLong())
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 280))
    }
    LaunchedEffect(Unit) {
        delay((indice * retrasoBaseMs).toLong())
        offsetY.animateTo(
            0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    LaunchedEffect(Unit) {
        delay((indice * retrasoBaseMs).toLong())
        escala.animateTo(
            1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = offsetY.value
            scaleX = escala.value
            scaleY = escala.value
        }
    ) {
        content()
    }
}

/**
 * Botón con rebote elástico marcado al presionar.
 */
@Composable
fun BotonAnimado(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    escalaPresion: Float = 0.93f,
    redondeo: Dp = 12.dp
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()

    val escala by animateFloatAsState(
        targetValue = if (presionado) escalaPresion else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "escalaBoton"
    )

    Button(
        onClick = onClick,
        interactionSource = interaccion,
        modifier = modifier.graphicsLayer {
            scaleX = escala
            scaleY = escala
        },
        shape = RoundedCornerShape(redondeo),
        colors = colors
    ) {
        Text(text = texto, fontWeight = FontWeight.Bold)
    }
}

/**
 * Tarjeta interactiva con rebote suave y expansión fluida de contenido.
 */
@Composable
fun TarjetaAnimada(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colorFondo: Color,
    colorBorde: Color,
    redondeo: Dp = 18.dp,
    content: @Composable () -> Unit
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()

    val escala by animateFloatAsState(
        targetValue = if (presionado) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "escalaTarjeta"
    )

    val fondoAnimado by animateColorAsState(
        targetValue = colorFondo,
        animationSpec = tween(200),
        label = "fondoTarjeta"
    )

    val bordeAnimado by animateColorAsState(
        targetValue = colorBorde,
        animationSpec = tween(200),
        label = "bordeTarjeta"
    )

    Card(
        modifier = modifier
            .graphicsLayer {
                scaleX = escala
                scaleY = escala
            }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        shape = RoundedCornerShape(redondeo),
        border = BorderStroke(1.dp, bordeAnimado),
        colors = CardDefaults.cardColors(containerColor = fondoAnimado),
        elevation = CardDefaults.cardElevation(defaultElevation = if (presionado) 1.dp else 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(redondeo))
                .clickable(
                    interactionSource = interaccion,
                    indication = ripple(),
                    onClick = onClick
                )
        ) {
            content()
        }
    }
}

/**
 * Transición deslizante horizontal para cambiar entre vistas o pestañas.
 */
@Composable
fun <T> TransicionVista(
    estado: T,
    modifier: Modifier = Modifier,
    label: String = "transicionVista",
    content: @Composable (T) -> Unit
) {
    AnimatedContent(
        targetState = estado,
        modifier = modifier,
        transitionSpec = {
            (slideInHorizontally(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) { fullWidth -> fullWidth / 5 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(
                        animationSpec = tween(180)
                    ) { fullWidth -> -fullWidth / 6 } + fadeOut(tween(160)))
        },
        label = label
    ) { valor ->
        content(valor)
    }
}