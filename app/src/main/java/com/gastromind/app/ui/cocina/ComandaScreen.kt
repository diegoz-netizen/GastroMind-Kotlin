package com.gastromind.app.ui.cocina

import com.gastromind.app.ui.theme.ColoresMarca
import com.gastromind.app.ui.components.Tono
import com.gastromind.app.ui.components.TarjetaV2
import com.gastromind.app.ui.components.ChipEstado
import com.gastromind.app.ui.components.CabeceraRol
import com.gastromind.app.ui.components.AnilloTiempo
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import com.gastromind.app.ui.components.ProgresoListos
import com.gastromind.app.ui.components.InsigniaMesa
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.SoupKitchen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gastromind.app.data.repository.EstadoPlatillo
import com.gastromind.app.data.session.Sesion
import com.gastromind.app.ui.components.EstadoVacio
import com.gastromind.app.ui.components.MensajeError
import com.gastromind.app.ui.components.PantallaCarga
import com.gastromind.app.ui.pedidos.Comanda
import com.gastromind.app.ui.pedidos.PedidosEnVivoViewModel
import com.gastromind.app.ui.pedidos.PedidosUiState
import com.gastromind.app.ui.pedidos.PlatilloComanda
import com.gastromind.app.ui.pedidos.RefrescarMientrasSeVe
import com.gastromind.app.ui.pedidos.TextoPlatillo
import com.gastromind.app.ui.pedidos.Urgencia
import com.gastromind.app.ui.pedidos.hora
import com.gastromind.app.ui.pedidos.pasoDeCocina
import com.gastromind.app.ui.rol.InicioRolViewModel
import com.gastromind.app.ui.theme.Dimens
import com.gastromind.app.ui.theme.FuenteCifras
import com.gastromind.app.ui.theme.GastroMindCocinaTheme
import java.time.LocalDateTime

@Composable
fun ComandaRoute(
    sesion: Sesion,
    vm: PedidosEnVivoViewModel = viewModel(factory = PedidosEnVivoViewModel.factory(pasoDeCocina)),
    inicio: InicioRolViewModel = viewModel(factory = InicioRolViewModel.Factory),
    anularVm: AnularViewModel = viewModel(factory = AnularViewModel.Factory)
) {
    RefrescarMientrasSeVe(vm)
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val anular by anularVm.uiState.collectAsStateWithLifecycle()
    ComandaScreen(
        nombre = sesion.nombreCompleto,
        estado = estado,
        onAvanzar = vm::avanzar,
        onCerrarSesion = inicio::cerrarSesion,
        onAnular = anularVm::abrir
    )
    DialogoAnular(
        estado = anular,
        onMotivo = anularVm::onMotivo,
        onConfirmar = { anularVm.confirmar(vm::reemplazar) },
        onCancelar = anularVm::cerrar
    )
}

