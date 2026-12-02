package com.hybridsync.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.hybridsync.connected.Conexao
import com.hybridsync.connected.DadosIniciais
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        setContent { TemaHybridSync { HybridSyncApp() } }
    }
}

private var estadoGlobal: AppState? = null
private val navegador = Navegador()

@Composable
private fun HybridSyncApp() {
    val context = LocalContext.current.applicationContext
    var app by remember { mutableStateOf(estadoGlobal) }

    LaunchedEffect(Unit) {
        if (app == null) {
            val banco = Conexao.obter(context)
            withContext(Dispatchers.Default) { DadosIniciais.popular(banco) }
            val preferencias = context.getSharedPreferences("preferencias", android.content.Context.MODE_PRIVATE)
            app = AppState(banco, preferencias).also { estadoGlobal = it }
        }
    }

    val estado = app
    if (estado == null) {
        Box(Modifier.fillMaxSize().background(Cores.Fundo), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    BackHandler(enabled = navegador.podeVoltar) { navegador.voltar() }

    when (val tela = navegador.atual) {
        Tela.Login -> TelaLogin(estado, navegador)
        Tela.Cadastro -> TelaCadastro(estado, navegador)
        Tela.Calendario -> TelaCalendario(estado, navegador)
        is Tela.Dia -> TelaDia(estado, navegador, tela.data)
        is Tela.Mapa -> TelaMapa(estado, navegador, tela.data, tela.dataOrigem)
        is Tela.Equipe -> TelaEquipe(estado, navegador, tela.data)
        is Tela.Confirmada -> TelaConfirmada(estado, navegador, tela.data, tela.mesa, tela.alterada)
        Tela.MinhasReservas -> TelaMinhasReservas(estado, navegador)
        Tela.Perfil -> TelaPerfil(estado, navegador)
        Tela.RelatorioOcupacao -> TelaRelatorioOcupacao(estado, navegador)
        Tela.RelatorioPresenca -> TelaRelatorioPresenca(estado, navegador)
    }
}
