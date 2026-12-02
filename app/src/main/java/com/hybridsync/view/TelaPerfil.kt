package com.hybridsync.view

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hybridsync.model.Estatisticas
import com.hybridsync.model.Resultado
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelaPerfil(app: AppState, nav: Navegador) {
    val usuario = app.usuario ?: return
    val escopo = rememberCoroutineScope()

    var estatisticas by remember { mutableStateOf<Estatisticas?>(null) }
    var equipes by remember { mutableStateOf<List<String>>(emptyList()) }
    var versao by remember { mutableIntStateOf(0) }
    var editando by remember { mutableStateOf(false) }
    var preferencias by remember { mutableStateOf(false) }
    var saindo by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(versao, usuario.cpf) {
        estatisticas = app.colaboradores.estatisticas(usuario.cpf)
        equipes = app.colaboradores.equipes()
    }

    TelaAbas(Aba.PERFIL, nav) {
        CartaoDestaque {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Avatar(usuario.nome, tamanho = 76, fundo = Cores.Cartao, textoCor = Cores.Primaria)
                Text(
                    usuario.nome,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(usuario.emailCorporativo, color = Cores.TextoSobrePrimaria, fontSize = 14.sp)
                Row(
                    Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Pilula(usuario.nomeEquipe, Color.White, Cores.PrimariaMedia)
                    if (app.administrador) {
                        Pilula("Administrador", Cores.AmareloEscuro, Cores.AmareloClaro)
                    }
                }
            }
        }

        val e = estatisticas
        if (e == null) {
            CircularProgressIndicator()
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EstatisticaCartao("Reservas ativas", e.reservasAtivas, Modifier.weight(1f))
                EstatisticaCartao("Dias no mês", e.diasNoMes, Modifier.weight(1f))
            }
        }

        SecaoMenu {
            LinhaMenu("Editar dados do perfil", Icons.Outlined.Edit, onClick = { editando = true })
            LinhaMenu(
                "Preferências e notificações",
                Icons.Outlined.Notifications,
                onClick = { preferencias = true },
            )
            LinhaMenu(
                "Minhas reservas",
                Icons.Outlined.BookmarkBorder,
                onClick = { nav.ir(Tela.MinhasReservas) },
                divisor = false,
            )
        }

        if (app.administrador) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "ADMINISTRAÇÃO",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = Cores.TextoSuave,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                SecaoMenu {
                    LinhaMenu(
                        "Relatórios de ocupação",
                        Icons.Outlined.BarChart,
                        onClick = { nav.ir(Tela.RelatorioOcupacao) },
                    )
                    LinhaMenu(
                        "Relatório de presença",
                        Icons.Outlined.Groups,
                        onClick = { nav.ir(Tela.RelatorioPresenca) },
                        divisor = false,
                    )
                }
            }
        }

        BotaoPerigo("Sair da conta", onClick = { saindo = true })

        if (editando) {
            var nome by remember { mutableStateOf(usuario.nome) }
            var equipe by remember { mutableStateOf(usuario.nomeEquipe) }
            var novaSenha by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { editando = false },
                shape = RoundedCornerShape(24.dp),
                containerColor = Cores.Cartao,
                title = { Text("Editar Dados do Perfil", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CampoTexto("Nome", nome, { nome = it })
                        Text("Equipe", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            equipes.forEach { item ->
                                ChipFiltro(item, selecionado = equipe == item, onClick = { equipe = item })
                            }
                        }
                        CampoTexto("Nova senha (opcional)", novaSenha, { novaSenha = it }, senha = true)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        escopo.launch {
                            when (val r = app.colaboradores.atualizar(usuario.cpf, nome, equipe, novaSenha)) {
                                Resultado.Ok -> {
                                    app.recarregarUsuario()
                                    editando = false
                                    aviso = "Perfil atualizado" to "Seus dados foram salvos."
                                    versao++
                                }
                                is Resultado.Erro -> aviso = "Não foi possível salvar" to r.mensagem
                            }
                        }
                    }) {
                        Text("Salvar", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = { TextButton(onClick = { editando = false }) { Text("Cancelar") } },
            )
        }

        if (preferencias) {
            val prefs = app.preferencias
            var lembrete by remember { mutableStateOf(prefs.getBoolean("lembrete", false)) }
            var avisoEquipe by remember { mutableStateOf(prefs.getBoolean("avisoEquipe", false)) }

            AlertDialog(
                onDismissRequest = { preferencias = false },
                shape = RoundedCornerShape(24.dp),
                containerColor = Cores.Cartao,
                title = { Text("Preferências e Notificações", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Lembrete de reserva", modifier = Modifier.weight(1f))
                            Switch(
                                checked = lembrete,
                                onCheckedChange = {
                                    lembrete = it
                                    prefs.edit().putBoolean("lembrete", it).apply()
                                },
                            )
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Avisar quando a equipe confirmar presença", modifier = Modifier.weight(1f))
                            Switch(
                                checked = avisoEquipe,
                                onCheckedChange = {
                                    avisoEquipe = it
                                    prefs.edit().putBoolean("avisoEquipe", it).apply()
                                },
                            )
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { preferencias = false }) { Text("Fechar", fontWeight = FontWeight.Bold) } },
            )
        }

        if (saindo) {
            DialogoConfirmacao(
                titulo = "Sair da conta",
                mensagem = "Deseja sair do HybridSync?",
                textoConfirmar = "Sair",
                onConfirmar = {
                    saindo = false
                    nav.reiniciar(Tela.Login)
                    app.sair()
                },
                onCancelar = { saindo = false },
            )
        }

        aviso?.let { (titulo, texto) ->
            DialogoMensagem(titulo = titulo, mensagem = texto, onOk = { aviso = null })
        }
    }
}

@Composable
private fun SecaoMenu(conteudo: @Composable ColumnScope.() -> Unit) {
    val forma = RoundedCornerShape(24.dp)
    Column(
        Modifier.fillMaxWidth()
            .clip(forma)
            .background(Cores.Cartao)
            .border(BorderStroke(1.dp, Cores.Borda), forma)
            .padding(vertical = 4.dp),
        content = conteudo,
    )
}

@Composable
private fun Pilula(texto: String, cor: Color, fundo: Color) {
    Text(
        texto,
        color = cor,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(fundo).padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun EstatisticaCartao(rotulo: String, valor: Int, modifier: Modifier) {
    Cartao(modifier, espacamento = 2) {
        Text("$valor", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Cores.Primaria)
        Text(rotulo, fontSize = 13.sp, color = Cores.TextoSuave)
    }
}
