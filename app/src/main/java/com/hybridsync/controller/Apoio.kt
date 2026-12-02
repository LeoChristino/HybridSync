package com.hybridsync.controller

import java.security.MessageDigest
import java.security.SecureRandom
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

fun ehDiaUtil(data: LocalDate): Boolean =
    data.dayOfWeek != DayOfWeek.SATURDAY && data.dayOfWeek != DayOfWeek.SUNDAY

object Senhas {
    private const val ITERACOES = 10_000

    private fun derivar(senha: String, sal: ByteArray, iteracoes: Int): ByteArray =
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(PBEKeySpec(senha.toCharArray(), sal, iteracoes, 256))
            .encoded

    fun gerarHash(senha: String): String {
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val encoder = Base64.getEncoder()
        return "$ITERACOES:${encoder.encodeToString(sal)}:${encoder.encodeToString(derivar(senha, sal, ITERACOES))}"
    }

    fun confere(senha: String, hash: String): Boolean {
        val (iteracoes, sal, esperado) = hash.split(":")
        val decoder = Base64.getDecoder()
        return MessageDigest.isEqual(
            derivar(senha, decoder.decode(sal), iteracoes.toInt()),
            decoder.decode(esperado),
        )
    }
}
