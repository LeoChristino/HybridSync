package com.hybridsync.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object StatusReserva {
    const val ATIVA = "ATIVA"
    const val CANCELADA = "CANCELADA"
}

object StatusPresenca {
    const val PREVISTA = "PREVISTA"
    const val CANCELADA = "CANCELADA"
}

@Entity(tableName = "equipe")
data class Equipe(@PrimaryKey val nomeEquipe: String)

@Entity(
    tableName = "colaborador",
    foreignKeys = [ForeignKey(Equipe::class, ["nomeEquipe"], ["nomeEquipe"])],
    indices = [Index("emailCorporativo", unique = true), Index("nomeEquipe")],
)
data class Colaborador(
    @PrimaryKey val cpf: String,
    val nome: String,
    val emailCorporativo: String,
    val senhaHash: String,
    val nomeEquipe: String,
)

@Entity(
    tableName = "administrador",
    foreignKeys = [ForeignKey(Colaborador::class, ["cpf"], ["cpf"])],
)
data class Administrador(@PrimaryKey val cpf: String)

@Entity(tableName = "escritorio")
data class Escritorio(@PrimaryKey val nomeEscritorio: String, val capacidadeMaxima: Int)

@Entity(
    tableName = "mesa",
    primaryKeys = ["nomeEscritorio", "numeroMesa"],
    foreignKeys = [ForeignKey(Escritorio::class, ["nomeEscritorio"], ["nomeEscritorio"])],
)
data class Mesa(
    val nomeEscritorio: String,
    val numeroMesa: String,
    val ativa: Boolean,
    val posicaoX: Int,
    val posicaoY: Int,
)

@Entity(
    tableName = "presenca",
    primaryKeys = ["cpf", "dataPresenca"],
    foreignKeys = [
        ForeignKey(Colaborador::class, ["cpf"], ["cpf"]),
        ForeignKey(Escritorio::class, ["nomeEscritorio"], ["nomeEscritorio"]),
    ],
    indices = [Index("nomeEscritorio"), Index("dataPresenca")],
)
data class Presenca(
    val cpf: String,
    val dataPresenca: String,
    val nomeEscritorio: String,
    val status: String,
)

@Entity(
    tableName = "reserva",
    primaryKeys = ["cpf", "dataReserva"],
    foreignKeys = [
        ForeignKey(Colaborador::class, ["cpf"], ["cpf"]),
        ForeignKey(Mesa::class, ["nomeEscritorio", "numeroMesa"], ["nomeEscritorio", "numeroMesa"]),
    ],
    indices = [
        Index("nomeEscritorio", "numeroMesa", "dataAtiva", unique = true),
        Index("dataReserva"),
    ],
)
data class Reserva(
    val cpf: String,
    val dataReserva: String,
    val nomeEscritorio: String,
    val numeroMesa: String,
    val status: String,
    val dataAtiva: String?,
)

@Entity(
    tableName = "ocupacao_diaria",
    primaryKeys = ["nomeEscritorio", "dataOcupacao"],
    foreignKeys = [ForeignKey(Escritorio::class, ["nomeEscritorio"], ["nomeEscritorio"])],
)
data class OcupacaoDiaria(
    val nomeEscritorio: String,
    val dataOcupacao: String,
    val quantidadeAtiva: Int,
)
