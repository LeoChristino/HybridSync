package com.hybridsync.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hybridsync.connected.ESCRITORIO_PADRAO
import com.hybridsync.model.Lotacao
import com.hybridsync.model.PessoaNoDia
import com.hybridsync.model.Resultado
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private class DadosDoDia(
    val mesa: String?,
    val presenca: Boolean,
    val lotacao: Lotacao,
    val equipe: List<PessoaNoDia>,
)

@Composable
fun TelaDia(app: AppState, nav: Navegador, data: LocalDate) {
    val usuario = app.usuario ?: return
    val cpf = usuario.cpf
    val escopo = rememberCoroutineScope()
    val passado = data.isBefore(LocalDate.now())

    var dados by remember { mutableStateOf<DadosDoDia?>(null) }
    var versao by remember { mutableIntStateOf(0) }
    var confirmarCancelarPresenca by remember { mutableStateOf(false) }
    var confirmarCancelarReserva by remember { mutableStateOf(false) }
    var dialogo by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(versao, data) {
        dados = DadosDoDia(
            mesa = app.reservas.mesaDoDia(cpf, data),
            presenca = app.presencas.presencaMarcada(cpf, data),
            lotacao = app.reservas.lotacao(data),
            equipe = app.presencas.listarPresentes(data, null, ""),
        )
    }

    TelaDetalhe(
        titulo = data.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("pt-BR")))
            .replaceFirstChar { it.uppercase() },
        onVoltar = { nav.voltar() },
        subtitulo = ESCRITORIO_PADRAO,
    ) {
        val d = dados
        if (d == null) {
            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            if (d.mesa != null) {
                CartaoReservaDia(d)
            } else {
                CartaoStatusDia(d)
            }

            if (passado) {
                Text(
                    "Data passada: apenas consulta.",
                    color = Cores.TextoSuave,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else if (d.mesa != null) {
                BotaoPrimario(
                    "Trocar mesa",
                    onClick = { nav.ir(Tela.Mapa(data, dataOrigem = data)) },
                    icone = Icons.Outlined.SwapHoriz,
                )
                BotaoPerigo(
                    "Cancelar reserva",
                    onClick = { confirmarCancelarReserva = true },
                    icone = Icons.Outlined.Close,
                )
                Text(
                    "Ao cancelar a reserva, sua presença neste dia também é removida.",
                    fontSize = 13.sp,
                    color = Cores.TextoSuave,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                BotaoPrimario(
                    "Reservar mesa na planta",
                    onClick = { nav.ir(Tela.Mapa(data)) },
                    habilitado = !d.lotacao.lotado,
                    icone = Icons.Outlined.GridView,
                )
                if (d.presenca) {
                    BotaoPerigo(
                        "Cancelar presença",
                        onClick = { confirmarCancelarPresenca = true },
                        icone = Icons.Outlined.Close,
                    )
                } else {
                    BotaoSecundario(
                        "Só marcar presença",
                        onClick = {
                            escopo.launch {
                                when (val r = app.presencas.marcarPresenca(cpf, data)) {
                                    Resultado.Ok -> versao++
                                    is Resultado.Erro -> dialogo = "Não foi possível marcar" to r.mensagem
                                }
                            }
                        },
                        icone = Icons.Outlined.Check,
                    )
                }
            }

            CartaoEquipeDia(d.equipe) { nav.ir(Tela.Equipe(data)) }

            if (confirmarCancelarPresenca) {
                DialogoConfirmacao(
                    titulo = "Cancelar presença",
                    mensagem = "Deseja cancelar sua presença em ${diaMes(data)}?",
                    textoConfirmar = "Cancelar presença",
                    onConfirmar = {
                        confirmarCancelarPresenca = false
                        escopo.launch {
                            when (val r = app.presencas.cancelarPresenca(cpf, data)) {
                                Resultado.Ok -> versao++
                                is Resultado.Erro -> dialogo = "Não foi possível cancelar" to r.mensagem
                            }
                        }
                    },
                    onCancelar = { confirmarCancelarPresenca = false },
                )
            }

            if (confirmarCancelarReserva) {
                DialogoConfirmacao(
                    titulo = "Cancelar reserva",
                    mensagem = "Cancelar a reserva da mesa ${d.mesa} em ${diaMes(data)}? " +
                        "Sua presença neste dia também será removida.",
                    textoConfirmar = "Cancelar reserva",
                    onConfirmar = {
                        confirmarCancelarReserva = false
                        escopo.launch {
                            when (val r = app.reservas.cancelar(cpf, data)) {
                                Resultado.Ok -> {
                                    dialogo = "Reserva cancelada" to "Reserva da mesa ${d.mesa} cancelada."
                                    versao++
                                }
                                is Resultado.Erro -> dialogo = "Não foi possível cancelar" to r.mensagem
                            }
                        }
                    },
                    onCancelar = { confirmarCancelarReserva = false },
                    perigo = true,
                )
            }
        }
    }

    dialogo?.let { (titulo, mensagem) ->
        DialogoMensagem(titulo, mensagem, onOk = { dialogo = null })
    }
}

@Composable
private fun CartaoStatusDia(d: DadosDoDia) {
    val lot = d.lotacao
    val fracao = if (lot.capacidade <= 0) 0f else lot.reservas.toFloat() / lot.capacidade
    Cartao(espacamento = 18) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Cores.PrimariaSuave),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Cores.Primaria, modifier = Modifier.size(24.dp))
            }
            Column {
                Text("Status do dia", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Cores.TextoSuave)
                Text(
                    if (d.presenca) "Só presença marcada" else "Sem mesa reservada",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Cores.Texto,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${lot.reservas} de ${lot.capacidade} mesas ocupadas", fontSize = 14.sp, color = Cores.TextoMedio)
                Text("${lot.percentual}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Cores.Texto)
            }
            BarraProgresso(fracao, cor = if (lot.lotado) Cores.Vermelho else Cores.Primaria)
        }
        if (lot.lotado) {
            Selo("Lotado", cor = Cores.VermelhoEscuro, fundo = Cores.VermelhoClaro)
            Text(
                "Não há mesas disponíveis neste dia. Capacidade máxima atingida.",
                color = Cores.Vermelho,
                fontSize = 14.sp,
            )
        } else {
            Selo("Ainda há ${lot.capacidade - lot.reservas} vagas")
        }
    }
}

