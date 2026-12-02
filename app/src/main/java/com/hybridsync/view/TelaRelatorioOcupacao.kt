package com.hybridsync.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hybridsync.model.RelatorioOcupacao
import com.hybridsync.model.Resultado
import com.hybridsync.model.TipoRelatorio
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun TelaRelatorioOcupacao(app: AppState, nav: Navegador) {
    val usuario = app.usuario ?: return
    if (!app.administrador) {
        TelaDetalhe("Ocupação", onVoltar = nav::voltar) {
            Cartao { Text("Acesso restrito a administradores.") }
        }
        return
    }
    ConteudoRelatorioOcupacao(app, nav, usuario.cpf)
}

@Composable
private fun ConteudoRelatorioOcupacao(app: AppState, nav: Navegador, cpf: String) {
    val escopo = rememberCoroutineScope()
    var tipo by remember { mutableStateOf(TipoRelatorio.DIARIO) }
    var referencia by remember { mutableStateOf(LocalDate.now()) }
    var versao by remember { mutableIntStateOf(0) }
    var dados by remember { mutableStateOf<RelatorioOcupacao?>(null) }
    var capacidade by remember { mutableStateOf<Int?>(null) }
    var rascunho by remember { mutableStateOf<Int?>(null) }
    var totalMesas by remember { mutableIntStateOf(0) }
    var erro by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(tipo, referencia, versao) {
        dados = app.relatorios.ocupacao(tipo, referencia)
    }
    LaunchedEffect(versao) {
        val atual = app.reservas.capacidadeMaxima()
        capacidade = atual
        rascunho = atual
        totalMesas = app.reservas.mapa(cpf, LocalDate.now()).size
    }

    val tipos = TipoRelatorio.values()

    TelaDetalhe("Ocupação", onVoltar = nav::voltar) {
        SeletorSegmentado(
            opcoes = listOf("Diário", "Semanal", "Mensal"),
            selecionado = tipos.indexOf(tipo),
            onSelecionar = { i ->
                tipo = tipos[i]
                referencia = LocalDate.now()
            },
        )

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BotaoIcone(
                "Período anterior",
                Icons.Outlined.ChevronLeft,
                onClick = { referencia = app.relatorios.deslocar(tipo, referencia, -1) },
            )
            Text(
                dados?.titulo ?: "",
                Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            BotaoIcone(
                "Próximo período",
                Icons.Outlined.ChevronRight,
                onClick = { referencia = app.relatorios.deslocar(tipo, referencia, 1) },
            )
        }

        val d = dados
        if (d == null) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (d.vazio) {
            Cartao { Text("Nenhum dado encontrado para o período informado.") }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CartaoKpi(Modifier.weight(1f), "Ocupação média", "${d.media}%", destaque = true)
                CartaoKpi(Modifier.weight(1f), "Total de reservas", "${d.total}", destaque = false)
            }

            Cartao(espacamento = 14) {
                Text("Ocupação por dia", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Row(
                    Modifier.fillMaxWidth().height(190.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    d.pontos.forEach { ponto ->
                        val cor = when {
                            ponto.percentual >= 85 -> Cores.Vermelho
                            ponto.percentual >= 60 -> Cores.Amarelo
                            else -> Cores.Verde
                        }
                        Column(
                            Modifier.weight(1f).fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Text("${ponto.percentual}%", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Box(
                                Modifier
                                    .width(40.dp)
                                    .height((ponto.percentual * 1.2f).dp)
                                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                    .background(cor),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(ponto.rotulo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Cores.TextoSuave)
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                ) {
                    LegendaOcupacao(Cores.Verde, "Abaixo de 60%")
                    LegendaOcupacao(Cores.Amarelo, "60% a 84%")
                    LegendaOcupacao(Cores.Vermelho, "85% ou mais")
                }
            }

            Cartao(espacamento = 4) {
                Text("Tabela", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text("PERÍODO", Modifier.weight(1.2f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Cores.TextoSuave)
                    Text("RESERVAS", Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Cores.TextoSuave, textAlign = TextAlign.End)
                    Text("OCUPAÇÃO", Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Cores.TextoSuave, textAlign = TextAlign.End)
                }
                HorizontalDivider(color = Cores.Divisor)
                d.pontos.forEach { ponto ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 46.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(ponto.detalhe, Modifier.weight(1.2f), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("${ponto.reservas}", Modifier.weight(1f), fontSize = 15.sp, textAlign = TextAlign.End)
                        Text("${ponto.percentual}%", Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                    }
                    HorizontalDivider(color = Cores.Divisor)
                }
            }
        }

        Cartao(espacamento = 14) {
            Text("Controle de capacidade", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                "Limite máximo de reservas por dia. Reservas já feitas não são canceladas.",
                fontSize = 13.sp,
                color = Cores.TextoSuave,
            )
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BotaoAjuste(
                    "Diminuir capacidade",
                    Icons.Outlined.Remove,
                    principal = false,
                    habilitado = (rascunho ?: 0) > 1,
                ) { rascunho = rascunho?.minus(1) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${rascunho ?: "–"}",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Cores.Primaria,
                    )
                    Text(" de $totalMesas mesas", fontSize = 14.sp, color = Cores.TextoSuave)
                }
                BotaoAjuste(
                    "Aumentar capacidade",
                    Icons.Outlined.Add,
                    principal = true,
                    habilitado = (rascunho ?: 0) < totalMesas,
                ) { rascunho = rascunho?.plus(1) }
            }
            BotaoPrimario(
                "Salvar capacidade",
                onClick = {
                    val valor = rascunho
                    if (valor != null) {
                        escopo.launch {
                            when (val r = app.reservas.alterarCapacidade(valor)) {
                                Resultado.Ok -> { versao++ }
                                is Resultado.Erro -> { erro = r.mensagem }
                            }
                        }
                    }
                },
                habilitado = rascunho != null && rascunho != capacidade,
            )
        }
    }

    erro?.let { mensagem ->
        DialogoMensagem(
            titulo = "Não foi possível alterar",
            mensagem = mensagem,
            onOk = { erro = null },
        )
    }
}

@Composable
private fun CartaoKpi(modifier: Modifier, rotulo: String, valor: String, destaque: Boolean) {
    val forma = RoundedCornerShape(20.dp)
    Column(
        modifier.clip(forma)
            .background(if (destaque) Cores.Primaria else Cores.Cartao)
            .border(BorderStroke(1.dp, if (destaque) Cores.Primaria else Cores.Borda), forma)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(rotulo, fontSize = 13.sp, color = if (destaque) Cores.TextoSobrePrimaria else Cores.TextoSuave)
        Text(
            valor,
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (destaque) Color.White else Cores.Primaria,
        )
    }
}

@Composable
private fun LegendaOcupacao(cor: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(cor))
        Text(texto, fontSize = 12.sp, color = Cores.TextoMedio)
    }
}

@Composable
private fun BotaoAjuste(
    descricao: String,
    icone: ImageVector,
    principal: Boolean,
    habilitado: Boolean,
    onClick: () -> Unit,
) {
    val forma = RoundedCornerShape(16.dp)
    val preenchido = principal && habilitado
    Box(
        Modifier
            .size(52.dp)
            .clip(forma)
            .background(if (preenchido) Cores.Primaria else Cores.Cartao)
            .border(BorderStroke(1.5.dp, if (habilitado) Cores.Primaria else Cores.BordaCampo), forma)
            .clickable(enabled = habilitado, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = descricao },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icone,
            contentDescription = null,
            tint = when {
                preenchido -> Color.White
                habilitado -> Cores.Primaria
                else -> Cores.Desabilitado
            },
            modifier = Modifier.size(22.dp),
        )
    }
}
