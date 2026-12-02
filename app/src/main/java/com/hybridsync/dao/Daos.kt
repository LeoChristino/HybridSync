package com.hybridsync.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hybridsync.model.Administrador
import com.hybridsync.model.Colaborador
import com.hybridsync.model.Equipe
import com.hybridsync.model.Escritorio
import com.hybridsync.model.Mesa
import com.hybridsync.model.OcupacaoDiaria
import com.hybridsync.model.Presenca
import com.hybridsync.model.Reserva

@Dao
interface DaoColaborador {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirEquipe(equipe: Equipe)

    @Query("SELECT nomeEquipe FROM equipe ORDER BY nomeEquipe")
    suspend fun equipes(): List<String>

    @Insert
    suspend fun inserir(colaborador: Colaborador)

    @Update
    suspend fun atualizar(colaborador: Colaborador)

    @Query("SELECT * FROM colaborador WHERE emailCorporativo = :email LIMIT 1")
    suspend fun porEmail(email: String): Colaborador?

    @Query("SELECT * FROM colaborador WHERE cpf = :cpf")
    suspend fun porCpf(cpf: String): Colaborador?

    @Query("SELECT * FROM colaborador ORDER BY nome")
    suspend fun todos(): List<Colaborador>

    @Query("SELECT COUNT(*) FROM colaborador")
    suspend fun total(): Int

    @Insert
    suspend fun inserirAdministrador(administrador: Administrador)

    @Query("SELECT COUNT(*) FROM administrador WHERE cpf = :cpf")
    suspend fun ehAdministrador(cpf: String): Int
}

@Dao
interface DaoEscritorio {
    @Insert
    suspend fun inserir(escritorio: Escritorio)

    @Insert
    suspend fun inserirMesas(mesas: List<Mesa>)

    @Query("SELECT * FROM escritorio WHERE nomeEscritorio = :nome")
    suspend fun buscar(nome: String): Escritorio?

    @Update
    suspend fun atualizar(escritorio: Escritorio)

    @Query("SELECT * FROM mesa WHERE nomeEscritorio = :nome ORDER BY posicaoY, posicaoX")
    suspend fun mesas(nome: String): List<Mesa>

    @Query("SELECT * FROM ocupacao_diaria WHERE nomeEscritorio = :nome AND dataOcupacao = :data")
    suspend fun ocupacao(nome: String, data: String): OcupacaoDiaria?

    @Query("SELECT * FROM ocupacao_diaria WHERE nomeEscritorio = :nome AND dataOcupacao BETWEEN :inicio AND :fim")
    suspend fun ocupacoes(nome: String, inicio: String, fim: String): List<OcupacaoDiaria>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun gravarOcupacao(ocupacao: OcupacaoDiaria)
}

@Dao
interface DaoReserva {
    @Insert
    suspend fun inserir(reserva: Reserva)

    @Update
    suspend fun atualizar(reserva: Reserva)

    @Query("SELECT * FROM reserva WHERE cpf = :cpf AND dataReserva = :data")
    suspend fun buscar(cpf: String, data: String): Reserva?

    @Query("SELECT * FROM reserva WHERE nomeEscritorio = :escritorio AND dataReserva = :data AND status = 'ATIVA'")
    suspend fun ativasNoDia(escritorio: String, data: String): List<Reserva>

    @Query("SELECT COUNT(*) FROM reserva WHERE nomeEscritorio = :escritorio AND dataReserva = :data AND status = 'ATIVA'")
    suspend fun contarAtivas(escritorio: String, data: String): Int

    @Query("SELECT * FROM reserva WHERE cpf = :cpf AND status = 'ATIVA' AND dataReserva >= :desde ORDER BY dataReserva")
    suspend fun ativasDoColaborador(cpf: String, desde: String): List<Reserva>

    @Query("SELECT * FROM reserva WHERE status = 'ATIVA' AND dataReserva BETWEEN :inicio AND :fim")
    suspend fun ativasNoPeriodo(inicio: String, fim: String): List<Reserva>
}

@Dao
interface DaoPresenca {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun gravar(presenca: Presenca)

    @Query("SELECT * FROM presenca WHERE cpf = :cpf AND dataPresenca = :data")
    suspend fun buscar(cpf: String, data: String): Presenca?

    @Query("SELECT * FROM presenca WHERE status = 'PREVISTA' AND dataPresenca BETWEEN :inicio AND :fim ORDER BY dataPresenca")
    suspend fun previstasNoPeriodo(inicio: String, fim: String): List<Presenca>
}
