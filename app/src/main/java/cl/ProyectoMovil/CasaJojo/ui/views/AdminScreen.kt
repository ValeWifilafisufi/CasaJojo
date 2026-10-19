package cl.ProyectoMovil.CasaJojo.ui.views

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.ProyectoMovil.CasaJojo.data.room.PedidoEntity
import cl.ProyectoMovil.CasaJojo.data.room.PlatoEntity
import cl.ProyectoMovil.CasaJojo.model.TipoProducto
import cl.ProyectoMovil.CasaJojo.ui.components.ImagenProducto
import cl.ProyectoMovil.CasaJojo.utils.guardarFotoDePlato
import cl.ProyectoMovil.CasaJojo.viewmodel.AdminViewModel
import kotlinx.coroutines.launch

private val NaranjaJoJo = Color(0xFFF59E0B)
private val FondoOscuro = Color(0xFF0A0A0A)
private val FondoTarjeta = Color(0xFF1E1E1E)
private val GrisTexto = Color(0xFFAAAAAA)
private val LineaDivisora = Color(0xFF333333)

@Composable
fun AdminScreen(viewModel: AdminViewModel) {
    var tabSeleccionada by remember { mutableIntStateOf(0) }
    val pedidos by viewModel.pedidos.collectAsStateWithLifecycle()
    val platos by viewModel.platosCatalogo.collectAsStateWithLifecycle()

    var mostrarDialogo by remember { mutableStateOf(false) }
    var platoAEditar by remember { mutableStateOf<PlatoEntity?>(null) }

    if (mostrarDialogo) {
        PlatoFormDialog(
            platoInicial = platoAEditar,
            onDismiss = { mostrarDialogo = false },
            onGuardar = { platoNuevo, esNuevo ->
                viewModel.guardarPlato(platoNuevo, esNuevo)
                mostrarDialogo = false
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(FondoOscuro)) {

        // Pestañas personalizadas tipo píldora
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp)
                .clip(RoundedCornerShape(50))
                .background(FondoTarjeta),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomTab(
                titulo = "Pedidos Actuales",
                icono = { Icon(Icons.Outlined.ListAlt, contentDescription = null, modifier = Modifier.size(20.dp)) },
                seleccionado = tabSeleccionada == 0,
                modifier = Modifier.weight(1f),
                onClick = { tabSeleccionada = 0 }
            )
            CustomTab(
                titulo = "Gestión de Menú",
                icono = { Icon(Icons.Outlined.RestaurantMenu, contentDescription = null, modifier = Modifier.size(20.dp)) },
                seleccionado = tabSeleccionada == 1,
                modifier = Modifier.weight(1f),
                onClick = { tabSeleccionada = 1 }
            )
        }

        if (tabSeleccionada == 0) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(text = "EN TIEMPO REAL", color = NaranjaJoJo, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Pedidos Actuales", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)

                    // Indicador de Cocina Activa
                    Row(
                        modifier = Modifier.border(1.dp, Color(0xFF1B5E20), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Circle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(8.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cocina activa", color = Color(0xFF4CAF50), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                items(pedidos) { pedido ->
                    PedidoAdminCard(pedido, onEstadoChange = { nuevoEstado -> viewModel.cambiarEstado(pedido, nuevoEstado) })
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    items(platos) { plato ->
                        PlatoAdminCard(
                            plato = plato,
                            onEditar = {
                                platoAEditar = plato
                                mostrarDialogo = true
                            },
                            onEliminar = { viewModel.eliminarPlato(plato) },
                            onCambiarDisponible = { disponible ->
                                viewModel.guardarPlato(plato.copy(estaDisponible = disponible), false)
                            }
                        )
                    }
                }
                FloatingActionButton(
                    onClick = {
                        platoAEditar = null
                        mostrarDialogo = true
                    },
                    containerColor = NaranjaJoJo,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
                ) {
                    Text("+ Agregar Plato", modifier = Modifier.padding(horizontal = 16.dp), color = FondoOscuro, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CustomTab(titulo: String, icono: @Composable () -> Unit, seleccionado: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .background(if (seleccionado) NaranjaJoJo else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            CompositionLocalProvider(LocalContentColor provides if (seleccionado) FondoOscuro else GrisTexto) {
                icono()
                Spacer(modifier = Modifier.width(8.dp))
                Text(titulo, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// Cómo ve el admin cada tipo de plato que trae un pedido (texto y color de la etiqueta).
// Para cambiar los nombres que se muestran, edita solo este bloque.
private fun TipoProducto.categoriaPedido(): Pair<String, Color> = when (this) {
    TipoProducto.DEL_DIA, TipoProducto.VEGETARIANO -> "Menú del día" to Color(0xFFF59E0B)
    TipoProducto.FIJO -> "Arma tu menú (fijo)" to Color(0xFF81C784)
}

@Composable
private fun EtiquetaCategoria(texto: String, color: Color) {
    Text(
        text = texto,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}


@Composable
fun PedidoAdminCard(pedido: PedidoEntity, onEstadoChange: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Pedido ", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("#${pedido.id.toString().padStart(3, '0')}", style = MaterialTheme.typography.titleLarge, color = NaranjaJoJo, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.border(1.dp, LineaDivisora, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = NaranjaJoJo, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retiro ${pedido.horaRetiro}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(pedido.nombreCliente, style = MaterialTheme.typography.bodyMedium, color = GrisTexto)

            // Qué pidió el cliente: menú del día o menú fijo (arma tu menú).
            val categorias = pedido.tipos.map { it.categoriaPedido() }.distinct()
            if (categorias.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categorias.forEach { (texto, color) -> EtiquetaCategoria(texto, color) }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = LineaDivisora)
            Spacer(modifier = Modifier.height(16.dp))

            Text(pedido.descripcionItems, color = Color.LightGray, lineHeight = 22.sp)

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = LineaDivisora)
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("TOTAL DEL PEDIDO", color = GrisTexto, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("$${pedido.total}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Botones de estado: 2 filas de 2 para que los textos quepan en pantallas angostas
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    BotonEstado("Pendiente", pedido.estado, Color(0xFFEF5350), Color(0xFF4A1A1A), Modifier.weight(1f)) { onEstadoChange("Pendiente") }
                    BotonEstado("En preparación", pedido.estado, NaranjaJoJo, Color(0xFF4A340A), Modifier.weight(1f)) { onEstadoChange("En preparación") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    BotonEstado("Listo para retiro", pedido.estado, Color(0xFF81C784), Color(0xFF1B3B22), Modifier.weight(1f)) { onEstadoChange("Listo para retiro") }
                    BotonEstado("Entregado", pedido.estado, Color(0xFF64B5F6), Color(0xFF12304A), Modifier.weight(1f)) { onEstadoChange("Entregado") }
                }
            }
        }
    }
}

@Composable
fun BotonEstado(texto: String, estadoActual: String, colorActivoText: Color, colorActivoBg: Color, modifier: Modifier, onClick: () -> Unit) {
    val seleccionado = estadoActual == texto
    val bgColor = if (seleccionado) colorActivoBg else FondoOscuro
    val contentColor = if (seleccionado) colorActivoText else GrisTexto
    val borderColor = if (seleccionado) colorActivoBg else LineaDivisora

    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(texto, color = contentColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun PlatoAdminCard(
    plato: PlatoEntity,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onCambiarDisponible: (Boolean) -> Unit
) {
    val textoTipo = if (plato.tipo == TipoProducto.FIJO) "Plato" else "Menú preparado"

    Card(
        colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            ImagenProducto(
                imagen = plato.imagen,
                contentDescription = plato.nombre,
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(plato.nombre, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("$textoTipo · ${plato.descripcion}", maxLines = 1, style = MaterialTheme.typography.bodySmall, color = GrisTexto)
                Spacer(modifier = Modifier.height(4.dp))
                Text("$${plato.precio}", style = MaterialTheme.typography.bodyMedium, color = NaranjaJoJo)
                // Interruptor "disponible hoy": los clientes solo ven los platos disponibles.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = plato.estaDisponible,
                        onCheckedChange = onCambiarDisponible,
                        colors = SwitchDefaults.colors(checkedTrackColor = NaranjaJoJo, checkedThumbColor = FondoOscuro)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (plato.estaDisponible) "Disponible hoy" else "No disponible", color = GrisTexto, fontSize = 12.sp)
                }
            }
            Row {
                IconButton(onClick = onEditar) { Icon(Icons.Default.Edit, contentDescription = "Editar", tint = GrisTexto) }
                IconButton(onClick = onEliminar) { Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFEF5350)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlatoFormDialog(
    platoInicial: PlatoEntity?,
    onDismiss: () -> Unit,
    onGuardar: (PlatoEntity, Boolean) -> Unit
) {
    val esNuevo = platoInicial == null
    var nombre by remember { mutableStateOf(platoInicial?.nombre ?: "") }
    var descripcion by remember { mutableStateOf(platoInicial?.descripcion ?: "") }
    var precioStr by remember { mutableStateOf(platoInicial?.precio?.toString() ?: "") }

    var tipoSeleccionado by remember { mutableStateOf(if (platoInicial?.tipo == TipoProducto.FIJO) "Plato" else "Menú Preparado") }
    var expandirDropdown by remember { mutableStateOf(false) }

    // Recurso nativo: la galería. El selector de fotos del sistema no pide permisos: el
    // usuario elige una imagen y la app solo recibe esa. Se copia a la carpeta privada de la app.
    var imagen by remember { mutableStateOf(platoInicial?.imagen) }
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    val selectorFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            alcance.launch { guardarFotoDePlato(contexto, uri)?.let { imagen = it } }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = FondoTarjeta,
            modifier = Modifier.fillMaxWidth()
        ) {
            // verticalScroll: con la foto el formulario es más alto; así el botón de guardar
            // siempre se alcanza (pantallas bajas o teclado abierto).
            Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("GESTIÓN DE MENÚ", color = NaranjaJoJo, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(if (esNuevo) "Agregar Plato" else "Editar elemento", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp).background(FondoOscuro, RoundedCornerShape(50))) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = GrisTexto, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre", color = GrisTexto) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NaranjaJoJo, unfocusedBorderColor = LineaDivisora, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción", color = GrisTexto) },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NaranjaJoJo, unfocusedBorderColor = LineaDivisora, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = precioStr,
                        onValueChange = { if (it.all { char -> char.isDigit() }) precioStr = it },
                        label = { Text("Precio (CLP)", color = GrisTexto) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NaranjaJoJo, unfocusedBorderColor = LineaDivisora, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.weight(0.4f)
                    )

                    ExposedDropdownMenuBox(
                        expanded = expandirDropdown,
                        onExpandedChange = { expandirDropdown = !expandirDropdown },
                        modifier = Modifier.weight(0.6f)
                    ) {
                        OutlinedTextField(
                            value = tipoSeleccionado,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true, // Evita que se formen dos líneas
                            label = { Text("Tipo", color = GrisTexto) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirDropdown) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NaranjaJoJo, unfocusedBorderColor = LineaDivisora, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandirDropdown,
                            onDismissRequest = { expandirDropdown = false },
                            modifier = Modifier.background(FondoTarjeta)
                        ) {
                            listOf("Plato", "Menú Preparado").forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion, color = Color.White) },
                                    onClick = {
                                        tipoSeleccionado = opcion
                                        expandirDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Foto del plato: vista previa + botón que abre la galería
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ImagenProducto(
                        imagen = imagen,
                        contentDescription = "Foto del plato",
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
                    )
                    OutlinedButton(
                        onClick = {
                            selectorFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        border = androidx.compose.foundation.BorderStroke(1.dp, LineaDivisora),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (imagen == null) "Elegir foto" else "Cambiar foto")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LineaDivisora),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text("Cancelar", textAlign = TextAlign.Center)
                    }
                    Button(
                        onClick = {
                            val tipoFinal = if (tipoSeleccionado == "Plato") TipoProducto.FIJO else TipoProducto.DEL_DIA
                            val precioFinal = precioStr.toIntOrNull() ?: 0

                            val platoAGuardar = platoInicial?.copy(
                                nombre = nombre, descripcion = descripcion, precio = precioFinal, tipo = tipoFinal, imagen = imagen
                            ) ?: PlatoEntity(
                                nombre = nombre, descripcion = descripcion, precio = precioFinal, tipo = tipoFinal, imagen = imagen
                            )
                            onGuardar(platoAGuardar, esNuevo)
                        },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NaranjaJoJo, contentColor = FondoOscuro)
                    ) {
                        Text(
                            if (esNuevo) "Agregar al menú" else "Guardar cambios",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}