package org.utl.ldsm406_puntoventa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import org.utl.ldsm406_puntoventa.R

@Composable
fun LDSM406_PuntoVentaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val baseArena = colorResource(id = R.color.base_arena)
    val superficieLino = colorResource(id = R.color.superficie_lino)
    val superficiePiedra = colorResource(id = R.color.superficie_piedra)
    val bordeSutil = colorResource(id = R.color.borde_sutil)

    val tintaPrincipal = colorResource(id = R.color.tinta_principal)
    val tintaSecundaria = colorResource(id = R.color.tinta_secundaria)
    val tintaSuave = colorResource(id = R.color.tinta_suave)

    val acentoPrimario = colorResource(id = R.color.acento_primario)
    val acentoPrimarioFuerte = colorResource(id = R.color.acento_primario_fuerte)
    val acentoPrimarioVivo = colorResource(id = R.color.acento_primario_vivo)
    val acentoPrimarioSuave = colorResource(id = R.color.acento_primario_suave)

    val acentoVerde = colorResource(id = R.color.acento_verde)
    val acentoVerdeFuerte = colorResource(id = R.color.acento_verde_fuerte)
    val acentoVerdeVivo = colorResource(id = R.color.acento_verde_vivo)
    val acentoVerdeSuave = colorResource(id = R.color.acento_verde_suave)

    val acentoAmbar = colorResource(id = R.color.acento_ambar)
    val acentoAmbarSuave = colorResource(id = R.color.acento_ambar_suave)

    val estadoError = colorResource(id = R.color.estado_error)
    val estadoErrorSuave = colorResource(id = R.color.estado_error_suave)

    val dockFondo = colorResource(id = R.color.dock_fondo)
    val dockBorde = colorResource(id = R.color.dock_borde)
    val dockTextoInactivo = colorResource(id = R.color.dock_texto_inactivo)
    val dockTextoActivo = colorResource(id = R.color.dock_texto_activo)

    val lightScheme = lightColorScheme(
        primary = acentoPrimario,
        onPrimary = dockTextoActivo,
        primaryContainer = acentoPrimarioSuave,
        onPrimaryContainer = acentoPrimarioFuerte,

        secondary = acentoVerde,
        onSecondary = dockTextoActivo,
        secondaryContainer = acentoVerdeSuave,
        onSecondaryContainer = acentoVerdeFuerte,

        tertiary = acentoAmbar,
        onTertiary = dockTextoActivo,
        tertiaryContainer = acentoAmbarSuave,
        onTertiaryContainer = tintaPrincipal,

        background = baseArena,
        onBackground = tintaPrincipal,

        surface = superficieLino,
        onSurface = tintaPrincipal,
        surfaceVariant = superficiePiedra,
        onSurfaceVariant = tintaSecundaria,

        outline = bordeSutil,
        outlineVariant = superficiePiedra,

        error = estadoError,
        onError = dockTextoActivo,
        errorContainer = estadoErrorSuave,
        onErrorContainer = estadoError
    )

    val darkScheme = darkColorScheme(
        primary = acentoPrimarioVivo,
        onPrimary = dockFondo,
        primaryContainer = acentoPrimarioFuerte,
        onPrimaryContainer = dockTextoActivo,

        secondary = acentoVerdeVivo,
        onSecondary = dockFondo,
        secondaryContainer = acentoVerdeFuerte,
        onSecondaryContainer = dockTextoActivo,

        tertiary = acentoAmbar,
        onTertiary = dockFondo,
        tertiaryContainer = dockBorde,
        onTertiaryContainer = dockTextoActivo,

        background = dockFondo,
        onBackground = dockTextoActivo,

        surface = tintaPrincipal,
        onSurface = dockTextoActivo,
        surfaceVariant = dockBorde,
        onSurfaceVariant = dockTextoInactivo,

        outline = dockBorde,
        outlineVariant = tintaSuave,

        error = estadoError,
        onError = dockTextoActivo,
        errorContainer = estadoErrorSuave,
        onErrorContainer = estadoError
    )

    val colorScheme = if (darkTheme) darkScheme else lightScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}