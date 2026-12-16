package com.example.corpalivapp.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.corpalivapp.Marfil
import com.example.corpalivapp.TextoPrincipal
import com.example.corpalivapp.TextoSecundario
import com.example.corpalivapp.VerdePrincipal
import com.example.corpalivapp.ui.auth.components.BotonPrincipal
import com.example.corpalivapp.ui.auth.components.CampoPassword
import com.example.corpalivapp.ui.auth.components.CampoTextoValidado
import com.example.corpalivapp.ui.auth.components.EncabezadoAuth
import com.example.corpalivapp.ui.auth.components.MensajeErrorGeneral

/**
 * Pantalla de recuperacion de contraseña.
 * Paso 1: solicitar el token por correo. Paso 2: ingresar token y nueva contraseña.
 * El token es de un solo uso y expira a los 30 minutos (configurable en ms-auth).
 */
@Composable
fun RecuperarPasswordScreen(
    viewModel: RecuperarViewModel,
    onVolverAlLogin: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Marfil)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EncabezadoAuth(
                titulo = when (estado.paso) {
                    PasoRecuperacion.SOLICITAR -> "Recupera tu contraseña"
                    PasoRecuperacion.RESTABLECER -> "Nueva contraseña"
                    PasoRecuperacion.LISTO -> "Contraseña actualizada"
                },
                subtitulo = when (estado.paso) {
                    PasoRecuperacion.SOLICITAR ->
                        "Ingresa tu correo y te enviaremos un token de recuperación."
                    PasoRecuperacion.RESTABLECER ->
                        "Ingresa el token recibido (vence en 30 minutos y sirve una sola vez) y tu nueva contraseña."
                    PasoRecuperacion.LISTO ->
                        "Ya puedes iniciar sesión con tu nueva contraseña."
                }
            )

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (estado.paso) {
                        PasoRecuperacion.SOLICITAR -> {
                            CampoTextoValidado(
                                valor = estado.email,
                                onValorChange = viewModel::onEmailChange,
                                etiqueta = "Correo electrónico",
                                error = estado.emailError,
                                icono = Icons.Default.Email,
                                keyboardType = KeyboardType.Email
                            )
                            MensajeErrorGeneral(estado.error)
                            if (estado.mensaje != null) {
                                Text(estado.mensaje!!, fontSize = 13.sp, color = TextoSecundario)
                            }
                            Spacer(Modifier.height(8.dp))
                            BotonPrincipal(
                                texto = "Enviar token de recuperación",
                                cargando = estado.cargando,
                                onClick = viewModel::solicitar
                            )
                        }

                        PasoRecuperacion.RESTABLECER -> {
                            if (estado.mensaje != null) {
                                Text(estado.mensaje!!, fontSize = 13.sp, color = TextoSecundario)
                            }
                            if (estado.tokenDemo != null) {
                                Text(
                                    "Modo demo (EXPOSE_RESET_TOKEN=true): token = ${estado.tokenDemo}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VerdePrincipal
                                )
                            }
                            CampoTextoValidado(
                                valor = estado.token,
                                onValorChange = viewModel::onTokenChange,
                                etiqueta = "Token de recuperación",
                                error = estado.tokenError,
                                icono = Icons.Default.Key
                            )
                            CampoPassword(
                                valor = estado.password,
                                onValorChange = viewModel::onPasswordChange,
                                etiqueta = "Nueva contraseña",
                                error = estado.passwordError
                            )
                            CampoPassword(
                                valor = estado.confirmar,
                                onValorChange = viewModel::onConfirmarChange,
                                etiqueta = "Confirmar nueva contraseña",
                                error = estado.confirmarError
                            )
                            Text(
                                "Debe tener entre 8 y 72 caracteres, con mayúscula, minúscula y número.",
                                fontSize = 12.sp,
                                color = TextoSecundario
                            )
                            MensajeErrorGeneral(estado.error)
                            Spacer(Modifier.height(4.dp))
                            BotonPrincipal(
                                texto = "Restablecer contraseña",
                                cargando = estado.cargando,
                                onClick = viewModel::restablecer
                            )
                            TextButton(
                                onClick = viewModel::volverASolicitar,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Solicitar un token nuevo", color = VerdePrincipal)
                            }
                        }

                        PasoRecuperacion.LISTO -> {
                            Text(
                                estado.mensaje ?: "Contraseña actualizada correctamente.",
                                fontSize = 14.sp,
                                color = TextoPrincipal
                            )
                            Spacer(Modifier.height(8.dp))
                            BotonPrincipal(
                                texto = "Volver a iniciar sesión",
                                cargando = false,
                                onClick = {
                                    viewModel.limpiar()
                                    onVolverAlLogin()
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (estado.paso != PasoRecuperacion.LISTO) {
                TextButton(
                    onClick = {
                        viewModel.limpiar()
                        onVolverAlLogin()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Volver a iniciar sesión",
                        color = VerdePrincipal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "En producción el token se envía por correo y nunca se muestra en la app.",
                fontSize = 12.sp,
                color = TextoSecundario,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
