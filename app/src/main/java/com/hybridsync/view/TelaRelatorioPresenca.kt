package com.hybridsync.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hybridsync.model.RegistroPresenca
import java.time.LocalDate

@Composable
fun TelaRelatorioPresenca(app: AppState, nav: Navegador) {
    val usuario = app.usuario ?: return
    if (!app.administrador) {
        TelaDetalhe("Presença", onVoltar = nav::voltar) {
            Cartao { Text("Acesso restrito a administradores.") }
        }
        return
    }
    ConteudoRelatorioPresenca(app, nav)
}

@Composable
private fun ConteudoRelatorioPresenca(app: AppState, nav: Navegador) {
    val hoje = remember { LocalDate.now() }
    var equipe by remember { mutableStateOf<String?>(null) }
    var inicio by remember { mutableStateOf(hoje.minusDays(7)) }
    var fim by remember { mutableStateOf(hoje) }
    var equipes by remember { mutableStateOf<List<String>>(emptyList()) }
    var registros by remember { mutableStateOf<List<RegistroPresenca>?>(null) }

    LaunchedEffect(Unit) {
        equipes = app.colaboradores.equipes()
    }
    LaunchedEffect(equipe, inicio, fim) {
        if (!inicio.isAfter(fim)) {
            registros = app.relatorios.presencas(equipe, inicio, fim)
        }
    }

    TelaDetalhe("Presença", onVoltar = nav::voltar) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoData("De", inicio, onMudar = { inicio = it }, modifier = Modifier.weight(1f))
            CampoData("Até", fim, onMudar = { fim = it }, modifier = Modifier.weight(1f))
        }

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChipFiltro("Todas", selecionado = equipe == null) { equipe = null }
            equipes.forEach { nome ->
                ChipFiltro(nome, selecionado = equipe == nome) { equipe = nome }
            }
        }

        val lista = registros
        if (inicio.isAfter(fim)) {
            Cartao { Text("A data inicial deve ser anterior à data final.") }
        } else if (lista == null) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Text(
                "${lista.size} registro(s) de presença · ${lista.map { it.nome }.toSet().size} colaborador(es)",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Cores.TextoMedio,
            )
            if (lista.isEmpty()) {
                Cartao { Text("Nenhum registro encontrado para o período informado.") }
            } else {
                lista.groupBy { it.data }.forEach { (data, itens) ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(Cores.Primaria))
                        Text(dataPorExtenso(data), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Cores.Primaria)
                    }
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        itens.forEach { registro ->
                            val forma = RoundedCornerShape(18.dp)
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(forma)
                                    .background(Cores.Cartao)
                                    .border(BorderStroke(1.dp, Cores.Borda), forma)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Avatar(registro.nome, tamanho = 44)
                                Column(Modifier.weight(1f)) {
                                    Text(registro.nome, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text(registro.nomeEquipe, fontSize = 13.sp, color = Cores.TextoSuave)
                                }
                                val mesa = registro.numeroMesa
                                if (mesa != null) {
                                    Selo("Mesa $mesa", Cores.Primaria, Cores.PrimariaSuave)
                                } else {
                                    Selo("Sem mesa", Cores.AmareloEscuro, Cores.AmareloClaro)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
