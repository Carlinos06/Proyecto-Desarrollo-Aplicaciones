package com.example.corpalivapp.ui.vinculacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.Etiqueta
import com.example.corpalivapp.PantallaBase
import com.example.corpalivapp.Subtitulo
import com.example.corpalivapp.TextoPrincipal
import com.example.corpalivapp.TextoSecundario
import com.example.corpalivapp.VerdePrincipal
import com.example.corpalivapp.VerdeSuave
import com.example.corpalivapp.data.model.Roles
import com.example.corpalivapp.data.remote.dto.EstadoSolicitud
import com.example.corpalivapp.data.remote.dto.SolicitudResponse

/**
 * Gestion de solicitudes de vinculacion (CRUD completo):
 * - USER: no ve esta pantalla ni puede cambiar estado/eliminar.
 * - AUDITOR (cuarto rol): solo lectura de todas las solicitudes e historial.
 * - GESTOR: cambia el estado (PATCH) con observacion.
 * - ADMIN: ademas elimina (DELETE) previa confirmacion.
 */
@Composable
fun SolicitudesGestionScreen(vm: VinculacionViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()

    PantallaBase(
        titulo = "Gestión de solicitudes",
        introduccion = "Solicitudes de colaboración de todos los usuarios. Tu rol: " +
                Roles.etiqueta(estado.rol) + "."
    ) {
        if (!estado.esStaff) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Acceso restringido", fontWeight = FontWeight.Bold, color = TextoPrincipal)
                    Text(
                        "Solo los roles Gestor, Auditor y Administrador pueden revisar todas las solicitudes.",
                        fontSize = 14.sp,
                        color = TextoSecundario
                    )
                }
            }
            return@PantallaBase
        }

        if (estado.esAuditor) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = VerdeSuave)
            ) {
                Text(
                    "Rol Auditor: puedes revisar todas las solicitudes, pero no cambiar su estado ni eliminarlas.",
                    modifier = Modifier.padding(14.dp),
                    fontSize = 14.sp,
                    color = TextoPrincipal
                )
            }
        }

        if (estado.error != null) {
            Text(estado.error!!, color = Color(0xFFB00020), fontSize = 14.sp)
        }
        if (estado.exito != null) {
            Text(estado.exito!!, color = VerdePrincipal, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { vm.cargar() }, modifier = Modifier.weight(1f)) {
                Text("Recargar")
            }
            if (estado.actualizando) {
                CircularProgressIndicator(
                    color = VerdePrincipal,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 3.dp
                )
            }
        }

        if (estado.cargando) {
            CircularProgressIndicator(color = VerdePrincipal)
        }

        if (!estado.cargando && estado.todasSolicitudes.isEmpty() && estado.error == null) {
            Text("No hay solicitudes registradas todavía.", color = TextoSecundario, fontSize = 15.sp)
        }

        Subtitulo("Solicitudes (${estado.todasSolicitudes.size})")

        estado.todasSolicitudes.forEach { solicitud ->
            TarjetaSolicitudGestion(
                solicitud = solicitud,
                esGestor = estado.esGestor,
                esAdmin = estado.esAdmin,
                onCambiarEstado = { vm.abrirEdicion(solicitud) },
                onEliminar = { vm.pedirEliminar(solicitud) }
            )
        }
    }

    // Dialogo para cambiar estado (GESTOR / ADMIN)
    val editando = estado.solicitudEditando
    if (editando != null) {
        var menuAbierto by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { vm.cerrarEdicion() },
            title = { Text("Solicitud #${editando.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Estado actual: ${EstadoSolicitud.etiqueta(editando.estado)}",
                        fontSize = 14.sp,
                        color = TextoSecundario
                    )
                    Box {
                        OutlinedButton(onClick = { menuAbierto = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                if (estado.estadoNuevo.isBlank()) "Seleccionar nuevo estado"
                                else EstadoSolicitud.etiqueta(estado.estadoNuevo)
                            )
                        }
                        DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                            EstadoSolicitud.todos
                                .filter { it != editando.estado }
                                .forEach { nuevoEstado ->
                                    DropdownMenuItem(
                                        text = { Text(EstadoSolicitud.etiqueta(nuevoEstado)) },
                                        onClick = {
                                            vm.onEstadoNuevo(nuevoEstado)
                                            menuAbierto = false
                                        }
                                    )
                                }
                        }
                    }
                    OutlinedTextField(
                        value = estado.observacion,
                        onValueChange = vm::onObservacion,
                        label = { Text("Observación (opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "El backend valida las transiciones permitidas entre estados.",
                        fontSize = 12.sp,
                        color = TextoSecundario
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.guardarEstado() },
                    enabled = !estado.actualizando && estado.estadoNuevo.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = VerdePrincipal)
                ) {
                    Text(if (estado.actualizando) "Guardando..." else "Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.cerrarEdicion() }) { Text("Cancelar") }
            }
        )
    }

    // Confirmacion antes de eliminar (ADMIN)
    val eliminando = estado.solicitudEliminando
    if (eliminando != null) {
        AlertDialog(
            onDismissRequest = { vm.cancelarEliminar() },
            title = { Text("¿Eliminar solicitud #${eliminando.id}?") },
            text = {
                Text(
                    "Esta acción eliminará la solicitud y su historial de cambios. No se puede deshacer.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { vm.confirmarEliminar() },
                    enabled = !estado.actualizando,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB00020))
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.cancelarEliminar() }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaSolicitudGestion(
    solicitud: SolicitudResponse,
    esGestor: Boolean,
    esAdmin: Boolean,
    onCambiarEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Assignment,
                        contentDescription = null,
                        tint = VerdePrincipal
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "#${solicitud.id ?: "-"} · ${solicitud.tipoColaboracion?.nombre ?: "Colaboración"}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = TextoPrincipal
                    )
                    Text(
                        solicitud.nombreContacto ?: "Sin nombre",
                        fontSize = 14.sp,
                        color = TextoSecundario
                    )
                }
                Etiqueta(EstadoSolicitud.etiqueta(solicitud.estado))
            }

            val contacto = listOfNotNull(solicitud.email, solicitud.telefono).joinToString(" · ")
            if (contacto.isNotBlank()) {
                Text("Contacto: $contacto", fontSize = 13.sp, color = TextoSecundario)
            }
            if (!solicitud.organizacion.isNullOrBlank()) {
                Text("Organización: ${solicitud.organizacion}", fontSize = 13.sp, color = TextoSecundario)
            }
            if (!solicitud.mensaje.isNullOrBlank()) {
                Text(solicitud.mensaje, fontSize = 14.sp, color = TextoPrincipal)
            }
            if (!solicitud.fechaCreacion.isNullOrBlank()) {
                Text("Creada: ${solicitud.fechaCreacion}", fontSize = 12.sp, color = TextoSecundario)
            }

            if (esGestor || esAdmin) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (esGestor) {
                        Button(
                            onClick = onCambiarEstado,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = VerdePrincipal)
                        ) {
                            Text("Cambiar estado")
                        }
                    }
                    if (esAdmin) {
                        OutlinedButton(
                            onClick = onEliminar,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Eliminar", color = Color(0xFFB00020))
                        }
                    }
                }
            }
        }
    }
}
