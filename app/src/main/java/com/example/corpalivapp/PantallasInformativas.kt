package com.example.corpalivapp

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.ui.viewinterop.AndroidView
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
fun ProgramasScreen(onIrA: (Destino) -> Unit) {
    PantallaBase(
        titulo = "Programas",
        introduccion = "Estas son las áreas de trabajo con las que CORPALIV busca generar " +
                "inclusión social y laboral."
    ) {
        TarjetaContenido(
            icono = Icons.Default.School,
            titulo = "Formación",
            texto = "Programas para desarrollar habilidades y fortalecer la autonomía."
        )
        TarjetaContenido(
            icono = Icons.Default.Work,
            titulo = "Preparación para el empleo",
            texto = "Acompañamiento para prepararse y participar en el mundo laboral."
        )
        TarjetaContenido(
            icono = Icons.Default.Storefront,
            titulo = "Producción y comercialización",
            texto = "Elaboración y venta de productos con impacto social."
        )
        TarjetaContenido(
            icono = Icons.Default.Business,
            titulo = "RSE y vinculación",
            texto = "Iniciativas de responsabilidad social empresarial y trabajo conjunto con " +
                    "empresas, familias y donantes."
        )

        Subtitulo("Impacto en cifras")
        TarjetaContenido(
            icono = Icons.Default.Info,
            titulo = "Indicadores en preparación",
            texto = "Publicaremos indicadores de impacto cuando CORPALIV los entregue " +
                    "verificados y autorizados.",
            etiqueta = "Próximamente"
        )

        BotonPrincipal("Quiero colaborar") { onIrA(Destino.Colaborar) }
    }
}

@Composable
fun ProductosScreen(onIrA: (Destino) -> Unit) {
    PantallaBase(
        titulo = "Productos y servicios",
        introduccion = "Explora la oferta de productos, servicios e iniciativas con impacto " +
                "social de Alba Lab."
    ) {
        TarjetaContenido(
            icono = Icons.Default.Storefront,
            titulo = "Productos",
            texto = "Productos elaborados en Alba Lab.",
            textoBoton = "Solicitar información"
        ) { onIrA(Destino.Contacto) }

        TarjetaContenido(
            icono = Icons.Default.Build,
            titulo = "Servicios",
            texto = "Servicios que puedes solicitar a Alba Lab.",
            textoBoton = "Solicitar información"
        ) { onIrA(Destino.Contacto) }

        TarjetaContenido(
            icono = Icons.Default.School,
            titulo = "Capacitaciones e iniciativas de RSE",
            texto = "Actividades de formación y responsabilidad social para empresas.",
            textoBoton = "Solicitar información"
        ) { onIrA(Destino.Contacto) }

        Text(
            "No mostramos precios ni disponibilidad hasta contar con el catálogo oficial.",
            fontSize = 14.sp,
            color = TextoSecundario
        )
    }
}

@Composable
fun HistoriasScreen(onIrA: (Destino) -> Unit) {
    PantallaBase(
        titulo = "Historias de impacto",
        introduccion = "Aquí compartiremos historias de participación e inclusión, siempre con " +
                "autorización y cuidando la privacidad de las personas."
    ) {

        TarjetaContenido(
            icono = Icons.Default.Business,
            titulo = "Una empresa se suma",
            texto = "Una empresa conoce Alba Lab, solicita información y coordina con el equipo " +
                    "de vinculación una alianza."
        )
        TarjetaContenido(
            icono = Icons.Default.Groups,
            titulo = "Una familia se involucra",
            texto = "Una familia pregunta cómo participar como voluntaria y recibe orientación " +
                    "del equipo."
        )

        Text(
            "Estas historias son ejemplos inventados para mostrar cómo se verá esta sección. " +
                    "Las historias reales se publicarán solo con autorización y de forma anónima " +
                    "cuando corresponda.",
            fontSize = 14.sp,
            color = TextoSecundario
        )

        BotonPrincipal("Quiero colaborar") { onIrA(Destino.Colaborar) }
    }
}

