package com.gastromind.app.ui.login

import com.gastromind.app.ui.theme.GastroMindIngresoTheme
import com.gastromind.app.ui.theme.ColoresMarca
import com.gastromind.app.ui.components.inicialesDe
import com.gastromind.app.ui.components.LogoGastroMind
import com.gastromind.app.R
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gastromind.app.data.session.EmpleadoRecordado
import com.gastromind.app.ui.components.AvatarIniciales
import com.gastromind.app.ui.components.BotonPrincipal
import com.gastromind.app.ui.components.BotonTexto
import com.gastromind.app.ui.components.CampoTexto
import com.gastromind.app.ui.components.Marca
import com.gastromind.app.ui.components.MensajeError
import com.gastromind.app.ui.components.PuntosPin
import com.gastromind.app.ui.components.TecladoPin
import com.gastromind.app.ui.theme.Dimens
import com.gastromind.app.ui.theme.GastroMindTheme

@Composable
fun LoginRoute(vm: LoginViewModel = viewModel(factory = LoginViewModel.Factory)) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    LoginScreen(
        state = state,
        onCorreo = vm::onCorreo,
        onPassword = vm::onPassword,
        onDigito = vm::onDigito,
        onBorrar = vm::onBorrar,
        onModo = vm::onModo,
        onNoSoyYo = { vm.onNoSoyYo() },
        onEntrarConCorreo = vm::entrarConCorreo
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    onCorreo: (String) -> Unit,
    onPassword: (String) -> Unit,
    onDigito: (Char) -> Unit,
    onBorrar: () -> Unit,
    onModo: (ModoIngreso) -> Unit,
    onNoSoyYo: () -> Unit,
    onEntrarConCorreo: () -> Unit
) {
    // Rediseño v2: foto del salón a pantalla completa con un velo verde y el contenido abajo, sobre vidrio
    GastroMindIngresoTheme {
        Box(Modifier.fillMaxSize().background(ColoresMarca.VerdeNoche)) {
            Image(
                painterResource(R.drawable.foto_salon), contentDescription = null,
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to ColoresMarca.VerdeNoche.copy(alpha = 0.35f),
                        0.4f to ColoresMarca.VerdeNoche.copy(alpha = 0.78f),
                        0.7f to ColoresMarca.VerdeNoche.copy(alpha = 0.97f)
                    )
                )
            )
            // Arriba y no centrado: si apareciera o se fuera el mensaje de error, un contenido centrado se movería
            // y el siguiente toque caería fuera de la tecla. El error va al final, debajo del teclado.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.lg),
                modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.xl, vertical = Dimens.lg)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.md),
                    modifier = Modifier.widthIn(max = Dimens.anchoFormulario).fillMaxWidth()
                ) {
                    LogoGastroMind(48.dp)
                    Column {
                        Text("GastroMind", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("Personal del restaurante", style = MaterialTheme.typography.bodySmall, color = ColoresMarca.TextoSobreVerde)
                    }
                }
                Spacer(Modifier.height(Dimens.xxl * 3))
                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.xs),
                    modifier = Modifier.widthIn(max = Dimens.anchoFormulario).fillMaxWidth()
                ) {
                    Text(
                        "BIENVENIDO DE VUELTA",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = ColoresMarca.Ambar
                    )
                    Text("Ingresa a tu turno", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.lg),
                    modifier = Modifier.widthIn(max = Dimens.anchoFormulario).fillMaxWidth()
                ) {
                    when (state.modo) {
                        ModoIngreso.PIN -> IngresoConPin(state, onCorreo, onDigito, onBorrar, onNoSoyYo)
                        ModoIngreso.CORREO -> IngresoConCorreo(state, onCorreo, onPassword, onEntrarConCorreo)
                    }
                    state.error?.let { MensajeError(it) }
                    BotonTexto(
                        texto = if (state.modo == ModoIngreso.PIN) "¿Sin PIN? Entrar con correo" else "Entrar con mi PIN",
                        onClick = { onModo(if (state.modo == ModoIngreso.PIN) ModoIngreso.CORREO else ModoIngreso.PIN) }
                    )
                }
            }
        }
    }
}

@Composable
private fun IngresoConPin(
    state: LoginUiState,
    onCorreo: (String) -> Unit,
    onDigito: (Char) -> Unit,
    onBorrar: () -> Unit,
    onNoSoyYo: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Dimens.lg)) {
        val recordado = state.recordado
        if (recordado != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.md),
                modifier = Modifier.fillMaxWidth()
                    .background(ColoresMarca.Vidrio, RoundedCornerShape(18.dp))
                    .border(1.dp, ColoresMarca.BordeVidrio, RoundedCornerShape(18.dp))
                    .padding(horizontal = Dimens.md, vertical = Dimens.md)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(44.dp).background(
                        Brush.linearGradient(listOf(ColoresMarca.Ambar, Color(0xFFE07B2B))), RoundedCornerShape(14.dp)
                    )
                ) { Text(inicialesDe(recordado.nombreCompleto), fontWeight = FontWeight.ExtraBold, color = ColoresMarca.SobreAmbar) }
                Column(Modifier.weight(1f)) {
                    Text(recordado.nombreCompleto, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(recordado.correo, style = MaterialTheme.typography.bodySmall, color = ColoresMarca.TextoSobreVerde, maxLines = 1)
                }
                Text(
                    "¿No eres tú?", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                    color = ColoresMarca.Ambar, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onNoSoyYo).padding(Dimens.xs)
                )
            }
        } else {
            CampoTexto(
                valor = state.correo,
                onCambio = onCorreo,
                etiqueta = "Correo",
                tipoTeclado = KeyboardType.Email,
                accion = ImeAction.Done,
                habilitado = !state.cargando
            )
        }
        Text("Ingresa tu PIN", style = MaterialTheme.typography.titleSmall, color = ColoresMarca.TextoSobreVerde)
        PuntosPin(digitos = state.pin.length)
        TecladoPin(onDigito = onDigito, onBorrar = onBorrar, habilitado = !state.cargando)
    }
}

@Composable
private fun IngresoConCorreo(
    state: LoginUiState,
    onCorreo: (String) -> Unit,
    onPassword: (String) -> Unit,
    onEntrar: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.md)) {
        CampoTexto(
            valor = state.correo,
            onCambio = onCorreo,
            etiqueta = "Correo",
            tipoTeclado = KeyboardType.Email,
            habilitado = !state.cargando
        )
        CampoTexto(
            valor = state.password,
            onCambio = onPassword,
            etiqueta = "Contraseña",
            tipoTeclado = KeyboardType.Password,
            accion = ImeAction.Done,
            onAccion = onEntrar,
            esSecreto = true,
            habilitado = !state.cargando
        )
        BotonPrincipal("Entrar", onEntrar, cargando = state.cargando)
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun LoginPinPreview() {
    GastroMindTheme {
        LoginScreen(
            state = LoginUiState(recordado = EmpleadoRecordado("cocina.central@gastromind.demo", "Cocinero Sede Central"), pin = "12"),
            onCorreo = {}, onPassword = {}, onDigito = {}, onBorrar = {}, onModo = {}, onNoSoyYo = {}, onEntrarConCorreo = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun LoginCorreoPreview() {
    GastroMindTheme {
        LoginScreen(
            state = LoginUiState(modo = ModoIngreso.CORREO, correo = "mozo.central@gastromind.demo", error = "Credenciales inválidas"),
            onCorreo = {}, onPassword = {}, onDigito = {}, onBorrar = {}, onModo = {}, onNoSoyYo = {}, onEntrarConCorreo = {}
        )
    }
}
