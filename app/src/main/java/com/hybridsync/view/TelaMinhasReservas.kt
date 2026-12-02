package com.hybridsync.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hybridsync.model.MinhaReserva
import com.hybridsync.model.Resultado
import kotlinx.coroutines.launch

@Composable
fun TelaMinhasReservas(app: AppState, nav: Navegador) {
    val usuario = app.usuario ?: return
    val cpf = usuario.cpf
    val escopo = rememberCoroutineScope()

    var lista by remember { mutableStateOf<List<MinhaReserva>?>(null) }
    var versao by remember { mutableIntStateOf(0) }
    var paraCancelar by remember { mutableStateOf<MinhaReserva?>(null) }
    var paraAlterar by remember { mutableStateOf<MinhaReserva?>(null) }
    var escolhendoData by remember { mutableStateOf<MinhaReserva?>(null) }
    var aviso by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(versao, cpf) {
        lista = app.reservas.minhasReservas(cpf)
    }

    TelaAbas(aba = Aba.RESERVAS, nav = nav) {
        val reservas = lista

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Minhas reservas", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Cores.Texto)
            val contagem = when {
                reservas == null -> ""
                reservas.isEmpty() -> "Nenhuma reserva ativa"
                reservas.size == 1 -> "1 reserva ativa"
                else -> "${reservas.size} reservas ativas"
            }
            Text(contagem, fontSize = 14.sp, color = Cores.TextoSuave)
        }

        if (reservas == null) {
            CircularProgressIndicator()
        } else if (reservas.isEmpty()) {
            Text("Você não tem reservas ativas.", color = Cores.TextoMedio)
            BotaoPrimario("Ir para o calendário", onClick = { nav.voltarAoCalendario() })
        } else {
            reservas.forEach { r ->
                Cartao(espacamento = 16) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(
                            Modifier.size(width = 68.dp, height = 92.dp).clip(RoundedCornerShape(18.dp))
                                .background(Cores.PrimariaSuave),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                listOf("SEG", "TER", "QUA", "QUI", "SEX", "SÁB", "DOM")[r.data.dayOfWeek.value - 1],
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Cores.Primaria,
                            )
                            Text(
                                "%02d".format(r.data.dayOfMonth),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Cores.Primaria,
                            )
                            Text(
                                listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")[r.data.monthValue - 1],
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Cores.Primaria,
                            )
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Mesa ${r.numeroMesa}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Cores.Texto,
                            )
                            Text(r.nomeEscritorio, fontSize = 14.sp, color = Cores.TextoSuave)
                            Selo("Ativa")
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BotaoSecundario("Alterar", onClick = { paraAlterar = r }, modifier = Modifier.weight(1f))
                        BotaoPerigo("Cancelar", onClick = { paraCancelar = r }, modifier = Modifier.weight(1f))
                    }
                }
            }
            Text(
                "Você pode ter uma mesa por dia. Para mudar a data ou a mesa, toque em Alterar.",
                fontSize = 13.sp,
                color = Cores.TextoSuave,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            )
        }

        paraCancelar?.let { r ->
            DialogoConfirmacao(
                titulo = "Cancelar reserva",
                mensagem = "Cancelar a Mesa ${r.numeroMesa} no dia ${diaMes(r.data)}?",
                textoConfirmar = "Cancelar Reserva",
                perigo = true,
                onConfirmar = {
                    paraCancelar = null
                    escopo.launch {
                        when (val res = app.reservas.cancelar(cpf, r.data)) {
                            Resultado.Ok -> aviso = "Reserva cancelada" to
                                "A Mesa ${r.numeroMesa} do dia ${diaMes(r.data)} foi cancelada."
                            is Resultado.Erro -> aviso = "Não foi possível cancelar" to res.mensagem
                        }
                        versao++
                    }
                },
                onCancelar = { paraCancelar = null },
            )
        }

        paraAlterar?.let { r ->
            AlertDialog(
                onDismissRequest = { paraAlterar = null },
                title = { Text("Alterar reserva") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BotaoPrimario(
                            "Mudar a mesa",
                            onClick = {
                                paraAlterar = null
                                nav.ir(Tela.Mapa(r.data, dataOrigem = r.data))
                            },
                        )
                        BotaoSecundario(
                            "Mudar a data",
                            onClick = {
                                paraAlterar = null
                                escolhendoData = r
                            },
                        )
                    }
                },
                confirmButton = { TextButton(onClick = { paraAlterar = null }) { Text("Fechar") } },
            )
        }

        escolhendoData?.let { r ->
            AlertDialog(
                onDismissRequest = { escolhendoData = null },
                title = { Text("Mudar a data") },
                text = {
                    Column(
                        Modifier
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        proximosDiasUteis(15).filter { it != r.data }.forEach { novaData ->
                            TextButton(
                                onClick = {
                                    escolhendoData = null
                                    nav.ir(Tela.Mapa(novaData, dataOrigem = r.data))
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(dataPorExtenso(novaData))
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { escolhendoData = null }) { Text("Cancelar") } },
            )
        }

        aviso?.let { (titulo, texto) ->
            DialogoMensagem(titulo = titulo, mensagem = texto, onOk = { aviso = null })
        }
    }
}
