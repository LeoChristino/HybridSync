package com.hybridsync.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hybridsync.model.Lotacao
import com.hybridsync.model.MesaNoDia
import com.hybridsync.model.Resultado
import com.hybridsync.model.SituacaoMesa
import kotlinx.coroutines.launch
import java.time.LocalDate

private class DadosPlanta(val mesas: List<MesaNoDia>, val lotacao: Lotacao)

private class EstiloMesa(
    val fundo: Color,
    val borda: Color,
    val cor: Color,
    val estado: String,
    val detalhe: String?,
)

@Composable
fun TelaMapa(app: AppState, nav: Navegador, data: LocalDate, dataOrigem: LocalDate?) {
    val usuario = app.usuario ?: return
    val cpf = usuario.cpf
    val escopo = rememberCoroutineScope()

    var dados by remember { mutableStateOf<DadosPlanta?>(null) }
    var versao by remember { mutableIntStateOf(0) }
    var pendente by remember { mutableStateOf<MesaNoDia?>(null) }
    var aviso by remember { mutableStateOf<Pair<String, String>?>(null) }
    var salvando by remember { mutableStateOf(false) }

    LaunchedEffect(versao, data) {
        dados = DadosPlanta(app.reservas.mapa(cpf, data), app.reservas.lotacao(data))
    }

    val alterando = dataOrigem != null
    val d = dados
    val bloqueado = d != null && d.lotacao.lotado && !(alterando && dataOrigem == data)
    val escolhida = pendente

    TelaDetalhe(
        titulo = "Escolha sua mesa",
        subtitulo = dataPorExtenso(data),
        onVoltar = { nav.voltar() },
        rodape = {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column {
                    Text("Mesa escolhida", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Cores.TextoSuave)
                    Text(
                        escolhida?.numero ?: "—",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Cores.Texto,
                    )
                }
                BotaoPrimario(
                    texto = "Confirmar reserva",
                    onClick = {
                        val mesa = escolhida ?: return@BotaoPrimario
                        salvando = true
                        escopo.launch {
                            val r = if (dataOrigem == null) {
                                app.reservas.reservar(cpf, data, mesa.numero)
                            } else {
                                app.reservas.alterar(cpf, dataOrigem, data, mesa.numero)
                            }
                            salvando = false
                            when (r) {
                                Resultado.Ok -> {
                                    nav.voltarAoCalendario()
                                    nav.ir(Tela.Confirmada(data, mesa.numero, alterada = dataOrigem != null))
                                }
                                is Resultado.Erro -> {
                                    pendente = null
                                    aviso = (
                                        if (alterando) "Não foi possível alterar" else "Não foi possível reservar"
                                        ) to r.mensagem
                                    versao++
                                }
                            }
                        }
                    },
                    habilitado = escolhida != null && d != null && !salvando,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        if (d == null) {
            CircularProgressIndicator()
        } else {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Toque em uma mesa livre", fontSize = 14.sp, color = Cores.TextoMedio)
                Text(
                    "${d.lotacao.reservas} de ${d.lotacao.capacidade} ocupadas",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Cores.Primaria,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Cores.PrimariaSuave)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            if (bloqueado && d.mesas.none { it.situacao == SituacaoMesa.MINHA }) {
                Text(
                    "Não há mesas disponíveis neste dia. Capacidade máxima atingida.",
                    color = Cores.VermelhoEscuro,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Cores.VermelhoClaro)
                        .border(BorderStroke(1.dp, Cores.VermelhoBorda), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                )
            }

            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Cores.Cartao)
                    .border(BorderStroke(1.dp, Cores.Borda), RoundedCornerShape(24.dp))
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) {
                        Box(
                            Modifier.size(width = 84.dp, height = 8.dp).clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFCFE0F3)),
                        )
                    }
                }

                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Cores.Fundo).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    d.mesas.groupBy { it.posicaoY }.toSortedMap().values.forEach { linha ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            linha.sortedBy { it.posicaoX }.forEach { mesa ->
                                val selecionada = mesa.situacao == SituacaoMesa.LIVRE && escolhida?.numero == mesa.numero
                                val estilo = when {
                                    selecionada -> EstiloMesa(Cores.Primaria, Cores.Primaria, Color.White, "Sua escolha", null)
                                    mesa.situacao == SituacaoMesa.LIVRE && bloqueado ->
                                        EstiloMesa(Color(0xFFF1F0F7), Cores.Desabilitado, Cores.TextoSuave, "Bloqueada", null)
                                    mesa.situacao == SituacaoMesa.LIVRE ->
                                        EstiloMesa(Cores.VerdeClaro, Cores.Verde, Cores.VerdeEscuro, "Livre", null)
                                    mesa.situacao == SituacaoMesa.OCUPADA ->
                                        EstiloMesa(
                                            Cores.VermelhoClaro,
                                            Cores.VermelhoBorda,
                                            Cores.VermelhoEscuro,
                                            "Ocupada",
                                            mesa.ocupante?.trim()?.split(" ")?.firstOrNull(),
                                        )
                                    mesa.situacao == SituacaoMesa.MINHA ->
                                        EstiloMesa(Cores.PrimariaSuave, Cores.Primaria, Cores.Primaria, "Sua mesa", null)
                                    else -> EstiloMesa(Color(0xFFF1F0F7), Cores.Desabilitado, Cores.TextoSuave, "Inativa", null)
                                }
                                CartaoMesa(
                                    mesa = mesa,
                                    estilo = estilo,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        when (mesa.situacao) {
                                            SituacaoMesa.LIVRE -> {
                                                if (bloqueado) {
                                                    aviso = "Capacidade máxima atingida" to
                                                        "Não é possível reservar a Mesa ${mesa.numero} neste dia."
                                                } else {
                                                    pendente = mesa
                                                }
                                            }
                                            SituacaoMesa.OCUPADA -> {
                                                aviso = "Mesa ocupada" to
                                                    "A mesa ${mesa.numero} já foi reservada por ${mesa.ocupante ?: "outra pessoa"} neste dia."
                                            }
                                            else -> Unit
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

                Row(
                    Modifier.clip(RoundedCornerShape(50))
                        .border(BorderStroke(1.5.dp, Color(0xFFC9C6E0)), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Outlined.ArrowUpward,
                        contentDescription = null,
                        tint = Cores.TextoSuave,
                        modifier = Modifier.size(14.dp),
                    )
                    Text("Entrada", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Cores.TextoSuave)
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                LegendaMapa("Livre", Cores.VerdeClaro, Cores.Verde)
                LegendaMapa("Ocupada", Cores.VermelhoClaro, Cores.Vermelho)
                LegendaMapa("Sua escolha", Cores.Primaria, Cores.Primaria)
            }
        }

        aviso?.let { (titulo, texto) ->
            DialogoMensagem(titulo = titulo, mensagem = texto, onOk = { aviso = null })
        }
    }
}

@Composable
private fun CartaoMesa(mesa: MesaNoDia, estilo: EstiloMesa, modifier: Modifier, onClick: () -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Column(
        modifier
            .height(94.dp)
            .clip(forma)
            .background(estilo.fundo)
            .border(BorderStroke(1.5.dp, estilo.borda), forma)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Mesa ${mesa.numero}, ${estilo.estado.lowercase()}" }
            .padding(4.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(mesa.numero, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = estilo.cor)
        Text(estilo.estado, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = estilo.cor)
        val detalhe = estilo.detalhe
        if (detalhe != null) {
            Text(detalhe, fontSize = 12.sp, color = estilo.cor)
        }
    }
}

@Composable
private fun LegendaMapa(texto: String, fundo: Color, borda: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier.size(14.dp).clip(RoundedCornerShape(5.dp)).background(fundo)
                .border(BorderStroke(1.5.dp, borda), RoundedCornerShape(5.dp)),
        )
        Text(texto, fontSize = 12.sp, color = Cores.TextoMedio)
    }
}
