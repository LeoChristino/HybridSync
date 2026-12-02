package com.hybridsync.view

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.math.absoluteValue

enum class Aba { CALENDARIO, RESERVAS, EQUIPE, PERFIL }

@Composable
fun BarraStatus(iconesClaros: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val janela = (view.context as Activity).window
            WindowCompat.getInsetsController(janela, view).isAppearanceLightStatusBars = !iconesClaros
        }
    }
}

@Composable
fun TelaAbas(
    aba: Aba,
    nav: Navegador,
    rolavel: Boolean = true,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    BarraStatus(iconesClaros = false)
    Column(Modifier.fillMaxSize().background(Cores.Fundo)) {
        Box(
            Modifier.weight(1f).fillMaxWidth().statusBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val base = Modifier.widthIn(max = 600.dp).fillMaxSize()
            Column(
                modifier = (if (rolavel) base.verticalScroll(rememberScrollState()) else base)
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = conteudo,
            )
        }
        BarraAbas(aba, nav)
    }
}

@Composable
fun TelaDetalhe(
    titulo: String,
    onVoltar: () -> Unit,
    subtitulo: String? = null,
    rolavel: Boolean = true,
    rodape: (@Composable () -> Unit)? = null,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    BarraStatus(iconesClaros = false)
    Column(Modifier.fillMaxSize().background(Cores.Fundo)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BotaoIcone("Voltar", Icons.Outlined.ChevronLeft, onVoltar)
            Column(Modifier.weight(1f)) {
                Text(titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Cores.Texto)
                if (subtitulo != null) Text(subtitulo, fontSize = 13.sp, color = Cores.TextoSuave)
            }
        }
        Box(
            Modifier.weight(1f).fillMaxWidth().imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val base = Modifier.widthIn(max = 600.dp).fillMaxSize()
            Column(
                modifier = (if (rolavel) base.verticalScroll(rememberScrollState()) else base)
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = conteudo,
            )
        }
        if (rodape != null) {
            Box(
                Modifier.fillMaxWidth().background(Cores.Cartao).border(BorderStroke(1.dp, Cores.Borda))
                    .navigationBarsPadding().padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.widthIn(max = 600.dp)) { rodape() }
            }
        } else {
            Box(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun BarraAbas(atual: Aba, nav: Navegador) {
    Row(
        Modifier.fillMaxWidth().background(Cores.Cartao).border(BorderStroke(1.dp, Cores.Borda))
            .navigationBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        ItemAba("Calendário", Icons.Outlined.CalendarMonth, atual == Aba.CALENDARIO, Modifier.weight(1f)) {
            nav.irAba(Tela.Calendario)
        }
        ItemAba("Reservas", Icons.Outlined.BookmarkBorder, atual == Aba.RESERVAS, Modifier.weight(1f)) {
            nav.irAba(Tela.MinhasReservas)
        }
        ItemAba("Equipe", Icons.Outlined.Groups, atual == Aba.EQUIPE, Modifier.weight(1f)) {
            nav.irAba(Tela.Equipe(LocalDate.now()))
        }
        ItemAba("Perfil", Icons.Outlined.Person, atual == Aba.PERFIL, Modifier.weight(1f)) {
            nav.irAba(Tela.Perfil)
        }
    }
}

@Composable
private fun ItemAba(texto: String, icone: ImageVector, selecionada: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.heightIn(min = 56.dp).selectable(selected = selecionada, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(width = 56.dp, height = 30.dp).clip(RoundedCornerShape(15.dp))
                .background(if (selecionada) Cores.PrimariaSuave else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icone, contentDescription = null, tint = if (selecionada) Cores.Primaria else Cores.TextoSuave, modifier = Modifier.size(22.dp))
        }
        Text(
            texto,
            fontSize = 12.sp,
            fontWeight = if (selecionada) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selecionada) Cores.Primaria else Cores.TextoSuave,
        )
    }
}

