package com.gastromind.app.ui.mozo

import com.gastromind.app.ui.theme.ColoresMarca
import com.gastromind.app.ui.components.FotoPlatillo
import com.gastromind.app.ui.components.BotonDegradado
import com.gastromind.app.R
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gastromind.app.data.repository.Cuenta
import com.gastromind.app.data.repository.EstadoPlatillo
import com.gastromind.app.data.repository.Pedido
import com.gastromind.app.data.repository.LineaCuenta
import com.gastromind.app.data.repository.Platillo
import com.gastromind.app.data.repository.PlatilloCarta
import com.gastromind.app.ui.components.BotonPrincipal
import com.gastromind.app.ui.components.BotonTexto
import com.gastromind.app.ui.components.EtiquetaEstado
import com.gastromind.app.ui.components.MensajeError
import com.gastromind.app.ui.components.PantallaCarga
import com.gastromind.app.ui.theme.Dimens
import com.gastromind.app.ui.theme.FuenteCifras
import com.gastromind.app.ui.theme.GastroMindTheme
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime

@Composable
fun PedidoMesaRoute(
    mesaId: Long,
    mesaNumero: Int,
    onVolver: () -> Unit,
    vm: PedidoMesaViewModel = viewModel(factory = PedidoMesaViewModel.factory(mesaId))
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()
    // Enviado a cocina: se vuelve al salón, donde la mesa ya aparece ocupada
    LaunchedEffect(estado.enviado) {
        if (estado.enviado) onVolver()
    }
    PedidoMesaScreen(
        mesaNumero = mesaNumero,
        estado = estado,
        onSumar = vm::sumar,
        onRestar = vm::restar,
        onEnviar = vm::enviar,
        onReintentar = vm::cargar,
        onVolver = onVolver,
        onPedirCierre = vm::pedirCierre,
        onCancelarCierre = vm::cancelarCierre,
        onCerrar = vm::cerrar
    )
}

/** HU-09 (CA-09): la carta de la mesa. Con un pedido abierto, lo nuevo va como segunda ronda. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidoMesaScreen(
    mesaNumero: Int,
    estado: PedidoMesaUiState,
    onSumar: (Long) -> Unit,
    onRestar: (Long) -> Unit,
    onEnviar: () -> Unit,
    onReintentar: () -> Unit,
    onVolver: () -> Unit,
    onPedirCierre: () -> Unit = {},
    onCancelarCierre: () -> Unit = {},
    onCerrar: () -> Unit = {}
) {
    if (estado.confirmandoCierre) ConfirmarCierre(mesaNumero, onCerrar, onCancelarCierre)
    // Con la cuenta, la mesa ya quedó libre: al aceptar se vuelve al salón
    estado.cuenta?.let { CuentaDialog(it, onVolver) }
    Scaffold(
        bottomBar = {
            if (!estado.cargando && estado.errorCarga == null) BarraEnviar(estado, onEnviar)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            CabeceraFoto(mesaNumero, estado.segundaRonda, onVolver)
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                when {
                    estado.cargando -> PantallaCarga()
                    estado.errorCarga != null -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(Dimens.lg)
                    ) {
                        MensajeError(estado.errorCarga)
                        BotonTexto("Reintentar", onReintentar)
                    }
                    else -> Carta(estado, onSumar, onRestar, onPedirCierre)
                }
            }
        }
    }
}

/** Rediseño v2: cabecera con la foto de un platillo, velo verde, volver y la mesa. */
@Composable
private fun CabeceraFoto(mesaNumero: Int, segundaRonda: Boolean, onVolver: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(150.dp)) {
        Image(
            painterResource(R.drawable.plato_lomo_saltado), contentDescription = null,
            contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize()
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(listOf(ColoresMarca.VerdeNoche.copy(alpha = 0.75f), ColoresMarca.VerdeNoche.copy(alpha = 0.35f), MaterialTheme.colorScheme.background))
            )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.md),
            modifier = Modifier.statusBarsPadding().padding(horizontal = Dimens.lg, vertical = Dimens.md)
        ) {
            IconButton(
                onClick = onVolver,
                modifier = Modifier.size(42.dp).background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
            ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver al salón", tint = Color.White) }
            Column {
                Text(
                    if (segundaRonda) "SEGUNDA RONDA" else "NUEVO PEDIDO",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    fontWeight = FontWeight.ExtraBold, color = Color(0xFFCFE3DA)
                )
                Text("Mesa M$mesaNumero", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
        }
    }
}

@Composable
private fun Carta(
    estado: PedidoMesaUiState,
    onSumar: (Long) -> Unit,
    onRestar: (Long) -> Unit,
    onPedirCierre: () -> Unit
) {
    var categoria by rememberSaveable { mutableStateOf<String?>(null) }
    val visibles = estado.carta.filter { categoria == null || it.categoria == categoria }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(156.dp),
        contentPadding = PaddingValues(start = Dimens.lg, end = Dimens.lg, bottom = Dimens.lg),
        horizontalArrangement = Arrangement.spacedBy(Dimens.md),
        verticalArrangement = Arrangement.spacedBy(Dimens.md),
        modifier = Modifier.widthIn(max = Dimens.anchoContenido).fillMaxSize()
    ) {
        estado.pedidoActual?.let { pedido ->
            item(key = "en-mesa", span = { GridItemSpan(maxLineSpan) }) { YaEnLaMesa(pedido, estado, onPedirCierre) }
        }
        item(key = "categorias", span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Dimens.sm)) {
                ChipCategoria("Todos · ${estado.carta.size}", categoria == null) { categoria = null }
                estado.cartaPorCategoria.keys.forEach { c -> ChipCategoria(c, categoria == c) { categoria = c } }
            }
        }
        if (estado.carta.isEmpty()) {
            item(key = "sin-carta", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    "No hay platillos activos en la carta.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(visibles, key = { it.id }) { platillo ->
            FilaCarta(platillo, estado.cantidades[platillo.id] ?: 0, { onSumar(platillo.id) }, { onRestar(platillo.id) })
        }
    }
}

