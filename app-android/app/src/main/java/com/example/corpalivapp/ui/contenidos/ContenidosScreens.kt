package com.example.corpalivapp.ui.contenidos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.BotonPrincipal
import com.example.corpalivapp.Destino
import com.example.corpalivapp.PantallaBase
import com.example.corpalivapp.Subtitulo
import com.example.corpalivapp.TarjetaContenido
import com.example.corpalivapp.TextoPrincipal
import com.example.corpalivapp.TextoSecundario
import com.example.corpalivapp.VerdePrincipal

/**
 * Pantallas de difusion que consumen los contenidos publicos de ms-contenidos
 * (GET /contenidos/public/inicio) con estados de carga, error y vacio.
 */

@Composable
fun ProgramasScreen(onIrA: (Destino) -> Unit, vm: ContenidosViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()
    PantallaBase(
        titulo = "Programas",
        introduccion = "Estas son las áreas de trabajo con las que CORPALIV busca generar " +
                "inclusión social y laboral."
    ) {
        EstadoContenido(
            cargando = estado.cargando,
            error = estado.error,
            vacio = !estado.cargando && estado.error == null && estado.programas.isEmpty(),
            mensajeVacio = "Aún no hay programas publicados. Vuelve pronto para conocer nuestras iniciativas.",
            onReintentar = vm::cargar
        )
        estado.programas.forEach { programa ->
            TarjetaContenido(
                icono = Icons.Default.School,
                titulo = programa.nombre ?: "Programa",
                texto = programa.resumen ?: programa.descripcion.orEmpty(),
                etiqueta = programa.categoria?.nombre
            )
        }

        if (estado.indicadores.isNotEmpty()) {
            Subtitulo("Impacto en cifras")
            estado.indicadores.forEach { indicador ->
                val valor = listOfNotNull(indicador.valor, indicador.unidad).joinToString(" ").trim()
                TarjetaContenido(
                    icono = Icons.Default.Star,
                    titulo = "${indicador.nombre ?: "Indicador"}: $valor",
                    texto = indicador.descripcion ?: listOfNotNull(indicador.periodo, indicador.fuente)
                        .joinToString(" · "),
                    etiqueta = indicador.periodo
                )
            }
        }

        BotonPrincipal("Quiero colaborar") { onIrA(Destino.Colaborar) }
    }
}

@Composable
fun ProductosScreen(onIrA: (Destino) -> Unit, vm: ContenidosViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()
    PantallaBase(
        titulo = "Productos y servicios",
        introduccion = "Explora la oferta de productos, servicios e iniciativas con impacto " +
                "social de Alba Lab."
    ) {
        EstadoContenido(
            cargando = estado.cargando,
            error = estado.error,
            vacio = !estado.cargando && estado.error == null && estado.productos.isEmpty(),
            mensajeVacio = "Aún no hay productos o servicios publicados.",
            onReintentar = vm::cargar
        )
        estado.productos.forEach { producto ->
            val etiqueta = listOfNotNull(
                producto.categoria?.nombre,
                producto.modalidadConsulta,
                if (producto.disponible == false) "No disponible" else null
            ).joinToString(" · ").ifBlank { null }
            TarjetaContenido(
                icono = Icons.Default.Storefront,
                titulo = producto.nombre ?: "Producto",
                texto = producto.descripcion.orEmpty(),
                etiqueta = etiqueta,
                textoBoton = "Solicitar información"
            ) { onIrA(Destino.Contacto) }
        }
    }
}

@Composable
fun HistoriasScreen(onIrA: (Destino) -> Unit, vm: ContenidosViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()
    PantallaBase(
        titulo = "Historias de impacto",
        introduccion = "Historias de participación e inclusión publicadas por CORPALIV, siempre con " +
                "autorización y cuidando la privacidad de las personas."
    ) {
        EstadoContenido(
            cargando = estado.cargando,
            error = estado.error,
            vacio = !estado.cargando && estado.error == null && estado.historias.isEmpty(),
            mensajeVacio = "Aún no hay historias publicadas.",
            onReintentar = vm::cargar
        )
        estado.historias.forEach { historia ->
            TarjetaContenido(
                icono = Icons.Default.Groups,
                titulo = historia.titulo ?: "Historia de impacto",
                texto = historia.resumen ?: historia.contenido.orEmpty(),
                etiqueta = if (historia.anonimizada == true) "Anónima" else null
            )
        }
        BotonPrincipal("Quiero colaborar") { onIrA(Destino.Colaborar) }
    }
}

@Composable
private fun EstadoContenido(
    cargando: Boolean,
    error: String?,
    vacio: Boolean,
    mensajeVacio: String,
    onReintentar: () -> Unit
) {
    when {
        cargando -> Card(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularProgressIndicator(
                    color = VerdePrincipal,
                    modifier = Modifier.size(26.dp),
                    strokeWidth = 3.dp
                )
                Text("Cargando contenido…", fontSize = 15.sp, color = TextoSecundario)
            }
        }

        error != null -> Card(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFB00020))
                    Text(
                        "No se pudo cargar el contenido",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextoPrincipal
                    )
                }
                Text(error, fontSize = 14.sp, color = TextoSecundario)
                OutlinedButton(onClick = onReintentar, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("  Reintentar", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        vacio -> TarjetaContenido(
            icono = Icons.Default.Favorite,
            titulo = "Sin contenido por ahora",
            texto = mensajeVacio
        )
    }
}