@Composable
fun BotaoPrimario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    icone: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Cores.Primaria,
            contentColor = Color.White,
            disabledContainerColor = Cores.BordaCampo,
            disabledContentColor = Cores.TextoSuave,
        ),
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
    ) {
        if (icone != null) {
            Icon(icone, contentDescription = null, modifier = Modifier.size(20.dp))
            Box(Modifier.size(10.dp))
        }
        Text(texto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BotaoSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    icone: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, if (habilitado) Cores.Primaria else Cores.BordaCampo),
        colors = ButtonDefaults.buttonColors(
            containerColor = Cores.Cartao,
            contentColor = Cores.Primaria,
            disabledContainerColor = Cores.Cartao,
            disabledContentColor = Cores.Desabilitado,
        ),
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
    ) {
        if (icone != null) {
            Icon(icone, contentDescription = null, modifier = Modifier.size(20.dp))
            Box(Modifier.size(10.dp))
        }
        Text(texto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BotaoPerigo(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, icone: ImageVector? = null) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, Cores.VermelhoBorda),
        colors = ButtonDefaults.buttonColors(containerColor = Cores.Cartao, contentColor = Cores.Vermelho),
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
    ) {
        if (icone != null) {
            Icon(icone, contentDescription = null, modifier = Modifier.size(20.dp))
            Box(Modifier.size(10.dp))
        }
        Text(texto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BotaoIcone(descricao: String, icone: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Cores.Cartao)
            .border(BorderStroke(1.dp, Cores.Borda), RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = descricao },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icone, contentDescription = null, tint = Cores.Primaria, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun Cartao(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    espacamento: Int = 8,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    val forma = RoundedCornerShape(24.dp)
    Column(
        modifier.fillMaxWidth().clip(forma).background(Cores.Cartao)
            .border(BorderStroke(1.dp, Cores.Borda), forma)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(espacamento.dp),
        content = conteudo,
    )
}

@Composable
fun CartaoDestaque(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Cores.Primaria).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = conteudo,
    )
}

private val coresAvatar = listOf(Cores.Primaria, Cores.PrimariaMedia, Cores.PrimariaEscura, Color(0xFF5A559B))

@Composable
fun Avatar(nome: String, tamanho: Int = 40, fundo: Color? = null, textoCor: Color = Color.White) {
    val partes = nome.trim().split(" ").filter { it.isNotEmpty() }
    val iniciais = when {
        partes.isEmpty() -> "?"
        partes.size == 1 -> partes[0].take(1)
        else -> partes.first().take(1) + partes.last().take(1)
    }.uppercase()
    val cor = fundo ?: coresAvatar[nome.hashCode().absoluteValue % coresAvatar.size]
    Box(Modifier.size(tamanho.dp).background(cor, CircleShape), contentAlignment = Alignment.Center) {
        Text(iniciais, color = textoCor, fontWeight = FontWeight.Bold, fontSize = (tamanho * 0.36f).sp)
    }
}

@Composable
fun Selo(texto: String, cor: Color = Cores.VerdeEscuro, fundo: Color = Cores.VerdeClaro) {
    Text(
        texto,
        color = cor,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.background(fundo, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 5.dp),
    )
}

@Composable
fun ChipFiltro(texto: String, selecionado: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(50)
    Box(
        Modifier.heightIn(min = 40.dp).clip(forma)
            .background(if (selecionado) Cores.Primaria else Cores.Cartao)
            .border(BorderStroke(1.5.dp, if (selecionado) Cores.Primaria else Cores.BordaCampo), forma)
            .selectable(selected = selecionado, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            texto,
            fontSize = 14.sp,
            fontWeight = if (selecionado) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selecionado) Color.White else Cores.TextoMedio,
        )
    }
}

