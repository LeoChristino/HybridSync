package com.hybridsync.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.hybridsync.controller.ehDiaUtil
import com.hybridsync.model.DiaDoMes
import com.hybridsync.model.Lotacao
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private class ResumoHoje(val mesa: String?, val lotacao: Lotacao)

private class EstiloCelula(
    val fundo: Color,
    val cor: Color,
    val peso: Int,
    val ponto: Color?,
)

@Composable
fun TelaCalendario(app: AppState, nav: Navegador) {
    val usuario = app.usuario ?: return
    val mes = app.mesVisivel
    val hoje = LocalDate.now()
    var dias by remember { mutableStateOf<List<DiaDoMes>?>(null) }
    var resumoHoje by remember { mutableStateOf<ResumoHoje?>(null) }

    LaunchedEffect(mes) {
        dias = app.presencas.calendario(usuario.cpf, mes)
        resumoHoje = ResumoHoje(
            mesa = app.reservas.mesaDoDia(usuario.cpf, hoje),
            lotacao = app.reservas.lotacao(hoje),
        )
    }

    val lista = dias?.takeIf { it.isNotEmpty() && YearMonth.from(it.first().data) == app.mesVisivel }

    TelaAbas(Aba.CALENDARIO, nav) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Avatar(usuario.nome, tamanho = 44, fundo = Cores.Primaria)
            Column(Modifier.weight(1f)) {
                Text(
                    "Olá, ${usuario.nome.trim().substringBefore(' ')}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Cores.Texto,
                )
                Text(
                    "${usuario.nomeEquipe} · $ESCRITORIO_PADRAO",
                    fontSize = 13.sp,
                    color = Cores.TextoSuave,
                )
            }
        }

        CartaoHoje(hoje, resumoHoje, nav)

        Cartao(espacamento = 6) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    nomeDoMes(mes),
                    Modifier.weight(1f).padding(start = 4.dp),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Cores.Texto,
                )
                BotaoIcone("Mês anterior", Icons.Outlined.ChevronLeft, onClick = { app.mesVisivel = mes.minusMonths(1) })
                Spacer(Modifier.width(8.dp))
                BotaoIcone("Próximo mês", Icons.Outlined.ChevronRight, onClick = { app.mesVisivel = mes.plusMonths(1) })
            }

            Row(Modifier.fillMaxWidth()) {
                listOf("Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb").forEach { nome ->
                    Text(
                        nome,
                        Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Cores.TextoSuave,
                    )
                }
            }

            if (lista == null) {
                Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val deslocamento = mes.atDay(1).dayOfWeek.value % 7
                val restante = (7 - (deslocamento + lista.size) % 7) % 7
                val celulas = mutableListOf<DiaDoMes?>()
                repeat(deslocamento) { celulas.add(null) }
                celulas.addAll(lista)
                repeat(restante) { celulas.add(null) }
                celulas.chunked(7).forEach { semana ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        semana.forEach { dia ->
                            CelulaCalendario(dia, hoje, nav, Modifier.weight(1f))
                        }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            ) {
                ItemLegendaCalendario("Reservado", Cores.Primaria)
                ItemLegendaCalendario("Presença", Cores.Verde)
                ItemLegendaCalendario("Lotado", Cores.Vermelho)
            }
        }
    }
}

@Composable
private fun CartaoHoje(hoje: LocalDate, resumo: ResumoHoje?, nav: Navegador) {
    CartaoDestaque {
        Text(
            "HOJE · ${hoje.format(DateTimeFormatter.ofPattern("EEEE", Locale.forLanguageTag("pt-BR"))).substringBefore("-").uppercase()}, ${diaMes(hoje)}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFD9D6F2),
        )
        if (resumo == null) {
            Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else {
            val lot = resumo.lotacao
            val fracao = if (lot.capacidade <= 0) 0f else lot.reservas.toFloat() / lot.capacidade
            val diaUtil = ehDiaUtil(hoje)
            Text(
                when {
                    resumo.mesa != null -> "Mesa ${resumo.mesa} reservada"
                    !diaUtil -> "Hoje não é dia útil"
                    lot.lotado -> "Escritório lotado hoje"
                    else -> "Nenhuma mesa reservada"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "${lot.reservas} de ${lot.capacidade} mesas ocupadas",
                        fontSize = 13.sp,
                        color = Cores.TextoSobrePrimaria,
                    )
                    Text(
                        "${lot.percentual}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                BarraProgresso(fracao, cor = Cores.Menta, fundo = Cores.FaixaSobrePrimaria)
            }
            val acaoDisponivel = resumo.mesa != null || (diaUtil && !lot.lotado)
            Button(
                onClick = {
                    if (resumo.mesa != null) nav.ir(Tela.Dia(hoje)) else nav.ir(Tela.Mapa(hoje))
                },
                enabled = acaoDisponivel,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Cores.Primaria,
                    disabledContainerColor = Cores.FaixaSobrePrimaria,
                    disabledContentColor = Cores.TextoSobrePrimaria,
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(
                    if (resumo.mesa != null) "Ver meu dia" else "Reservar mesa",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun CelulaCalendario(dia: DiaDoMes?, hoje: LocalDate, nav: Navegador, modifier: Modifier) {
    if (dia == null) {
        Spacer(modifier.height(46.dp))
        return
    }
    val data = dia.data
    val util = ehDiaUtil(data)
    val passado = data.isBefore(hoje)
    val ehHoje = data == hoje

    val estilo = when {
        !util -> EstiloCelula(Color.Transparent, Cores.Desabilitado, 500, null)
        ehHoje -> EstiloCelula(Cores.Primaria, Color.White, 700, null)
        dia.mesaReservada != null -> EstiloCelula(Cores.PrimariaSuave, Cores.Primaria, 700, Cores.Primaria)
        dia.presencaMarcada -> EstiloCelula(Cores.VerdeClaro, Cores.VerdeEscuro, 700, Cores.Verde)
        dia.lotado && !passado -> EstiloCelula(Cores.VermelhoClaro, Cores.VermelhoEscuro, 700, Cores.Vermelho)
        passado -> EstiloCelula(Color.Transparent, Cores.TextoSuave, 500, null)
        else -> EstiloCelula(Color.Transparent, Cores.Texto, 600, null)
    }

    Column(
        modifier
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(estilo.fundo)
            .then(if (util) Modifier.clickable { nav.ir(Tela.Dia(data)) } else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("${data.dayOfMonth}", color = estilo.cor, fontSize = 15.sp, fontWeight = FontWeight(estilo.peso))
        estilo.ponto?.let { cor ->
            Box(Modifier.size(5.dp).background(cor, CircleShape))
        }
    }
}

@Composable
private fun ItemLegendaCalendario(texto: String, cor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(8.dp).background(cor, CircleShape))
        Text(texto, fontSize = 12.sp, color = Cores.TextoSuave)
    }
}

