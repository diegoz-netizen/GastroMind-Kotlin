package com.gastromind.app.ui.mozo

import com.gastromind.app.ui.theme.ColoresMarca
import com.gastromind.app.ui.components.TarjetaV2
import com.gastromind.app.ui.components.Indicador
import com.gastromind.app.ui.components.CabeceraRol
import com.gastromind.app.ui.components.BarraFlotante
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material.icons.outlined.SoupKitchen
import com.gastromind.app.ui.components.TituloSeccion
import com.gastromind.app.ui.components.Seccion
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TableRestaurant
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gastromind.app.data.repository.Mesa
import com.gastromind.app.data.session.Sesion
import com.gastromind.app.ui.components.ChipEstado
import com.gastromind.app.ui.components.EstadoVacio
import com.gastromind.app.ui.components.Tono
import com.gastromind.app.ui.components.MensajeError
import com.gastromind.app.ui.components.PantallaCarga
import com.gastromind.app.ui.pedidos.PedidosEnVivoViewModel
import com.gastromind.app.ui.pedidos.PedidosUiState
import com.gastromind.app.ui.pedidos.PlatilloComanda
import com.gastromind.app.ui.pedidos.RefrescarMientrasSeVe
import com.gastromind.app.ui.pedidos.pasoDeMozo
import com.gastromind.app.ui.rol.InicioRolViewModel
import com.gastromind.app.ui.theme.Dimens
import com.gastromind.app.ui.theme.FuenteCifras
import com.gastromind.app.ui.theme.GastroMindTheme

private val SECCIONES = listOf(Seccion("Salón", Icons.Outlined.TableRestaurant), Seccion("En cocina", Icons.Outlined.SoupKitchen))

@Composable
fun SalonRoute(
    sesion: Sesion,
    onAbrirMesa: (Mesa) -> Unit,
    mesasVm: MesasViewModel = viewModel(factory = MesasViewModel.Factory),
    cocinaVm: PedidosEnVivoViewModel = viewModel(factory = PedidosEnVivoViewModel.factory(pasoDeMozo)),
    inicio: InicioRolViewModel = viewModel(factory = InicioRolViewModel.Factory)
) {
    var pestana by rememberSaveable { mutableIntStateOf(0) }
    val mesas by mesasVm.uiState.collectAsStateWithLifecycle()
    val cocina by cocinaVm.uiState.collectAsStateWithLifecycle()

    // Al volver de tomar un pedido, la mesa ya aparece ocupada
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(mesasVm, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { mesasVm.cargar() }
    }
    // Rediseño v2: el salón también usa la cocina (mesas con platillos listos y minutos de cada pedido)
    RefrescarMientrasSeVe(cocinaVm)

    SalonScreen(
        nombre = sesion.nombreCompleto,
        pestana = pestana,
        onPestana = { pestana = it },
        mesas = mesas,
        onReintentarMesas = mesasVm::cargar,
        onAbrirMesa = onAbrirMesa,
        cocina = cocina,
        onServir = cocinaVm::avanzar,
        onCerrarSesion = inicio::cerrarSesion
    )
}

