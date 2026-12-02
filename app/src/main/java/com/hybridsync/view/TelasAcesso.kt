package com.hybridsync.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hybridsync.model.Resultado
import kotlinx.coroutines.launch

@Composable
fun TelaLogin(app: AppState, nav: Navegador) {
    BarraStatus(iconesClaros = true)
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var autenticando by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<Pair<String, String>?>(null) }
    val escopo = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(Cores.Primaria).imePadding()) {
        Column(
            Modifier.fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 28.dp, top = 40.dp, end = 28.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(
                Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF5F5A9A)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Link, contentDescription = null, tint = Cores.Menta, modifier = Modifier.size(32.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "HybridSync",
                    color = Color.White,
                    fontSize = 36.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    "Seu lugar no escritório, sem conflito.",
                    color = Cores.TextoSobrePrimaria,
                    fontSize = 17.sp,
                )
            }
        }

        Column(
            Modifier.weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(Cores.Cartao)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 24.dp, top = 32.dp, end = 24.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text("Entrar", color = Cores.Texto, fontSize = 24.sp, fontWeight = FontWeight.Bold)

            CampoTexto(
                rotulo = "E-mail corporativo",
                valor = email,
                onMudar = { email = it },
                teclado = KeyboardType.Email,
            )
            CampoTexto(
                rotulo = "Senha",
                valor = senha,
                onMudar = { senha = it },
                senha = true,
            )

            BotaoPrimario(
                texto = "Entrar",
                habilitado = !autenticando,
                onClick = {
                    if (email.isBlank() || senha.isBlank()) {
                        aviso = "Erro ao autenticar" to "Informe e-mail e senha."
                    } else {
                        escopo.launch {
                            autenticando = true
                            try {
                                val colaborador = app.colaboradores.autenticar(email, senha)
                                if (colaborador == null) {
                                    aviso = "Erro ao autenticar" to "E-mail ou senha inválidos."
                                } else {
                                    app.entrar(colaborador)
                                    nav.reiniciar(Tela.Calendario)
                                }
                            } finally {
                                autenticando = false
                            }
                        }
                    }
                },
            )

            TextButton(
                onClick = { nav.ir(Tela.Cadastro) },
                modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp),
            ) {
                Text("Criar conta de colaborador", color = Cores.Primaria, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }

            Text(
                "Acesso com as credenciais da sua empresa",
                color = Cores.TextoSuave,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    aviso?.let { (titulo, mensagem) ->
        DialogoMensagem(titulo = titulo, mensagem = mensagem, onOk = { aviso = null })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelaCadastro(app: AppState, nav: Navegador) {
    var nome by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var equipe by remember { mutableStateOf("") }
    var equipes by remember { mutableStateOf<List<String>?>(null) }
    var enviando by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<Pair<String, String>?>(null) }
    var cadastrado by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(Unit) { equipes = app.colaboradores.equipes() }

    TelaDetalhe(
        titulo = "Criar conta",
        onVoltar = { nav.voltar() },
        rodape = {
            BotaoPrimario(
                texto = "Cadastrar",
                habilitado = !enviando,
                onClick = {
                    if (senha != confirmarSenha) {
                        aviso = "Erro ao cadastrar" to "As senhas não conferem."
                    } else {
                        escopo.launch {
                            enviando = true
                            try {
                                when (val r = app.colaboradores.cadastrar(nome, cpf, email, senha, equipe)) {
                                    Resultado.Ok -> cadastrado = true
                                    is Resultado.Erro -> aviso = "Erro ao cadastrar" to r.mensagem
                                }
                            } finally {
                                enviando = false
                            }
                        }
                    }
                },
            )
        },
    ) {
        CampoTexto(rotulo = "Nome completo", valor = nome, onMudar = { nome = it })
        CampoTexto(
            rotulo = "CPF",
            valor = cpf,
            onMudar = { cpf = it.filter { c -> c.isDigit() }.take(11) },
            teclado = KeyboardType.Number,
        )
        CampoTexto(
            rotulo = "E-mail corporativo",
            valor = email,
            onMudar = { email = it },
            teclado = KeyboardType.Email,
        )
        CampoTexto(rotulo = "Senha", valor = senha, onMudar = { senha = it }, senha = true)
        CampoTexto(
            rotulo = "Confirmar senha",
            valor = confirmarSenha,
            onMudar = { confirmarSenha = it },
            senha = true,
        )

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Equipe / Departamento", color = Cores.TextoSuave, fontWeight = FontWeight.SemiBold)
            val lista = equipes
            if (lista == null) {
                CircularProgressIndicator()
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    lista.forEach { nomeEquipe ->
                        ChipFiltro(
                            texto = nomeEquipe,
                            selecionado = equipe == nomeEquipe,
                            onClick = { equipe = nomeEquipe },
                        )
                    }
                }
            }
        }
    }

    aviso?.let { (titulo, mensagem) ->
        DialogoMensagem(titulo = titulo, mensagem = mensagem, onOk = { aviso = null })
    }
    if (cadastrado) {
        DialogoMensagem(
            titulo = "Cadastro realizado!",
            mensagem = "Agora você já pode entrar com seu e-mail e senha.",
            onOk = {
                cadastrado = false
                nav.voltar()
            },
        )
    }
}
