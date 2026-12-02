package com.hybridsync.controller

import com.hybridsync.connected.BancoDeDados
import com.hybridsync.model.Colaborador
import com.hybridsync.model.Estatisticas
import com.hybridsync.model.Resultado
import com.hybridsync.model.StatusPresenca
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

class ControllerColaborador(private val banco: BancoDeDados) {
    private val dao get() = banco.colaboradores()
    private val formatoEmail = Regex("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")

    suspend fun autenticar(email: String, senha: String): Colaborador? = withContext(Dispatchers.Default) {
        val colaborador = dao.porEmail(email.trim().lowercase())
        if (colaborador != null && Senhas.confere(senha, colaborador.senhaHash)) colaborador else null
    }

    suspend fun cadastrar(nome: String, cpf: String, email: String, senha: String, equipe: String): Resultado =
        withContext(Dispatchers.Default) {
            val cpfLimpo = cpf.filter { it.isDigit() }
            val emailLimpo = email.trim().lowercase()
            if (nome.isBlank()) return@withContext Resultado.Erro("Informe o nome.")
            if (cpfLimpo.length != 11) return@withContext Resultado.Erro("O CPF deve ter 11 dígitos.")
            if (!formatoEmail.matches(emailLimpo)) return@withContext Resultado.Erro("Informe um e-mail válido.")
            if (senha.length < 6) return@withContext Resultado.Erro("A senha deve ter pelo menos 6 caracteres.")
            if (equipe.isBlank()) return@withContext Resultado.Erro("Escolha a equipe.")
            if (dao.porCpf(cpfLimpo) != null) return@withContext Resultado.Erro("CPF já cadastrado.")
            if (dao.porEmail(emailLimpo) != null) return@withContext Resultado.Erro("E-mail já cadastrado.")
            dao.inserir(Colaborador(cpfLimpo, nome.trim(), emailLimpo, Senhas.gerarHash(senha), equipe))
            Resultado.Ok
        }

    suspend fun atualizar(cpf: String, nome: String, equipe: String, novaSenha: String): Resultado =
        withContext(Dispatchers.Default) {
            val atual = dao.porCpf(cpf)
            if (atual == null) return@withContext Resultado.Erro("Colaborador não encontrado.")
            if (nome.isBlank()) return@withContext Resultado.Erro("Informe o nome.")
            if (novaSenha.isNotEmpty() && novaSenha.length < 6) {
                return@withContext Resultado.Erro("A senha deve ter pelo menos 6 caracteres.")
            }
            var hash = atual.senhaHash
            if (novaSenha.isNotEmpty()) hash = Senhas.gerarHash(novaSenha)
            dao.atualizar(atual.copy(nome = nome.trim(), nomeEquipe = equipe, senhaHash = hash))
            Resultado.Ok
        }

    suspend fun buscar(cpf: String): Colaborador? = dao.porCpf(cpf)

    suspend fun equipes(): List<String> = dao.equipes()

    suspend fun ehAdministrador(cpf: String): Boolean = dao.ehAdministrador(cpf) > 0

    suspend fun estatisticas(cpf: String): Estatisticas {
        val mes = YearMonth.now()
        val reservas = banco.reservas().ativasDoColaborador(cpf, LocalDate.now().toString()).size
        val dias = banco.presencas()
            .previstasNoPeriodo(mes.atDay(1).toString(), mes.atEndOfMonth().toString())
            .count { it.cpf == cpf && it.status == StatusPresenca.PREVISTA }
        return Estatisticas(reservas, dias)
    }
}
