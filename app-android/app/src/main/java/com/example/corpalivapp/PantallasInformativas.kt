package com.example.corpalivapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.ui.vinculacion.VinculacionViewModel

@Composable
fun QuienesSomosScreen(onIrA: (Destino) -> Unit) {
    PantallaBase(
        titulo = "Quiénes somos",
        introduccion = "CORPALIV es la Corporación de Padres y Amigos por el Limitado Visual. " +
                "Promueve la inclusión y la autonomía de personas con discapacidad múltiple."
    ) {
        Subtitulo("Nuestro nombre")
        Text(
            "Corporación de Padres y Amigos por el Limitado Visual (CORPALIV).",
            fontSize = 16.sp,
            color = TextoSecundario
        )

        TarjetaContenido(
            icono = Icons.Default.Favorite,
            titulo = "Nuestro propósito",
            texto = "Que las personas con discapacidad múltiple tengan más autonomía, participen " +
                    "en la sociedad y accedan a oportunidades laborales."
        )
        TarjetaContenido(
            icono = Icons.Default.School,
            titulo = "Escuela Especial Jan Van Dijk",
            texto = "Una de las vías a través de las cuales CORPALIV desarrolla sus programas " +
                    "de formación y preparación para el empleo."
        )
        TarjetaContenido(
            icono = Icons.Default.Groups,
            titulo = "Red Sociolaboral Alba Lab",
            texto = "Impulsa la producción y comercialización de productos, y la vinculación " +
                    "con empresas, familias y donantes."
        )

        BotonPrincipal("Ver formas de colaborar") { onIrA(Destino.Colaborar) }
    }
}

@Composable
fun ColaborarScreen(onIrA: (Destino) -> Unit, vm: VinculacionViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()
    var tiposAbierto by remember { mutableStateOf(false) }
    val tipoSeleccionado = estado.tipos.find { it.id == estado.tipoId }?.nombre ?: "Seleccionar tipo"

    PantallaBase(
        titulo = "Formas de colaborar",
        introduccion = "Envía una solicitud real al microservicio de vinculación (backend). " +
                "Aquí se demuestra integración CRUD con base de datos."
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Nueva solicitud (CREATE)", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextoPrincipal)
                OutlinedTextField(value = estado.nombre, onValueChange = vm::onNombre, label = { Text("Nombre contacto") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = estado.email, onValueChange = vm::onEmail, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                Box {
                    OutlinedButton(onClick = { tiposAbierto = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(tipoSeleccionado)
                    }
                    DropdownMenu(expanded = tiposAbierto, onDismissRequest = { tiposAbierto = false }) {
                        estado.tipos.forEach { tipo ->
                            DropdownMenuItem(text = { Text(tipo.nombre ?: "Tipo") }, onClick = {
                                tipo.id?.let { vm.onTipo(it) }
                                tiposAbierto = false
                            })
                        }
                    }
                }
                OutlinedTextField(value = estado.mensaje, onValueChange = vm::onMensaje, label = { Text("Mensaje") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                if (estado.error != null) Text(estado.error!!, color = Color(0xFFB00020), fontSize = 13.sp)
                if (estado.exito != null) Text(estado.exito!!, color = VerdePrincipal, fontSize = 13.sp)
                BotonPrincipal(if (estado.enviando) "Enviando..." else "Enviar solicitud al backend") { vm.enviar() }
                OutlinedButton(onClick = { vm.cargar() }, modifier = Modifier.fillMaxWidth()) { Text("Recargar mis solicitudes (READ)") }
            }
        }

        Subtitulo("Mis solicitudes (READ desde BD)")
        if (estado.cargando) {
            CircularProgressIndicator(color = VerdePrincipal)
        }
        if (estado.misSolicitudes.isEmpty() && !estado.cargando) {
            Text("No hay solicitudes o no se pudo conectar. Verifica backend y sesión.", color = TextoSecundario)
        }
        estado.misSolicitudes.forEach { sol ->
            TarjetaContenido(
                icono = Icons.Default.Assignment,
                titulo = "#${sol.id ?: "-"} - ${sol.tipoColaboracion?.nombre ?: "Colaboración"}",
                texto = "Estado: ${sol.estado ?: "-"}\n${sol.mensaje.orEmpty()}",
                etiqueta = sol.estado
            )
        }

        BotonPrincipal("Ir al formulario de donación") { onIrA(Destino.Donar) }
    }
}

@Composable
fun ContactoScreen() {
    val context = LocalContext.current
    val vm: VinculacionViewModel = viewModel()
    val estado by vm.estado.collectAsState()

    PantallaBase(
        titulo = "Contacto",
        introduccion = "Contacto y evidencia de consumo de API externa con Retrofit."
    ) {
        TarjetaContenido(
            icono = Icons.Default.Email,
            titulo = "Escríbenos",
            texto = "comunicaciones@corpaliv.cl",
            textoBoton = "Enviar correo"
        ) { abrirEnlaceExterno(context, EnlacesCorpaliv.CORREO_CONTACTO) }

        BotonPrincipal("Escribir por WhatsApp") { abrirEnlaceExterno(context, EnlacesCorpaliv.WHATSAPP) }

        Subtitulo("Visita nuestro sitio web")
        Text("Posts obtenidos desde la pagina web de Corpaliv:", color = TextoSecundario, fontSize = 14.sp)
        if (estado.postsExternos.isEmpty()) {
            Text("Cargando o sin datos externos. Pulsa recargar.", color = TextoSecundario)
        }
        estado.postsExternos.forEach { post ->
            TarjetaContenido(
                icono = Icons.Default.Public,
                titulo = post.title ?: "Post",
                texto = post.body ?: "",
                etiqueta = "API externa #${post.id ?: "-"}"
            )
        }
        OutlinedButton(onClick = { vm.cargar() }, modifier = Modifier.fillMaxWidth()) { Text("Recargar API externa") }

        RedesSocialesCorpaliv()
    }
}

// ---------------------------------------------------------------------------
// Componentes reutilizables (privados a este archivo)
// ---------------------------------------------------------------------------

@Composable
internal fun PantallaBase(
    titulo: String,
    introduccion: String,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Marfil)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(titulo, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
        Text(introduccion, fontSize = 16.sp, color = TextoSecundario)
        contenido()
        Spacer(Modifier.height(80.dp))
    }
}

@Composable
internal fun Subtitulo(texto: String) {
    Text(texto, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
}

@Composable
internal fun Etiqueta(texto: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(VerdeSuave)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(texto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextoPrincipal)
    }
}

@Composable
internal fun BotonPrincipal(texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = VerdePrincipal,
            contentColor = Color.White
        )
    ) {
        Text(texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun TarjetaContenido(
    icono: ImageVector,
    titulo: String,
    texto: String,
    etiqueta: String? = null,
    textoBoton: String? = null,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(VerdeSuave),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icono, contentDescription = null, tint = VerdePrincipal)
                }
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                    Text(texto, fontSize = 16.sp, color = TextoSecundario)
                }
            }
            if (etiqueta != null) {
                Etiqueta(etiqueta)
            }
            if (textoBoton != null) {
                BotonPrincipal(textoBoton, onClick)
            }
        }
    }
}