/** KDS del prototipo: oscuro y con tarjetas por mesa, para leerse de lejos en la tablet de cocina. */
@Composable
fun ComandaScreen(
    nombre: String,
    estado: PedidosUiState,
    onAvanzar: (Long, PlatilloComanda) -> Unit,
    onCerrarSesion: () -> Unit,
    onAnular: (Long, Int, PlatilloComanda) -> Unit = { _, _, _ -> }
) {
    var filtro by rememberSaveable { mutableStateOf(FiltroCocina.TODAS) }
    val visibles = estado.comandas.filter { filtro.incluye(it) }
    Scaffold(
        topBar = {
            Column(Modifier.background(ColoresMarca.CocinaFondo)) {
                CabeceraRol(
                    eyebrow = nombre,
                    titulo = "Comandas",
                    nombre = nombre,
                    onCerrarSesion = onCerrarSesion,
                    oscura = true,
                    acciones = {
                        estado.ahora?.let {
                            Text(it.hora(), fontFamily = FuenteCifras, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = ColoresMarca.Ambar)
                        }
                    }
                )
                // Filtros con su cantidad: la cocina ve primero lo demorado
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(start = Dimens.lg, end = Dimens.lg, bottom = Dimens.md),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.sm)
                ) {
                    FiltroCocina.entries.forEach { f ->
                        val activo = f == filtro
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.clip(RoundedCornerShape(12.dp))
                                .background(if (activo) ColoresMarca.Ambar else ColoresMarca.CocinaPanel)
                                .clickable { filtro = f }.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(f.texto, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (activo) ColoresMarca.SobreAmbar else ColoresMarca.CocinaTextoSuave)
                            Text(
                                "${estado.comandas.count { f.incluye(it) }}", fontFamily = FuenteCifras, fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp, color = if (activo) ColoresMarca.SobreAmbar else Color.White
                            )
                        }
                    }
                }
            }
        },
        containerColor = ColoresMarca.CocinaFondo
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            estado.error?.let { MensajeError(it, Modifier.padding(horizontal = Dimens.lg, vertical = Dimens.sm)) }
            when {
                estado.cargando -> PantallaCarga()
                visibles.isEmpty() -> Box(Modifier.fillMaxSize().padding(Dimens.lg), contentAlignment = Alignment.Center) {
                    TarjetaV2 {
                        EstadoVacio(
                            icono = Icons.Outlined.SoupKitchen,
                            titulo = if (estado.comandas.isEmpty()) "Sin comandas por ahora" else "Nada en «${filtro.texto}»",
                            texto = "Los pedidos del salón aparecen aquí solos, con su hora de ingreso."
                        )
                    }
                }
                else -> LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(Dimens.anchoComanda),
                    contentPadding = PaddingValues(start = Dimens.md, end = Dimens.md, top = Dimens.xs, bottom = Dimens.xl),
                    verticalItemSpacing = Dimens.md,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.md),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(visibles, key = { it.pedidoId }) { comanda ->
                        TarjetaComanda(comanda, estado.cambiando, onAvanzar, onAnular)
                    }
                }
            }
        }
    }
}

/** Filtros de la cocina (rediseño v2). */
private enum class FiltroCocina(val texto: String, val incluye: (Comanda) -> Boolean) {
    TODAS("Todas", { true }),
    DEMORADAS("Demoradas", { it.urgencia == Urgencia.DEMORADA }),
    PENDIENTES("Pendientes", { c -> c.platillos.any { it.estado == EstadoPlatillo.PENDIENTE } }),
    PREPARANDO("Preparando", { c -> c.platillos.any { it.estado == EstadoPlatillo.EN_PREPARACION } })
}

/**
 * Comanda tipo ticket (rediseño v2): anillo de minutos, mesa y pedido, estado (demorada, nueva o a tiempo),
 * un corte troquelado, los platillos con su botón de estado y el avance abajo.
 */
@Composable
private fun TarjetaComanda(
    comanda: Comanda,
    cambiando: Set<Long>,
    onAvanzar: (Long, PlatilloComanda) -> Unit,
    onAnular: (Long, Int, PlatilloComanda) -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val demorada = comanda.urgencia == Urgencia.DEMORADA
    Surface(
        color = colores.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 14.dp, bottomEnd = 14.dp),
        border = if (demorada) BorderStroke(3.dp, ColoresMarca.Ambar) else null
    ) {
        Column {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.md),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
                    .background(if (demorada) Brush.horizontalGradient(listOf(Color(0xFFFFF4E0), Color.White)) else Brush.horizontalGradient(listOf(Color.White, Color.White)))
                    .padding(horizontal = Dimens.md, vertical = Dimens.md)
            ) {
                AnilloTiempo(comanda.minutos, demorada)
                Column(Modifier.weight(1f)) {
                    Text("Mesa ${comanda.mesaNumero}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text("Pedido #${comanda.pedidoId} · ${comanda.horaIngreso.hora()}", style = MaterialTheme.typography.bodySmall, color = colores.onSurfaceVariant)
                }
                when (comanda.urgencia) {
                    Urgencia.DEMORADA -> ChipEstado("Demorada", Tono.Aviso)
                    Urgencia.NUEVA -> ChipEstado("Nueva", Tono.Ok)
                    Urgencia.NORMAL -> ChipEstado("A tiempo", Tono.Neutro)
                }
            }
            CorteTicket()
            comanda.platillos.forEach { platillo ->
                FilaPlatillo(
                    platillo = platillo,
                    ocupado = platillo.id in cambiando,
                    onAvanzar = { onAvanzar(comanda.pedidoId, platillo) },
                    onAnular = { onAnular(comanda.pedidoId, comanda.mesaNumero, platillo) }
                )
            }
            val activos = comanda.platillos.filter { it.estado != EstadoPlatillo.ANULADO }
            ProgresoListos(
                activos.count { it.estado == EstadoPlatillo.LISTO || it.estado == EstadoPlatillo.SERVIDO },
                activos.size,
                Modifier.padding(horizontal = Dimens.md, vertical = Dimens.md)
            )
        }
    }
}