/** Inicio del mozo: las mesas del salón (HU-09) y lo que está en cocina (HU-11). */
@Composable
fun SalonScreen(
    nombre: String,
    pestana: Int,
    onPestana: (Int) -> Unit,
    mesas: MesasUiState,
    onReintentarMesas: () -> Unit,
    onAbrirMesa: (Mesa) -> Unit,
    cocina: PedidosUiState,
    onServir: (Long, PlatilloComanda) -> Unit,
    onCerrarSesion: () -> Unit
) {
    // Mesas con platillos listos para llevar (el mozo puede servirlos) y minutos del pedido de cada mesa
    val listas = cocina.comandas.filter { c -> c.platillos.any { it.siguiente != null } }.map { it.mesaNumero }.toSet()
    val minutos = cocina.comandas.associate { it.mesaNumero to it.minutos }
    val libres = mesas.mesas.count { it.libre }
    Scaffold(
        topBar = {
            CabeceraRol(
                eyebrow = nombre,
                titulo = if (pestana == 0) "Salón" else "En cocina",
                nombre = nombre,
                onCerrarSesion = onCerrarSesion,
                indicadores = if (mesas.mesas.isEmpty()) emptyList() else listOf(
                    Indicador("$libres", "Libres"),
                    Indicador("${mesas.mesas.size - libres}", "Ocupadas", destacado = true),
                    Indicador("${listas.size}", "Para llevar")
                )
            )
        },
        // Rediseño v2: barra flotante; la insignia dice cuántas mesas tienen platillos listos
        bottomBar = { BarraFlotante(SECCIONES, pestana, onPestana, insignias = mapOf(1 to listas.size)) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding), horizontalAlignment = Alignment.CenterHorizontally) {
            when (pestana) {
                0 -> MesasContenido(mesas, listas, minutos, onReintentarMesas, onAbrirMesa)
                else -> EnCocinaContenido(cocina, onServir)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MesasContenido(
    estado: MesasUiState,
    listas: Set<Int>,
    minutos: Map<Int, Long>,
    onReintentar: () -> Unit,
    onAbrirMesa: (Mesa) -> Unit
) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        estado.error?.let {
            MensajeError(it, Modifier.padding(horizontal = Dimens.lg, vertical = Dimens.sm).clickable(onClick = onReintentar))
        }
        when {
            estado.cargando -> PantallaCarga()
            estado.mesas.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EstadoVacio(
                    icono = Icons.Outlined.TableRestaurant,
                    titulo = "Sin mesas",
                    texto = "El restaurante todavía no tiene mesas registradas."
                )
            }
            else -> {
                val zonas = estado.mesas.map { it.zona }.distinct()
                var zona by rememberSaveable { mutableStateOf(zonas.first()) }
                if (zona !in zonas) zona = zonas.first()
                Column(
                    Modifier.widthIn(max = Dimens.anchoContenido).fillMaxSize().verticalScroll(rememberScrollState())
                        .padding(horizontal = Dimens.lg, vertical = Dimens.md),
                    verticalArrangement = Arrangement.spacedBy(Dimens.md)
                ) {
                    // Zonas del salón y la leyenda de colores: en filas que se acomodan al ancho (en pantallas angostas
                    // la leyenda bajaba a una fila propia y «Ocupada» se partía letra por letra)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(Dimens.sm),
                        verticalArrangement = Arrangement.spacedBy(Dimens.sm),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        zonas.forEach { z -> ChipZona(z, z == zona) { zona = z } }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Dimens.md),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Leyenda("Libre", MaterialTheme.colorScheme.outline)
                        Leyenda("Ocupada", MaterialTheme.colorScheme.tertiary)
                        Leyenda("Lista", MaterialTheme.colorScheme.primary)
                    }
                    // El plano: cada mesa con su forma según la capacidad, sobre una cuadrícula de puntos
                    val punto = MaterialTheme.colorScheme.outlineVariant
                    TarjetaV2(Modifier.fillMaxWidth()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(Dimens.lg, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(Dimens.lg),
                            modifier = Modifier.fillMaxWidth().drawBehind {
                                val paso = 18.dp.toPx()
                                var y = paso / 2
                                while (y < size.height) {
                                    var x = paso / 2
                                    while (x < size.width) { drawCircle(punto, 1.3.dp.toPx(), Offset(x, y)); x += paso }
                                    y += paso
                                }
                            }.padding(Dimens.lg)
                        ) {
                            estado.mesas.filter { it.zona == zona }.forEach { mesa ->
                                MesaPlano(mesa, mesa.numero in listas, minutos[mesa.numero]) { onAbrirMesa(mesa) }
                            }
                        }
                    }
                    Text(
                        "Toca una mesa para tomar el pedido o ver su cuenta.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ChipZona(texto: String, activa: Boolean, onClick: () -> Unit) {
    val colores = MaterialTheme.colorScheme
    Text(
        texto, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
        color = if (activa) colores.surface else colores.onSurfaceVariant,
        modifier = Modifier.clip(RoundedCornerShape(12.dp))
            .background(if (activa) colores.onSurface else colores.surface)
            .border(1.dp, if (activa) colores.onSurface else colores.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
private fun Leyenda(texto: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Text(
            texto, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1, softWrap = false
        )
    }
}

/**
 * Una mesa del plano: redonda hasta 2 personas, cuadrada hasta 4, larga hasta 6 y más larga desde 7,
 * con sus sillas alrededor. Libre = punteada; ocupada = ámbar con los minutos; lista = verde para llevar.
 */
@Composable
private fun MesaPlano(mesa: Mesa, lista: Boolean, minutos: Long?, onClick: () -> Unit) {
    val colores = MaterialTheme.colorScheme
    val cap = mesa.capacidad
    val (ancho, alto) = when { cap <= 2 -> 80.dp to 80.dp; cap <= 4 -> 92.dp to 92.dp; cap <= 6 -> 150.dp to 88.dp; else -> 176.dp to 92.dp }
    val redonda = cap <= 2
    val (fondo, borde, texto) = when {
        mesa.libre -> Triple(Brush.linearGradient(listOf(colores.surface, colores.surface)), colores.outline, colores.onSurfaceVariant)
        lista -> Triple(Brush.linearGradient(listOf(ColoresMarca.VerdeMedio, colores.primary)), colores.primary, colores.onPrimary)
        else -> Triple(Brush.linearGradient(listOf(Color(0xFFFBE3B8), Color(0xFFF6C66F))), colores.tertiary, colores.onTertiaryContainer)
    }
    val silla = when { mesa.libre -> colores.outlineVariant; lista -> Color(0xFF9CC9B5); else -> Color(0xFFF2C77A) }
    Box(
        Modifier.size(ancho, alto).clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {}
    ) {
        // Sillas: arriba y abajo; a los lados si es cuadrada o grande
        val arriba = when { cap <= 2 -> 1; cap <= 4 -> 1; cap <= 6 -> 3; else -> 3 }
        val lados = cap in 3..4 || cap >= 7
        Row(Modifier.align(Alignment.TopCenter), horizontalArrangement = Arrangement.spacedBy(18.dp)) { repeat(arriba) { Silla(silla) } }
        Row(Modifier.align(Alignment.BottomCenter), horizontalArrangement = Arrangement.spacedBy(18.dp)) { repeat(arriba) { Silla(silla) } }
        if (lados) { Silla(silla, Modifier.align(Alignment.CenterStart)); Silla(silla, Modifier.align(Alignment.CenterEnd)) }
        val forma = if (redonda) CircleShape else RoundedCornerShape(if (cap >= 7) 28.dp else 16.dp)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            modifier = Modifier.align(Alignment.Center).padding(13.dp).fillMaxSize()
                .then(if (lista) Modifier.border(6.dp, colores.primary.copy(alpha = 0.18f), forma) else Modifier)
                .background(fondo, forma)
                .border(2.dp, borde, forma)
        ) {
            Text("M${mesa.numero}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, color = texto)
            Text(
                when { mesa.libre -> "$cap pers."; minutos != null -> if (minutos < 60) "$minutos min" else "${minutos / 60} h"; else -> "ocupada" },
                fontFamily = FuenteCifras, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = texto.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun Silla(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(14.dp).background(color, RoundedCornerShape(5.dp)))
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun SalonPreview() {
    GastroMindTheme {
        SalonScreen(
            nombre = "Mozo Sede Central",
            pestana = 0,
            onPestana = {},
            mesas = MesasUiState(
                cargando = false,
                mesas = (1..8).map { Mesa(it.toLong(), it, libre = it % 3 != 0) }
            ),
            onReintentarMesas = {},
            onAbrirMesa = {},
            cocina = PedidosUiState(cargando = false),
            onServir = { _, _ -> },
            onCerrarSesion = {}
        )
    }
}
