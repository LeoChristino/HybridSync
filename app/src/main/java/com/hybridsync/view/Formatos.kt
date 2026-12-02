package com.hybridsync.view

import com.hybridsync.controller.ehDiaUtil
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr = Locale.forLanguageTag("pt-BR")

fun diaMes(data: LocalDate): String = data.format(DateTimeFormatter.ofPattern("dd/MM", ptBr))

fun dataCompleta(data: LocalDate): String = data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", ptBr))

fun dataPorExtenso(data: LocalDate): String =
    data.format(DateTimeFormatter.ofPattern("EEEE, dd/MM", ptBr)).replaceFirstChar { it.uppercase() }

fun nomeDoMes(mes: YearMonth): String =
    mes.format(DateTimeFormatter.ofPattern("MMMM yyyy", ptBr)).replaceFirstChar { it.uppercase() }

fun proximosDiasUteis(quantidade: Int): List<LocalDate> =
    generateSequence(LocalDate.now()) { it.plusDays(1) }.filter { ehDiaUtil(it) }.take(quantidade).toList()