/** El corte del ticket: dos muescas del color del fondo y una línea punteada. */
@Composable
private fun CorteTicket() {
    val linea = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(14.dp)) {
        val r = 7.dp.toPx()
        drawCircle(ColoresMarca.CocinaFondo, r, Offset(0f, size.height / 2))
        drawCircle(ColoresMarca.CocinaFondo, r, Offset(size.width, size.height / 2))
        drawLine(
            linea, Offset(r * 2.5f, size.height / 2), Offset(size.width - r * 2.5f, size.height / 2),
            strokeWidth = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
        )
    }
}

@Composable
private fun FilaPlatillo(platillo: PlatilloComanda, ocupado: Boolean, onAvanzar: () -> Unit, onAnular: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.sm),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.md, vertical = Dimens.sm)
    ) {
        ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
            TextoPlatillo(platillo, Modifier.weight(1f))
        }
        BotonEstado(platillo, ocupado, onAvanzar)
        // HU-18: lo que ya se empezó se puede anular; sus insumos quedan como merma
        if (sePuedeAnularEnCocina(platillo.estado)) {
            IconButton(onClick = onAnular, enabled = !ocupado) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = "Anular ${platillo.nombre}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Dice en qué estado está el platillo; tocarlo lo pasa al siguiente. "Listo" ya no se toca. */
@Composable
private fun BotonEstado(platillo: PlatilloComanda, ocupado: Boolean, onAvanzar: () -> Unit) {
    val colores = MaterialTheme.colorScheme
    val (fondo, texto, etiqueta) = when (platillo.estado) {
        EstadoPlatillo.LISTO -> Triple(colores.primary, colores.onPrimary, "Listo")
        EstadoPlatillo.EN_PREPARACION -> Triple(ColoresMarca.Ambar, ColoresMarca.SobreAmbar, "Preparando")
        else -> Triple(colores.surfaceVariant, colores.onSurface, "Empezar")
    }
    Button(
        onClick = onAvanzar,
        enabled = platillo.siguiente != null && !ocupado,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = Dimens.md),
        colors = ButtonDefaults.buttonColors(
            containerColor = fondo,
            contentColor = texto,
            disabledContainerColor = fondo,
            disabledContentColor = texto
        ),
        modifier = Modifier.heightIn(min = Dimens.altoBotonEstado)
    ) {
        Text(etiqueta, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview(widthDp = 1180, heightDp = 820)
@Composable
private fun ComandaPreview() {
    val ahora = LocalDateTime.of(2026, 11, 1, 13, 18)
    fun plato(id: Long, nombre: String, cantidad: Int, estado: EstadoPlatillo) =
        PlatilloComanda(id, nombre, cantidad, estado, pasoDeCocina(estado))
    GastroMindCocinaTheme {
        ComandaScreen(
            nombre = "Cocinero Sede Central",
            estado = PedidosUiState(
                cargando = false,
                ahora = ahora,
                comandas = listOf(
                    Comanda(1, 4, ahora.minusMinutes(13), 13, Urgencia.DEMORADA, listOf(
                        plato(1, "Lomo saltado", 2, EstadoPlatillo.LISTO),
                        plato(2, "Ceviche clásico", 1, EstadoPlatillo.EN_PREPARACION)
                    )),
                    Comanda(2, 2, ahora.minusMinutes(9), 9, Urgencia.NORMAL, listOf(
                        plato(3, "Ají de gallina", 1, EstadoPlatillo.EN_PREPARACION),
                        plato(4, "Arroz con pollo", 1, EstadoPlatillo.PENDIENTE)
                    )),
                    Comanda(3, 5, ahora.minusMinutes(1), 1, Urgencia.NUEVA, listOf(
                        plato(5, "Lomo saltado", 3, EstadoPlatillo.PENDIENTE)
                    ))
                )
            ),
            onAvanzar = { _, _ -> },
            onCerrarSesion = {}
        )
    }
}

private fun conteo(n: Int, nombre: String) = if (n == 1) "1 $nombre" else "$n ${nombre}s"