@Composable
fun SeletorSegmentado(opcoes: List<String>, selecionado: Int, onSelecionar: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Cores.Segmento).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        opcoes.forEachIndexed { i, texto ->
            val ativo = i == selecionado
            Box(
                Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (ativo) Cores.Cartao else Color.Transparent)
                    .selectable(selected = ativo, role = Role.Tab, onClick = { onSelecionar(i) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    texto,
                    fontSize = 15.sp,
                    fontWeight = if (ativo) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (ativo) Cores.Primaria else Cores.TextoMedio,
                )
            }
        }
    }
}

@Composable
fun BarraProgresso(
    fracao: Float,
    modifier: Modifier = Modifier,
    cor: Color = Cores.Primaria,
    fundo: Color = Cores.PrimariaSuave,
) {
    Box(modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(fundo)) {
        Box(Modifier.fillMaxWidth(fracao.coerceIn(0f, 1f)).height(8.dp).clip(RoundedCornerShape(4.dp)).background(cor))
    }
}

@Composable
fun LinhaMenu(texto: String, icone: ImageVector, onClick: () -> Unit, divisor: Boolean = true) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Cores.PrimariaSuave),
                contentAlignment = Alignment.Center,
            ) { Icon(icone, contentDescription = null, tint = Cores.Primaria, modifier = Modifier.size(20.dp)) }
            Text(texto, Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Cores.Texto)
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Cores.TextoSuave, modifier = Modifier.size(22.dp))
        }
        if (divisor) Box(Modifier.fillMaxWidth().padding(start = 70.dp).height(1.dp).background(Cores.Divisor))
    }
}

@Composable
fun CampoTexto(
    rotulo: String,
    valor: String,
    onMudar: (String) -> Unit,
    senha: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onMudar,
        label = { Text(rotulo) },
        singleLine = true,
        visualTransformation = if (senha) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (senha) KeyboardType.Password else teclado),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Cores.Primaria,
            unfocusedBorderColor = Cores.BordaCampo,
            focusedLabelColor = Cores.Primaria,
            unfocusedLabelColor = Cores.TextoSuave,
            focusedContainerColor = Cores.Cartao,
            unfocusedContainerColor = Cores.Cartao,
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
    )
}

@Composable
fun DialogoMensagem(titulo: String, mensagem: String, onOk: () -> Unit) {
    AlertDialog(
        onDismissRequest = onOk,
        shape = RoundedCornerShape(24.dp),
        containerColor = Cores.Cartao,
        title = { Text(titulo, fontWeight = FontWeight.Bold) },
        text = { Text(mensagem, color = Cores.TextoMedio) },
        confirmButton = { TextButton(onClick = onOk) { Text("OK", fontWeight = FontWeight.Bold) } },
    )
}

@Composable
fun DialogoConfirmacao(
    titulo: String,
    mensagem: String,
    textoConfirmar: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    perigo: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        shape = RoundedCornerShape(24.dp),
        containerColor = Cores.Cartao,
        title = { Text(titulo, fontWeight = FontWeight.Bold) },
        text = { Text(mensagem, color = Cores.TextoMedio) },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text(textoConfirmar, fontWeight = FontWeight.Bold, color = if (perigo) Cores.Vermelho else Cores.Primaria)
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Voltar") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoData(rotulo: String, data: LocalDate, onMudar: (LocalDate) -> Unit, modifier: Modifier = Modifier) {
    var aberto by remember { mutableStateOf(false) }
    val forma = RoundedCornerShape(16.dp)
    Row(
        modifier.clip(forma).background(Cores.Cartao).border(BorderStroke(1.5.dp, Cores.Borda), forma)
            .clickable(role = Role.Button) { aberto = true }.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Cores.Primaria, modifier = Modifier.size(20.dp))
        Column {
            Text(rotulo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Cores.TextoSuave)
            Text(dataCompleta(data), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Cores.Texto)
        }
    }
    if (aberto) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = data.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { aberto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let {
                        onMudar(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    aberto = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { aberto = false }) { Text("Cancelar") } },
        ) { DatePicker(state = estado) }
    }
}
