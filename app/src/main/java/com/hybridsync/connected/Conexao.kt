package com.hybridsync.connected

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hybridsync.dao.DaoColaborador
import com.hybridsync.dao.DaoEscritorio
import com.hybridsync.dao.DaoPresenca
import com.hybridsync.dao.DaoReserva
import com.hybridsync.model.Administrador
import com.hybridsync.model.Colaborador
import com.hybridsync.model.Equipe
import com.hybridsync.model.Escritorio
import com.hybridsync.model.Mesa
import com.hybridsync.model.OcupacaoDiaria
import com.hybridsync.model.Presenca
import com.hybridsync.model.Reserva

@Database(
    entities = [
        Equipe::class, Colaborador::class, Administrador::class, Escritorio::class,
        Mesa::class, Presenca::class, Reserva::class, OcupacaoDiaria::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class BancoDeDados : RoomDatabase() {
    abstract fun colaboradores(): DaoColaborador
    abstract fun escritorios(): DaoEscritorio
    abstract fun reservas(): DaoReserva
    abstract fun presencas(): DaoPresenca
}

object Conexao {
    private var instancia: BancoDeDados? = null

    fun obter(context: Context): BancoDeDados {
        if (instancia == null) {
            instancia = Room.databaseBuilder(context.applicationContext, BancoDeDados::class.java, "hybridsync.db")
                .build()
        }
        return instancia!!
    }
}
