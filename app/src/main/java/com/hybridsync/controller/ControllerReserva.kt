package com.hybridsync.controller

import androidx.room.withTransaction
import com.hybridsync.connected.BancoDeDados
import com.hybridsync.connected.ESCRITORIO_PADRAO
import com.hybridsync.model.Lotacao
import com.hybridsync.model.MesaNoDia
import com.hybridsync.model.MinhaReserva
import com.hybridsync.model.OcupacaoDiaria
import com.hybridsync.model.Presenca
import com.hybridsync.model.Reserva
import com.hybridsync.model.Resultado
import com.hybridsync.model.SituacaoMesa
import com.hybridsync.model.StatusPresenca
import com.hybridsync.model.StatusReserva
import java.time.LocalDate

class ControllerReserva(private val banco: BancoDeDados) {
    private val escritorio = ESCRITORIO_PADRAO

    suspend fun mapa(cpf: String, data: LocalDate): List<MesaNoDia> {
        val reservasDoDia = banco.reservas().ativasNoDia(escritorio, data.toString())
        val nomes = banco.colaboradores().todos().associate { it.cpf to it.nome }
        val lista = mutableListOf<MesaNoDia>()
        for (mesa in banco.escritorios().mesas(escritorio)) {
            val reserva = reservasDoDia.firstOrNull { it.numeroMesa == mesa.numeroMesa }
            var situacao = SituacaoMesa.OCUPADA
            if (!mesa.ativa) {
                situacao = SituacaoMesa.INATIVA
            } else if (reserva == null) {
                situacao = SituacaoMesa.LIVRE
            } else if (reserva.cpf == cpf) {
                situacao = SituacaoMesa.MINHA
            }
            var nome: String? = null
            if (reserva != null) nome = nomes[reserva.cpf]
            lista.add(MesaNoDia(mesa.numeroMesa, situacao, nome, mesa.posicaoX, mesa.posicaoY))
        }
        return lista
    }

    suspend fun lotacao(data: LocalDate): Lotacao {
        val ocupadas = banco.reservas().contarAtivas(escritorio, data.toString())
        return Lotacao(ocupadas, capacidadeMaxima())
    }

    suspend fun mesaDoDia(cpf: String, data: LocalDate): String? {
        val reserva = banco.reservas().buscar(cpf, data.toString())
        if (reserva != null && reserva.status == StatusReserva.ATIVA) return reserva.numeroMesa
        return null
    }

    suspend fun reservar(cpf: String, data: LocalDate, mesa: String): Resultado = banco.withTransaction {
        var erro = erroDeData(data)
        if (erro == null && mesaDoDia(cpf, data) != null) {
            erro = "Você já possui uma reserva neste dia (limite de 1 por pessoa)."
        }
        if (erro == null && lotacao(data).lotado) {
            erro = "Capacidade máxima do escritório atingida neste dia."
        }
        if (erro == null) erro = erroDeMesa(cpf, data, mesa)

        if (erro != null) {
            Resultado.Erro(erro)
        } else {
            gravarReserva(cpf, data, mesa)
            Resultado.Ok
        }
    }

    suspend fun alterar(cpf: String, dataAtual: LocalDate, novaData: LocalDate, novaMesa: String): Resultado =
        banco.withTransaction {
            val mudouData = novaData != dataAtual
            var erro: String? = null
            if (mesaDoDia(cpf, dataAtual) == null) {
                erro = "Reserva não encontrada."
            }
            if (erro == null) erro = erroDeData(dataAtual)
            if (erro == null) erro = erroDeData(novaData)
            if (erro == null && mudouData && mesaDoDia(cpf, novaData) != null) {
                erro = "Você já possui uma reserva na nova data."
            }
            if (erro == null && mudouData && lotacao(novaData).lotado) {
                erro = "Capacidade máxima atingida na nova data."
            }
            if (erro == null) erro = erroDeMesa(cpf, novaData, novaMesa)

            if (erro != null) {
                Resultado.Erro(erro)
            } else {
                if (mudouData) removerReserva(cpf, dataAtual)
                gravarReserva(cpf, novaData, novaMesa)
                Resultado.Ok
            }
        }

