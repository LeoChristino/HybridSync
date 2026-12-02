package com.hybridsync.model

import java.time.LocalDate

sealed interface Resultado {
    data object Ok : Resultado
    data class Erro(val mensagem: String) : Resultado
}

enum class SituacaoMesa { LIVRE, OCUPADA, MINHA, INATIVA }

data class MesaNoDia(
    val numero: String,
    val situacao: SituacaoMesa,
    val ocupante: String?,
    val posicaoX: Int,
    val posicaoY: Int,
)

data class Lotacao(val reservas: Int, val capacidade: Int) {
    val lotado: Boolean get() = reservas >= capacidade
    val percentual: Int get() = if (capacidade <= 0) 0 else (reservas * 100) / capacidade
}

data class DiaDoMes(
    val data: LocalDate,
    val mesaReservada: String?,
    val presencaMarcada: Boolean,
    val lotado: Boolean,
)

data class PessoaNoDia(
    val cpf: String,
    val nome: String,
    val nomeEquipe: String,
    val numeroMesa: String?,
)

data class MinhaReserva(val data: LocalDate, val numeroMesa: String, val nomeEscritorio: String)

data class Estatisticas(val reservasAtivas: Int, val diasNoMes: Int)

enum class TipoRelatorio { DIARIO, SEMANAL, MENSAL }

data class PontoOcupacao(
    val rotulo: String,
    val detalhe: String,
    val reservas: Int,
    val percentual: Int,
)

data class RelatorioOcupacao(
    val titulo: String,
    val pontos: List<PontoOcupacao>,
) {
    val vazio: Boolean get() = pontos.all { it.reservas == 0 }
    val media: Int get() = if (pontos.isEmpty()) 0 else pontos.sumOf { it.percentual } / pontos.size
    val total: Int get() = pontos.sumOf { it.reservas }
}

data class RegistroPresenca(
    val data: LocalDate,
    val nome: String,
    val nomeEquipe: String,
    val numeroMesa: String?,
)
