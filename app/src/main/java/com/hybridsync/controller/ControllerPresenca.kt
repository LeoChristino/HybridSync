package com.hybridsync.controller

import com.hybridsync.connected.BancoDeDados
import com.hybridsync.connected.ESCRITORIO_PADRAO
import com.hybridsync.model.DiaDoMes
import com.hybridsync.model.PessoaNoDia
import com.hybridsync.model.Presenca
import com.hybridsync.model.Resultado
import com.hybridsync.model.StatusPresenca
import java.time.LocalDate
import java.time.YearMonth

class ControllerPresenca(private val banco: BancoDeDados) {
    private val escritorio = ESCRITORIO_PADRAO

    suspend fun calendario(cpf: String, mes: YearMonth): List<DiaDoMes> {
        val inicio = mes.atDay(1).toString()
        val fim = mes.atEndOfMonth().toString()
        val reservas = banco.reservas().ativasNoPeriodo(inicio, fim)
        val presencas = banco.presencas().previstasNoPeriodo(inicio, fim)
        val capacidade = banco.escritorios().buscar(escritorio)?.capacidadeMaxima ?: 0

        val dias = mutableListOf<DiaDoMes>()
        for (numero in 1..mes.lengthOfMonth()) {
            val data = mes.atDay(numero)
            val chave = data.toString()
            val reservasDoDia = reservas.filter { it.dataReserva == chave }
            val minhaReserva = reservasDoDia.firstOrNull { it.cpf == cpf }
            val minhaPresenca = presencas.any { it.cpf == cpf && it.dataPresenca == chave }
            dias.add(DiaDoMes(data, minhaReserva?.numeroMesa, minhaPresenca, reservasDoDia.size >= capacidade))
        }
        return dias
    }

    suspend fun presencaMarcada(cpf: String, data: LocalDate): Boolean =
        banco.presencas().buscar(cpf, data.toString())?.status == StatusPresenca.PREVISTA

    suspend fun marcarPresenca(cpf: String, data: LocalDate): Resultado {
        if (data.isBefore(LocalDate.now())) return Resultado.Erro("Não é possível alterar datas passadas.")
        if (!ehDiaUtil(data)) return Resultado.Erro("Escolha um dia útil.")
        banco.presencas().gravar(Presenca(cpf, data.toString(), escritorio, StatusPresenca.PREVISTA))
        return Resultado.Ok
    }

    suspend fun cancelarPresenca(cpf: String, data: LocalDate): Resultado {
        if (data.isBefore(LocalDate.now())) return Resultado.Erro("Não é possível alterar datas passadas.")
        val reserva = banco.reservas().buscar(cpf, data.toString())
        if (reserva != null && reserva.dataAtiva != null) {
            return Resultado.Erro("Cancele a reserva da mesa para remover a presença.")
        }
        banco.presencas().gravar(Presenca(cpf, data.toString(), escritorio, StatusPresenca.CANCELADA))
        return Resultado.Ok
    }

    suspend fun listarPresentes(data: LocalDate, equipe: String?, busca: String): List<PessoaNoDia> {
        val dia = data.toString()
        val reservas = banco.reservas().ativasNoDia(escritorio, dia)
        val presencas = banco.presencas().previstasNoPeriodo(dia, dia)
        val lista = mutableListOf<PessoaNoDia>()
        for (colaborador in banco.colaboradores().todos()) {
            val estaPresente = presencas.any { it.cpf == colaborador.cpf }
            val mesmaEquipe = equipe == null || colaborador.nomeEquipe == equipe
            val achouNome = colaborador.nome.contains(busca.trim(), ignoreCase = true)
            if (estaPresente && mesmaEquipe && achouNome) {
                val mesa = reservas.firstOrNull { it.cpf == colaborador.cpf }?.numeroMesa
                lista.add(PessoaNoDia(colaborador.cpf, colaborador.nome, colaborador.nomeEquipe, mesa))
            }
        }
        return lista
    }
}
