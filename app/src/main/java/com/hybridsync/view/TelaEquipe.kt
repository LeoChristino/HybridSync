package com.hybridsync.view

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hybridsync.controller.ehDiaUtil
import com.hybridsync.model.PessoaNoDia
import java.time.LocalDate

@Composable
fun TelaEquipe(app: AppState, nav: Navegador, data: LocalDate) {
    val usuario = app.usuario ?: return

    var dia by remember(data) { mutableStateOf(data) }
    var busca by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf<String?>(usuario.nomeEquipe) }
    var equipes by remember { mutableStateOf<List<String>>(emptyList()) }
    var presentes by remember { mutableStateOf<List<PessoaNoDia>?>(null) }

    LaunchedEffect(Unit) {
        equipes = app.colaboradores.equipes()
    }
    LaunchedEffect(dia, filtro, busca) {
        presentes = app.presencas.listarPresentes(dia, filtro, busca)
    }

    TelaAbas(aba = Aba.EQUIPE, nav = nav) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Equipe presencial", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Cores.Texto)
            Text("Quem estará no escritório", fontSize = 14.sp, color = Cores.TextoSuave)
        }

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BotaoIcone("Dia útil anterior", Icons.Outlined.ChevronLeft, onClick = {
                var x = dia.minusDays(1)
                while (!ehDiaUtil(x)) x = x.minusDays(1)
                dia = x
            })
            Text(
                dataPorExtenso(dia),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Cores.Texto,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            BotaoIcone("Próximo dia útil", Icons.Outlined.ChevronRight, onClick = {
                var x = dia.plusDays(1)
                while (!ehDiaUtil(x)) x = x.plusDays(1)
                dia = x
            })
        }

        OutlinedTextField(
            value = busca,
            onValueChange = { busca = it },
            singleLine = true,
            placeholder = { Text("Buscar por nome") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Cores.TextoSuave) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Cores.Primaria,
                unfocusedBorderColor = Cores.BordaCampo,
                focusedContainerColor = Cores.Cartao,
                unfocusedContainerColor = Cores.Cartao,
            ),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        )

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChipFiltro("Minha equipe", filtro == usuario.nomeEquipe) { filtro = usuario.nomeEquipe }
            ChipFiltro("Todos", filtro == null) { filtro = null }
            equipes.filter { it != usuario.nomeEquipe }.forEach { equipe ->
                ChipFiltro(equipe, filtro == equipe) { filtro = equipe }
            }
        }

        val lista = presentes
        if (lista == null) {
            CircularProgressIndicator()
        } else {
            Text(
                if (lista.size == 1) "1 pessoa no escritório" else "${lista.size} pessoas no escritório",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Cores.TextoMedio,
            )
            if (lista.isEmpty()) {
                Text(
                    "Ninguém confirmado para este filtro.",
                    color = Cores.TextoSuave,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                )
            } else {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    lista.forEach { pessoa ->
                        Cartao(espacamento = 0) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Avatar(pessoa.nome, tamanho = 48)
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(pessoa.nome, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Cores.Texto)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(Modifier.size(7.dp).background(Cores.Verde, CircleShape))
                                        Text("Confirmado", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Cores.VerdeEscuro)
                                    }
                                    Text(pessoa.nomeEquipe, fontSize = 13.sp, color = Cores.TextoSuave)
                                }
                                val mesa = pessoa.numeroMesa
                                if (mesa != null) {
                                    Text(
                                        mesa,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Cores.Primaria,
                                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Cores.PrimariaSuave)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                } else {
                                    Text(
                                        "Sem mesa",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Cores.TextoSuave,
                                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Cores.Segmento)
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