    suspend fun cancelar(cpf: String, data: LocalDate): Resultado = banco.withTransaction {
        var erro: String? = null
        if (mesaDoDia(cpf, data) == null) {
            erro = "Reserva não encontrada."
        } else {
            erro = erroDeData(data)
        }

        if (erro != null) {
            Resultado.Erro(erro)
        } else {
            removerReserva(cpf, data)
            Resultado.Ok
        }
    }

    suspend fun minhasReservas(cpf: String): List<MinhaReserva> {
        val lista = banco.reservas().ativasDoColaborador(cpf, LocalDate.now().toString())
        return lista.map { MinhaReserva(LocalDate.parse(it.dataReserva), it.numeroMesa, it.nomeEscritorio) }
    }

    suspend fun capacidadeMaxima(): Int {
        val dados = banco.escritorios().buscar(escritorio)
        if (dados == null) return 0
        return dados.capacidadeMaxima
    }

    suspend fun alterarCapacidade(novaCapacidade: Int): Resultado {
        val atual = banco.escritorios().buscar(escritorio)
        if (atual == null) return Resultado.Erro("Escritório não encontrado.")
        val totalMesas = banco.escritorios().mesas(escritorio).size
        if (novaCapacidade < 1 || novaCapacidade > totalMesas) {
            return Resultado.Erro("A capacidade deve ficar entre 1 e $totalMesas.")
        }
        banco.escritorios().atualizar(atual.copy(capacidadeMaxima = novaCapacidade))
        return Resultado.Ok
    }

    private fun erroDeData(data: LocalDate): String? {
        if (data.isBefore(LocalDate.now())) return "Não é possível alterar datas passadas."
        if (!ehDiaUtil(data)) return "Escolha um dia útil."
        return null
    }

    private suspend fun erroDeMesa(cpf: String, data: LocalDate, mesa: String): String? {
        val mesas = banco.escritorios().mesas(escritorio)
        val alvo = mesas.firstOrNull { it.numeroMesa == mesa }
        if (alvo == null || !alvo.ativa) return "Mesa indisponível."
        val reservasDoDia = banco.reservas().ativasNoDia(escritorio, data.toString())
        val dona = reservasDoDia.firstOrNull { it.numeroMesa == mesa }
        if (dona != null && dona.cpf != cpf) return "A mesa $mesa já foi reservada por outro colaborador."
        return null
    }

    private suspend fun gravarReserva(cpf: String, data: LocalDate, mesa: String) {
        val dia = data.toString()
        val nova = Reserva(cpf, dia, escritorio, mesa, StatusReserva.ATIVA, dia)
        if (banco.reservas().buscar(cpf, dia) == null) {
            banco.reservas().inserir(nova)
        } else {
            banco.reservas().atualizar(nova)
        }
        banco.presencas().gravar(Presenca(cpf, dia, escritorio, StatusPresenca.PREVISTA))
        atualizarOcupacao(dia)
    }

    private suspend fun removerReserva(cpf: String, data: LocalDate) {
        val dia = data.toString()
        val atual = banco.reservas().buscar(cpf, dia)
        if (atual == null) return
        banco.reservas().atualizar(atual.copy(status = StatusReserva.CANCELADA, dataAtiva = null))
        banco.presencas().gravar(Presenca(cpf, dia, escritorio, StatusPresenca.CANCELADA))
        atualizarOcupacao(dia)
    }

    private suspend fun atualizarOcupacao(dia: String) {
        val total = banco.reservas().contarAtivas(escritorio, dia)
        banco.escritorios().gravarOcupacao(OcupacaoDiaria(escritorio, dia, total))
    }
}
