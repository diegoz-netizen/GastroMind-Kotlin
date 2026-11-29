package com.gastromind.app.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gastromind.app.R
import com.gastromind.app.ui.theme.ColoresMarca
import com.gastromind.app.ui.theme.Dimens
import com.gastromind.app.ui.theme.FuenteCifras

/** Logo de GastroMind (el de Victor), del mismo dibujo que la web. */
@Composable
fun LogoGastroMind(tamano: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.logo_gastromind), contentDescription = "GastroMind", modifier = modifier.size(tamano))
}

/** Degradado verde de marca de las cabeceras y botones principales. */
val DegradadoMarca: Brush
    get() = Brush.linearGradient(listOf(ColoresMarca.VerdeProfundo, Color(0xFF1D5B47), ColoresMarca.VerdeMedio))

/**
 * Cabecera de las pantallas de rol (rediseño v2): degradado verde con un brillo ámbar, el logo,
 * la sede en mayúsculas, el saludo grande, las iniciales del empleado y, debajo, indicadores del turno.
 */
@Composable
fun CabeceraRol(
    eyebrow: String,
    titulo: String,
    nombre: String,
    onCerrarSesion: () -> Unit,
    indicadores: List<Indicador> = emptyList(),
    oscura: Boolean = false,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    val fondo = if (oscura) Brush.verticalGradient(listOf(ColoresMarca.CocinaFondo, ColoresMarca.CocinaFondo)) else DegradadoMarca
    Box(
        Modifier.fillMaxWidth().background(fondo).drawBehind {
            // Brillo ámbar arriba a la derecha (se dibuja detrás: no cambia el alto de la cabecera)
            if (!oscura) drawCircle(
                Brush.radialGradient(
                    listOf(ColoresMarca.Ambar.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width - 40.dp.toPx(), 20.dp.toPx()), radius = 130.dp.toPx()
                ),
                radius = 130.dp.toPx(), center = Offset(size.width - 40.dp.toPx(), 20.dp.toPx())
            )
        }
    ) {
        Column(Modifier.statusBarsPadding().padding(start = Dimens.xl, end = Dimens.md, top = Dimens.md, bottom = Dimens.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.md)) {
                LogoGastroMind(36.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        eyebrow.uppercase(), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        fontWeight = FontWeight.ExtraBold, color = ColoresMarca.TextoSobreVerde
                    )
                    Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1)
                }
                acciones()
                Box(contentAlignment = Alignment.TopEnd) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(40.dp).background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(13.dp))
                    ) { Text(inicialesDe(nombre), color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelLarge) }
                    Box(Modifier.size(11.dp).background(Color(0xFF4ADE80), CircleShape).border(2.dp, ColoresMarca.VerdeProfundo, CircleShape))
                }
                IconButton(onClick = onCerrarSesion) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Cerrar sesión", tint = Color.White.copy(alpha = 0.85f))
                }
            }
            if (indicadores.isNotEmpty()) {
                Row(Modifier.padding(top = Dimens.lg, end = Dimens.sm), horizontalArrangement = Arrangement.spacedBy(Dimens.sm)) {
                    indicadores.forEach { IndicadorVidrio(it, Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** Un número del turno en la cabecera; destacado = en ámbar. */
data class Indicador(val valor: String, val etiqueta: String, val destacado: Boolean = false)

@Composable
private fun IndicadorVidrio(indicador: Indicador, modifier: Modifier) {
    Column(
        modifier.background(ColoresMarca.Vidrio, RoundedCornerShape(16.dp))
            .border(1.dp, ColoresMarca.BordeVidrio, RoundedCornerShape(16.dp))
            .padding(horizontal = Dimens.md, vertical = Dimens.sm)
    ) {
        Text(
            indicador.valor, fontFamily = FuenteCifras, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
            color = if (indicador.destacado) ColoresMarca.Ambar else Color.White
        )
        Text(indicador.etiqueta, style = MaterialTheme.typography.labelSmall, color = ColoresMarca.TextoSobreVerde, fontWeight = FontWeight.SemiBold)
    }
}

/** "Mozo Sede Central" → "MS". */
fun inicialesDe(nombre: String): String =
    nombre.split(' ').filter { it.isNotBlank() && it[0].isLetter() }
        .let { listOfNotNull(it.firstOrNull(), it.drop(1).lastOrNull()) }
        .joinToString("") { it.first().uppercase() }

/**
 * Barra de navegación flotante (rediseño v2): una píldora verde oscura con la sección activa en blanco
 * y una rayita ámbar encima. insignias: número sobre el ícono (por ejemplo, platillos listos).
 */
@Composable
fun BarraFlotante(
    secciones: List<Seccion>,
    seleccion: Int,
    onSeleccion: (Int) -> Unit,
    oscura: Boolean = false,
    insignias: Map<Int, Int> = emptyMap()
) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Dimens.lg, vertical = Dimens.md)) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(68.dp)
                .shadow(18.dp, RoundedCornerShape(24.dp), ambientColor = ColoresMarca.VerdeNoche, spotColor = ColoresMarca.VerdeNoche)
                .background(if (oscura) ColoresMarca.CocinaPanel else ColoresMarca.VerdeProfundo, RoundedCornerShape(24.dp))
        ) {
            secciones.forEachIndexed { i, s ->
                val activa = i == seleccion
                val color = if (activa) Color.White else Color(0xFF8FB5A5)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable { onSeleccion(i) }.padding(vertical = Dimens.sm)
                ) {
                    Box(Modifier.width(26.dp).height(4.dp).background(if (activa) ColoresMarca.Ambar else Color.Transparent, RoundedCornerShape(4.dp)))
                    Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.padding(top = 6.dp)) {
                        Icon(s.icono, contentDescription = null, tint = color)
                        insignias[i]?.takeIf { it > 0 }?.let { n ->
                            Text(
                                "$n", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = ColoresMarca.SobreAmbar,
                                modifier = Modifier.offset(x = 10.dp, y = (-6).dp).background(ColoresMarca.Ambar, RoundedCornerShape(10.dp)).padding(horizontal = 5.dp)
                            )
                        }
                    }
                    Text(s.texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}

/** Foto del platillo si la hay (las de la carta de demo); si no, un cuadro de color con su inicial. */
@DrawableRes
fun fotoDePlatillo(nombre: String): Int? = when {
    nombre.startsWith("Lomo saltado", true) -> R.drawable.plato_lomo_saltado
    nombre.startsWith("Ceviche", true) -> R.drawable.plato_ceviche
    nombre.startsWith("Arroz con pollo", true) -> R.drawable.plato_arroz_con_pollo
    nombre.startsWith("Papa a la huanca", true) -> R.drawable.plato_papa_huancaina
    nombre.startsWith("Ají de gallina", true) -> R.drawable.plato_aji_de_gallina
    nombre.startsWith("Causa lime", true) -> R.drawable.plato_causa_limena
    nombre.startsWith("Tallarines verdes", true) -> R.drawable.plato_tallarines_verdes
    nombre.startsWith("Pollo a la plancha", true) -> R.drawable.plato_pollo_plancha
    nombre.startsWith("Chaufa", true) -> R.drawable.plato_chaufa_pollo
    // Seed de 5 restaurantes (fotos de Pexels, licencia libre)
    nombre.startsWith("arroz chaufa", true) -> R.drawable.plato_chaufa_pollo
    nombre.startsWith("agua mineral", true) -> R.drawable.plato_agua_mineral
    nombre.startsWith("chicha morada", true) -> R.drawable.plato_chicha_morada
    nombre.startsWith("inca kola", true) -> R.drawable.plato_inca_kola
    nombre.startsWith("limonada", true) -> R.drawable.plato_limonada
    nombre.startsWith("arroz con leche", true) -> R.drawable.plato_arroz_con_leche
    nombre.startsWith("mazamorra", true) -> R.drawable.plato_mazamorra_morada
    nombre.startsWith("suspiro", true) -> R.drawable.plato_suspiro_limeno
    nombre.startsWith("leche de tigre", true) -> R.drawable.plato_leche_de_tigre
    nombre.startsWith("chicharrón de pescado", true) -> R.drawable.plato_chicharron_pescado
    nombre.startsWith("sudado", true) -> R.drawable.plato_sudado_pescado
    nombre.startsWith("pollo a la brasa", true) -> R.drawable.plato_pollo_brasa
    nombre.startsWith("mollejitas", true) -> R.drawable.plato_mollejitas
    nombre.startsWith("papas fritas", true) -> R.drawable.plato_papas_fritas
    nombre.startsWith("ensalada", true) -> R.drawable.plato_ensalada_fresca
    nombre.startsWith("sopa wantán", true) -> R.drawable.plato_sopa_wantan
    nombre.startsWith("wantán frito", true) -> R.drawable.plato_wantan_frito
    nombre.startsWith("tallarín saltado", true) -> R.drawable.plato_tallarin_saltado
    nombre.startsWith("aeropuerto", true) -> R.drawable.plato_aeropuerto
    nombre.startsWith("pollo chi jau kay", true) -> R.drawable.plato_chi_jau_kay
    nombre.startsWith("kam lu", true) -> R.drawable.plato_kam_lu_wantan
    nombre.startsWith("anticucho", true) -> R.drawable.plato_anticuchos
    nombre.startsWith("rachi", true) -> R.drawable.plato_rachi
    nombre.startsWith("parrilla mixta", true) -> R.drawable.plato_parrilla_mixta
    nombre.startsWith("bife", true) -> R.drawable.plato_bife_parrilla
    nombre.startsWith("choclo con queso", true) -> R.drawable.plato_choclo_queso
    nombre.startsWith("picarones", true) -> R.drawable.plato_picarones
    nombre.startsWith("cerveza", true) -> R.drawable.plato_cerveza
    else -> null
}

@Composable
fun FotoPlatillo(nombre: String, modifier: Modifier = Modifier) {
    val foto = fotoDePlatillo(nombre)
    if (foto != null) {
        Image(painterResource(foto), contentDescription = nombre, contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        // Mismo color para el mismo platillo, de una paleta cálida
        val tonos = listOf(Color(0xFFFDF3E2) to Color(0xFFB0751A), Color(0xFFE6F1EC) to Color(0xFF1D5B47),
            Color(0xFFF1ECFA) to Color(0xFF6D4BB8), Color(0xFFEAF0FB) to Color(0xFF3B63B5), Color(0xFFFCEBEB) to Color(0xFFB23A3A))
        val (fondo, frente) = tonos[(nombre.hashCode() and 0x7fffffff) % tonos.size]
        Box(contentAlignment = Alignment.Center, modifier = modifier.background(fondo)) {
            Text(nombre.take(1).uppercase(), color = frente, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/** Anillo de tiempo de la comanda: se llena hasta los 30 minutos; ámbar si está demorada. */
@Composable
fun AnilloTiempo(minutos: Long, demorada: Boolean, modifier: Modifier = Modifier) {
    val color = if (demorada) ColoresMarca.Ambar else MaterialTheme.colorScheme.primary
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(52.dp)) {
        CircularProgressIndicator(
            progress = { (minutos / 30f).coerceIn(0.05f, 1f) }, color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant, strokeWidth = 5.dp, strokeCap = StrokeCap.Round,
            gapSize = Dimens.none, modifier = Modifier.fillMaxSize()
        )
        Text(tiempoCorto(minutos), fontFamily = FuenteCifras, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** Tarjeta blanca redondeada del rediseño v2 (formularios, listas). */
@Composable
fun TarjetaV2(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
        content = content
    )
}

/** Botón principal con el degradado de marca. */
@Composable
fun BotonDegradado(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, icono: ImageVector? = null, habilitado: Boolean = true) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.sm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.height(48.dp).clip(RoundedCornerShape(15.dp))
            .background(if (habilitado) DegradadoMarca else Brush.linearGradient(listOf(Color(0xFFB9C4BF), Color(0xFFB9C4BF))))
            .clickable(enabled = habilitado, onClick = onClick).padding(horizontal = Dimens.lg)
    ) {
        Text(texto, color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelLarge)
        icono?.let { Icon(it, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
    }
}

/** 45 → "45′"; desde una hora, en horas: 125 → "2 h" (pedidos que siguen abiertos de un turno anterior). */
fun tiempoCorto(minutos: Long): String = if (minutos < 60) "$minutos′" else "${minutos / 60} h"