@Composable
fun ColaborarScreen(onIrA: (Destino) -> Unit, vm: VinculacionViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()
    var tiposAbierto by remember { mutableStateOf(false) }
    val tipoSeleccionado = estado.tipos.find { it.id == estado.tipoId }?.nombre ?: "Seleccionar tipo"

    PantallaBase(
        titulo = "Formas de colaborar",
        introduccion = "Cuéntanos cómo te gustaría colaborar y te contactaremos a la brevedad."
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Nueva solicitud", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextoPrincipal)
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
                BotonPrincipal(if (estado.enviando) "Enviando..." else "Enviar solicitud") { vm.enviar() }
                OutlinedButton(onClick = { vm.cargar() }, modifier = Modifier.fillMaxWidth()) { Text("Recargar mis solicitudes") }
            }
        }

        Subtitulo("Mis solicitudes")
        if (estado.cargando) {
            CircularProgressIndicator(color = VerdePrincipal)
        }
        if (estado.misSolicitudes.isEmpty() && !estado.cargando) {
            Text("Aún no tienes solicitudes registradas.", color = TextoSecundario)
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

    PantallaBase(
        titulo = "Contacto",
        introduccion = "Estamos para escucharte. Escríbenos, visítanos o conoce más sobre CORPALIV."
    ) {
        TarjetaContenido(
            icono = Icons.Default.Email,
            titulo = "Escríbenos",
            texto = "comunicaciones@corpaliv.cl",
            textoBoton = "Enviar correo"
        ) { abrirEnlaceExterno(context, EnlacesCorpaliv.CORREO_CONTACTO) }

        BotonPrincipal("Escribir por WhatsApp") { abrirEnlaceExterno(context, EnlacesCorpaliv.WHATSAPP) }

        BotonPrincipal("Visitar sitio web de Corpaliv") {
            abrirEnlaceExterno(context, EnlacesCorpaliv.SITIO_WEB)
        }

        Subtitulo("Nuestra ubicación")
        Text(
            "Lo Encalada 207, Ñuñoa, Santiago",
            fontSize = 14.sp,
            color = TextoSecundario
        )
        MapaUbicacionCorpaliv()
        OutlinedButton(
            onClick = { abrirEnlaceExterno(context, EnlacesCorpaliv.UBICACION_MAPS) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Abrir en Google Maps")
        }

        RedesSocialesCorpaliv()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MapaUbicacionCorpaliv() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    webViewClient = WebViewClient()
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    val mapaHtml = """
                        <!DOCTYPE html>
                        <html>
                        <head>
                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                            <style>
                                html, body {
                                    width: 100%;
                                    height: 260px;
                                    margin: 0;
                                    padding: 0;
                                    overflow: hidden;
                                    background: #ffffff;
                                }
                                iframe {
                                    display: block;
                                    width: 100%;
                                    height: 260px;
                                    border: 0;
                                }
                            </style>
                        </head>
                        <body>
                            <iframe
                                src="https://www.google.com/maps?q=Lo%20Encalada%20207%2C%20%C3%91u%C3%B1oa%2C%20Santiago&z=16&output=embed"
                                allowfullscreen
                                referrerpolicy="no-referrer-when-downgrade">
                            </iframe>
                        </body>
                        </html>
                    """.trimIndent()
                    loadDataWithBaseURL(
                        "https://www.google.com/",
                        mapaHtml,
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(20.dp))
        )
    }
}

// ---------------------------------------------------------------------------
// Componentes reutilizables (privados a este archivo)
// ---------------------------------------------------------------------------

@Composable
private fun PantallaBase(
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
private fun Subtitulo(texto: String) {
    Text(texto, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
}

@Composable
private fun Etiqueta(texto: String) {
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
private fun BotonPrincipal(texto: String, onClick: () -> Unit) {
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
private fun TarjetaContenido(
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
