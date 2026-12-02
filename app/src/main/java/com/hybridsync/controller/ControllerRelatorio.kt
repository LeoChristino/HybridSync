package com.hybridsync.controller

import com.hybridsync.connected.BancoDeDados
import com.hybridsync.connected.ESCRITORIO_PADRAO
import com.hybridsync.model.PontoOcupacao
import com.hybridsync.model.RegistroPresenca
import com.hybridsync.model.RelatorioOcupacao
import com.hybridsync.model.TipoRelatorio
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

class ControllerRelatorio(private val banco: BancoDeDados) {
    private val escritorio = ESCRITORIO_PADRAO
    private val ptBr = Locale.forLanguageTag("pt-BR")
    private val diaMes = DateTimeFormatter.ofPattern("dd/MM", ptBr)

    suspend fun ocupacao(tipo: TipoRelatorio, referencia: LocalDate): RelatorioOcupacao = when (tipo) {
        TipoRelatorio.DIARIO -> diario(referencia)
        TipoRelatorio.SEMANAL -> semanal(YearMonth.from(referencia))
        TipoRelatorio.MENSAL -> mensal(YearMonth.from(referencia))
    }

    fun deslocar(tipo: TipoRelatorio, referencia: LocalDate, passos: Int): LocalDate = when (tipo) {
        TipoRelatorio.DIARIO -> referencia.plusWeeks(passos.toLong())
        TipoRelatorio.SEMANAL -> referencia.plusMonths(passos.toLong())
        TipoRelatorio.MENSAL -> referencia.plusMonths(6L * passos)
    }

    private suspend fun capacidade(): Int = banco.escritorios().buscar(escritorio)?.capacidadeMaxima ?: 0

    private suspend fun quantidades(inicio: LocalDate, fim: LocalDate): Map<LocalDate, Int> =
        banco.escritorios().ocupacoes(escritorio, inicio.toString(), fim.toString())
            .associate { LocalDate.parse(it.dataOcupacao) to it.quantidadeAtiva }

    private fun percentual(reservas: Int, vagas: Int) =
        if (vagas <= 0) 0 else ((reservas * 100) / vagas).coerceAtMost(100)

    private suspend fun diario(referencia: LocalDate): RelatorioOcupacao {
        val segunda = referencia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sexta = segunda.plusDays(4)
        val dados = quantidades(segunda, sexta)
        val capacidade = capacidade()
        val rotulos = listOf("Seg", "Ter", "Qua", "Qui", "Sex")
        val pontos = rotulos.mapIndexed { i, rotulo ->
            val data = segunda.plusDays(i.toLong())
            val reservas = dados[data] ?: 0
            PontoOcupacao(rotulo, data.format(diaMes), reservas, percentual(reservas, capacidade))
        }
        return RelatorioOcupacao("Semana ${segunda.format(diaMes)} a ${sexta.format(diaMes)}", pontos)
    }

    private suspend fun semanal(mes: YearMonth): RelatorioOcupacao {
        val dias = (1..mes.lengthOfMonth()).map { mes.atDay(it) }.filter { ehDiaUtil(it) }
        val dados = quantidades(mes.atDay(1), mes.atEndOfMonth())
        val capacidade = capacidade()
        val semanas = dias.groupBy { it.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }.values
        val pontos = semanas.mapIndexed { i, semana ->
            val reservas = semana.sumOf { dados[it] ?: 0 }
            PontoOcupacao(
                "S${i + 1}",
                "${semana.first().format(diaMes)} a ${semana.last().format(diaMes)}",
                reservas,
                percentual(reservas, capacidade * semana.size),
            )
        }
        val nome = mes.format(DateTimeFormatter.ofPattern("MMMM yyyy", ptBr)).replaceFirstChar { it.uppercase() }
        return RelatorioOcupacao(nome, pontos)
    }

    private suspend fun mensal(ultimo: YearMonth): RelatorioOcupacao {
        val capacidade = capacidade()
        val curto = DateTimeFormatter.ofPattern("MMM", ptBr)
        val longo = DateTimeFormatter.ofPattern("MMM/yy", ptBr)
        val meses = (5 downTo 0).map { ultimo.minusMonths(it.toLong()) }
        val pontos = meses.map { mes ->
            val dias = (1..mes.lengthOfMonth()).map { mes.atDay(it) }.filter { ehDiaUtil(it) }
            val dados = quantidades(mes.atDay(1), mes.atEndOfMonth())
            val reservas = dias.sumOf { dados[it] ?: 0 }
            PontoOcupacao(
                mes.format(curto).removeSuffix(".").replaceFirstChar { it.uppercase() },
                mes.format(longo),
                reservas,
                percentual(reservas, capacidade * dias.size),
            )
        }
        return RelatorioOcupacao("${meses.first().format(longo)} a ${meses.last().format(longo)}", pontos)
    }

    suspend fun presencas(equipe: String?, inicio: LocalDate, fim: LocalDate): List<RegistroPresenca> {
        val pessoas = banco.colaboradores().todos().associateBy { it.cpf }
        val mesas = banco.reservas().ativasNoPeriodo(inicio.toString(), fim.toString())
            .associate { (it.cpf to it.dataReserva) to it.numeroMesa }
        return banco.presencas().previstasNoPeriodo(inicio.toString(), fim.toString())
            .mapNotNull { presenca ->
                val pessoa = pessoas[presenca.cpf] ?: return@mapNotNull null
                if (equipe != null && pessoa.nomeEquipe != equipe) return@mapNotNull null
                RegistroPresenca(
                    LocalDate.parse(presenca.dataPresenca),
                    pessoa.nome,
                    pessoa.nomeEquipe,
                    mesas[presenca.cpf to presenca.dataPresenca],
                )
            }
            .sortedWith(compareByDescending<RegistroPresenca> { it.data }.thenBy { it.nome })
    }
}
