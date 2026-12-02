package com.hybridsync.connected

import androidx.room.withTransaction
import com.hybridsync.controller.Senhas
import com.hybridsync.controller.ehDiaUtil
import com.hybridsync.model.Administrador
import com.hybridsync.model.Colaborador
import com.hybridsync.model.Equipe
import com.hybridsync.model.Escritorio
import com.hybridsync.model.Mesa
import com.hybridsync.model.OcupacaoDiaria
import com.hybridsync.model.Presenca
import com.hybridsync.model.Reserva
import com.hybridsync.model.StatusPresenca
import com.hybridsync.model.StatusReserva
import java.time.LocalDate
import kotlin.random.Random

const val ESCRITORIO_PADRAO = "Sede São Paulo"
private const val SENHA_DEMO = "123456"

object DadosIniciais {
    private data class Pessoa(val cpf: String, val nome: String, val email: String, val equipe: String)

    private val pessoas = listOf(
        Pessoa("11111111111", "Leonardo Christino", "leonardo@hybridsync.com", "Desenvolvimento"),
        Pessoa("22222222222", "Débora Ramalho", "debora@hybridsync.com", "Desenvolvimento"),
        Pessoa("33333333333", "Karis Shimizu", "karis@hybridsync.com", "Desenvolvimento"),
        Pessoa("44444444444", "Kaike Silva", "kaike@hybridsync.com", "Desenvolvimento"),
        Pessoa("55555555555", "Ana Souza", "ana@hybridsync.com", "Desenvolvimento"),
        Pessoa("66666666666", "Bruno Lima", "bruno@hybridsync.com", "Desenvolvimento"),
        Pessoa("77777777777", "Carla Mendes", "carla@hybridsync.com", "Administração"),
        Pessoa("88888888888", "Marina Costa", "marina@hybridsync.com", "Design"),
        Pessoa("99999999999", "Rafael Rocha", "rafael@hybridsync.com", "Design"),
        Pessoa("10101010101", "Juliana Alves", "juliana@hybridsync.com", "Marketing"),
        Pessoa("12121212121", "Pedro Santos", "pedro@hybridsync.com", "Marketing"),
    )

    suspend fun popular(banco: BancoDeDados) = banco.withTransaction {
        if (banco.colaboradores().total() > 0) return@withTransaction

        pessoas.map { it.equipe }.distinct().forEach { banco.colaboradores().inserirEquipe(Equipe(it)) }
        pessoas.forEach {
            banco.colaboradores().inserir(
                Colaborador(it.cpf, it.nome, it.email, Senhas.gerarHash(SENHA_DEMO), it.equipe),
            )
        }
        banco.colaboradores().inserirAdministrador(Administrador("77777777777"))

        banco.escritorios().inserir(Escritorio(ESCRITORIO_PADRAO, capacidadeMaxima = 7))
        val mesas = listOf("A", "B", "C").flatMapIndexed { linha, letra ->
            (1..3).map { col -> Mesa(ESCRITORIO_PADRAO, "$letra$col", true, col - 1, linha) }
        }
        banco.escritorios().inserirMesas(mesas)

        val hoje = LocalDate.now()
        val proximos = generateSequence(hoje.plusDays(1)) { it.plusDays(1) }.filter { ehDiaUtil(it) }.take(5).toList()
        val diaLotado = proximos[1]
        val diaComReservaDoLeonardo = proximos[3]
        val sorteio = Random(42)
        val leonardo = pessoas.first()

        var dia = hoje.minusMonths(5).withDayOfMonth(1)
        val ultimoDia = hoje.plusDays(15)
        while (!dia.isAfter(ultimoDia)) {
            if (ehDiaUtil(dia)) {
                val ocupantes: List<Pair<Pessoa, String>> = when (dia) {

                    hoje -> listOf(pessoas[1] to "A2", pessoas[2] to "B1", pessoas[3] to "C3")
                    diaLotado -> pessoas.drop(1).take(7)
                        .zip(listOf("A1", "A2", "B1", "B2", "B3", "C1", "C3"))
                    else -> {
                        val quantidade = if (dia.isBefore(hoje)) sorteio.nextInt(2, 8) else sorteio.nextInt(1, 6)
                        val outros = pessoas.drop(1).shuffled(sorteio).take(quantidade)
                        val grupo = when {
                            dia == diaComReservaDoLeonardo -> listOf(leonardo) + outros.take(4)
                            dia.isBefore(hoje) && sorteio.nextBoolean() -> listOf(leonardo) + outros.take(6)
                            else -> outros
                        }
                        grupo.zip(mesas.map { it.numeroMesa }.shuffled(sorteio))
                    }
                }
                val data = dia.toString()
                ocupantes.forEach { (pessoa, mesa) ->
                    banco.reservas().inserir(
                        Reserva(pessoa.cpf, data, ESCRITORIO_PADRAO, mesa, StatusReserva.ATIVA, data),
                    )
                    banco.presencas().gravar(
                        Presenca(pessoa.cpf, data, ESCRITORIO_PADRAO, StatusPresenca.PREVISTA),
                    )
                }
                banco.escritorios().gravarOcupacao(OcupacaoDiaria(ESCRITORIO_PADRAO, data, ocupantes.size))
            }
            dia = dia.plusDays(1)
        }
    }
}