@Composable
private fun ChipCategoria(texto: String, activa: Boolean, onClick: () -> Unit) {
    val colores = MaterialTheme.colorScheme
    Text(
        texto, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
        color = if (activa) colores.onPrimary else colores.onSurfaceVariant,
        modifier = Modifier.clip(RoundedCornerShape(14.dp))
            .background(if (activa) colores.primary else colores.surface)
            .border(1.dp, if (activa) colores.primary else colores.outlineVariant, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

@Composable
private fun YaEnLaMesa(pedido: Pedido, estado: PedidoMesaUiState, onPedirCierre: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(Dimens.borde, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.xs), modifier = Modifier.fillMaxWidth().padding(Dimens.md)) {
            Text("Ya pedido en la mesa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            pedido.platillos.filter { it.estado != EstadoPlatillo.ANULADO }.forEach { platillo ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "${platillo.cantidad}× ${platillo.nombre}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    EtiquetaEstado(
                        textoEstado(platillo.estado),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = Dimens.xs))
            estado.errorCierre?.let { MensajeError(it) }
            if (estado.todoServido) {
                BotonPrincipal(
                    texto = "Cerrar mesa y ver la cuenta",
                    onClick = onPedirCierre,
                    habilitado = estado.puedeCerrar,
                    cargando = estado.cerrando,
                    modifier = Modifier.fillMaxWidth()
                )
                if (estado.cantidades.isNotEmpty()) {
                    Text(
                        "Envía o quita lo elegido antes de cerrar la mesa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    "Para cerrar la mesa, todo tiene que estar servido o anulado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun textoEstado(estado: EstadoPlatillo) = when (estado) {
    EstadoPlatillo.PENDIENTE -> "Pendiente"
    EstadoPlatillo.EN_PREPARACION -> "En preparación"
    EstadoPlatillo.LISTO -> "Listo"
    EstadoPlatillo.SERVIDO -> "Servido"
    EstadoPlatillo.ANULADO -> "Anulado"
    EstadoPlatillo.DESCONOCIDO -> "—"
}

@Composable
private fun FilaCarta(platillo: PlatilloCarta, cantidad: Int, onSumar: () -> Unit, onRestar: () -> Unit) {
    val elegido = cantidad > 0
    val colores = MaterialTheme.colorScheme
    Surface(
        color = colores.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(if (elegido) 2.dp else Dimens.borde, if (elegido) colores.primary else colores.outlineVariant)
    ) {
        Column {
            Box {
                FotoPlatillo(platillo.nombre, Modifier.fillMaxWidth().height(104.dp))
                Text(
                    platillo.categoria.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = colores.primary,
                    modifier = Modifier.padding(8.dp).background(Color.White.copy(alpha = 0.92f), RoundedCornerShape(8.dp)).padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            Column(Modifier.padding(start = Dimens.md, end = Dimens.md, top = Dimens.sm, bottom = Dimens.md)) {
                Text(platillo.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, maxLines = 2, minLines = 2)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = Dimens.xs)) {
                    Text(soles(platillo.precio), fontFamily = FuenteCifras, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f), maxLines = 1)
                    if (elegido) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.background(colores.primaryContainer, RoundedCornerShape(12.dp)).padding(3.dp)
                        ) {
                            BotonCantidad(Icons.Outlined.Remove, "Quitar uno de ${platillo.nombre}", true, onRestar)
                            Text("$cantidad", fontFamily = FuenteCifras, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                            BotonCantidad(Icons.Outlined.Add, "Agregar uno de ${platillo.nombre}", cantidad < PedidoMesaViewModel.MAXIMO_POR_PLATILLO, onSumar)
                        }
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(colores.primary).clickable(onClick = onSumar)
                        ) { Icon(Icons.Outlined.Add, contentDescription = "Agregar uno de ${platillo.nombre}", tint = colores.onPrimary) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BotonCantidad(icono: androidx.compose.ui.graphics.vector.ImageVector, descripcion: String, habilitado: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(MaterialTheme.colorScheme.surface)
            .clickable(enabled = habilitado, onClick = onClick)
    ) {
        Icon(
            icono, contentDescription = descripcion, modifier = Modifier.size(16.dp),
            tint = if (habilitado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    }
}

/** Rediseño v2: carrito flotante oscuro con la cantidad, el total y el botón de enviar. */
@Composable
private fun BarraEnviar(estado: PedidoMesaUiState, onEnviar: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.sm),
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Dimens.lg, vertical = Dimens.md)
    ) {
        estado.errorEnvio?.let { MensajeError(it, Modifier.widthIn(max = Dimens.anchoContenido)) }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.md),
            modifier = Modifier.widthIn(max = Dimens.anchoContenido).fillMaxWidth().height(66.dp)
                .shadow(16.dp, RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(22.dp))
                .padding(start = Dimens.lg, end = Dimens.sm)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(34.dp).background(ColoresMarca.Ambar, RoundedCornerShape(11.dp))
            ) { Text("${estado.totalPlatillos}", fontWeight = FontWeight.ExtraBold, color = ColoresMarca.SobreAmbar) }
            Column(Modifier.weight(1f)) {
                Text(
                    if (estado.totalPlatillos == 1) "1 platillo" else "${estado.totalPlatillos} platillos",
                    style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FB0A8)
                )
                Text(soles(estado.total), fontFamily = FuenteCifras, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.White)
            }
            if (estado.enviando) {
                CircularProgressIndicator(color = ColoresMarca.Ambar, strokeWidth = 3.dp, modifier = Modifier.size(28.dp).padding(end = Dimens.sm))
            } else {
                BotonDegradado(
                    texto = if (estado.segundaRonda) "Agregar al pedido" else "Enviar a cocina",
                    onClick = onEnviar,
                    habilitado = estado.puedeEnviar,
                    icono = Icons.AutoMirrored.Outlined.ArrowForward
                )
            }
        }
    }
}

@Composable
private fun ConfirmarCierre(mesaNumero: Int, onCerrar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("¿Cerrar la mesa M$mesaNumero?") },
        text = { Text("Se genera la cuenta con lo servido y la mesa queda libre. Ya no se le pueden agregar platillos.") },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar mesa") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

/** HU-12 (CA-12): la cuenta suma solo lo servido. GastroMind no cobra: el mozo la muestra o la dicta. */
@Composable
private fun CuentaDialog(cuenta: Cuenta, onListo: () -> Unit) {
    AlertDialog(
        onDismissRequest = onListo,
        title = { Text("Cuenta · Mesa M${cuenta.mesaNumero}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.xs)) {
                if (cuenta.lineas.isEmpty()) {
                    Text("No hubo platillos servidos.", style = MaterialTheme.typography.bodyMedium)
                }
                cuenta.lineas.forEach { LineaDeCuenta(it) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", style = MaterialTheme.typography.titleMedium)
                    Text(
                        soles(cuenta.total),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FuenteCifras,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    "La mesa quedó libre.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = { TextButton(onClick = onListo) { Text("Listo") } }
    )
}

@Composable
private fun LineaDeCuenta(linea: LineaCuenta) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text("${linea.cantidad}× ${linea.producto}", style = MaterialTheme.typography.bodyMedium)
            Text(
                soles(linea.precioUnitario) + " c/u",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FuenteCifras,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(soles(linea.subtotal), style = MaterialTheme.typography.bodyMedium, fontFamily = FuenteCifras)
    }
}

// Con coma decimal, como el kardex y el prototipo
private fun soles(monto: BigDecimal) = "S/ " + monto.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun PedidoMesaPreview() {
    val carta = listOf(
        PlatilloCarta(1, "Lomo saltado", BigDecimal("32.00"), "Fondos"),
        PlatilloCarta(2, "Arroz con pollo", BigDecimal("25.00"), "Fondos"),
        PlatilloCarta(3, "Chicha morada", BigDecimal("8.00"), "Bebidas")
    )
    val pedido = Pedido(7, 4, LocalDateTime.of(2026, 11, 3, 13, 0), listOf(
        Platillo(10, "Ceviche clásico", 1, EstadoPlatillo.SERVIDO)
    ))
    GastroMindTheme {
        PedidoMesaScreen(
            mesaNumero = 4,
            estado = PedidoMesaUiState(cargando = false, carta = carta, pedidoActual = pedido, cantidades = mapOf(1L to 2, 3L to 1)),
            onSumar = {}, onRestar = {}, onEnviar = {}, onReintentar = {}, onVolver = {}
        )
    }
}