@Composable
private fun CartaoReservaDia(d: DadosDoDia) {
    val lot = d.lotacao
    val fracao = if (lot.capacidade <= 0) 0f else lot.reservas.toFloat() / lot.capacidade
    CartaoDestaque {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Selo("Reserva confirmada")
            if (d.presenca) {
                Text("Presença marcada", fontSize = 13.sp, color = Cores.TextoSobrePrimaria)
            }
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(
                Modifier.size(84.dp).clip(RoundedCornerShape(22.dp)).background(Color.White),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("MESA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Cores.Primaria)
                Text(
                    d.mesa ?: "",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Cores.Primaria,
                )
            }
            Column(Modifier.padding(bottom = 6.dp)) {
                Text(
                    "Mesa ${d.mesa} é sua",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text("Sua reserva para este dia", fontSize = 14.sp, color = Cores.TextoSobrePrimaria)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${lot.reservas} de ${lot.capacidade} mesas ocupadas", fontSize = 13.sp, color = Cores.TextoSobrePrimaria)
                Text("${lot.percentual}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            BarraProgresso(fracao, cor = Cores.Menta, fundo = Cores.FaixaSobrePrimaria)
        }
    }
}

@Composable
private fun CartaoEquipeDia(equipe: List<PessoaNoDia>, onClick: () -> Unit) {
    Cartao(onClick = onClick, espacamento = 0) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                equipe.take(3).forEach { pessoa -> Avatar(pessoa.nome, tamanho = 34) }
            }
            Column(Modifier.weight(1f)) {
                Text("Ver equipe presencial", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Cores.Texto)
                Text(
                    if (equipe.isEmpty()) "Ninguém confirmado neste dia" else "${equipe.size} pessoas confirmadas",
                    fontSize = 13.sp,
                    color = Cores.TextoSuave,
                )
            }
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Cores.TextoSuave,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
