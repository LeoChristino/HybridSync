package com.hybridsync.view

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hybridsync.connected.BancoDeDados
import com.hybridsync.controller.ControllerColaborador
import com.hybridsync.controller.ControllerPresenca
import com.hybridsync.controller.ControllerRelatorio
import com.hybridsync.controller.ControllerReserva
import com.hybridsync.model.Colaborador
import java.time.LocalDate
import java.time.YearMonth

sealed interface Tela {
    data object Login : Tela
    data object Cadastro : Tela
    data object Calendario : Tela
    data class Dia(val data: LocalDate) : Tela

    data class Mapa(val data: LocalDate, val dataOrigem: LocalDate? = null) : Tela
    data class Equipe(val data: LocalDate) : Tela

    data class Confirmada(val data: LocalDate, val mesa: String, val alterada: Boolean) : Tela
    data object MinhasReservas : Tela
    data object Perfil : Tela
    data object RelatorioOcupacao : Tela
    data object RelatorioPresenca : Tela
}

class Navegador {
    private val pilha = mutableStateListOf<Tela>(Tela.Login)

    val atual: Tela get() = pilha.last()
    val podeVoltar: Boolean get() = pilha.size > 1

    fun ir(tela: Tela) {
        if (pilha.last() != tela) pilha.add(tela)
    }

    fun voltar() {
        if (pilha.size > 1) pilha.removeAt(pilha.lastIndex)
    }

    fun reiniciar(tela: Tela) {
        pilha.add(tela)
        pilha.removeRange(0, pilha.lastIndex)
    }

    fun irAba(tela: Tela) {
        pilha.add(Tela.Calendario)
        if (tela != Tela.Calendario) pilha.add(tela)
        pilha.removeRange(0, pilha.size - (if (tela == Tela.Calendario) 1 else 2))
    }

    fun voltarAoCalendario() {
        while (pilha.size > 1 && pilha.last() != Tela.Calendario) pilha.removeAt(pilha.lastIndex)
    }
}

class AppState(banco: BancoDeDados, val preferencias: SharedPreferences) {
    val colaboradores = ControllerColaborador(banco)
    val presencas = ControllerPresenca(banco)
    val reservas = ControllerReserva(banco)
    val relatorios = ControllerRelatorio(banco)

    var usuario by mutableStateOf<Colaborador?>(null)
        private set
    var administrador by mutableStateOf(false)
        private set

    var mesVisivel by mutableStateOf(YearMonth.now())

    suspend fun entrar(colaborador: Colaborador) {
        administrador = colaboradores.ehAdministrador(colaborador.cpf)
        mesVisivel = YearMonth.now()
        usuario = colaborador
    }

    suspend fun recarregarUsuario() {
        usuario?.let { usuario = colaboradores.buscar(it.cpf) }
    }

    fun sair() {
        usuario = null
        administrador = false
    }
}
