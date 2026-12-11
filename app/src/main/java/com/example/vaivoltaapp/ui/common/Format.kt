package com.example.vaivoltaapp.ui.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr: Locale = Locale.forLanguageTag("pt-BR")
private val shortDate = DateTimeFormatter.ofPattern("dd/MM", ptBr)
private val longDate = DateTimeFormatter.ofPattern("d 'de' MMMM", ptBr)
private val dateTime = DateTimeFormatter.ofPattern("dd/MM 'às' HH:mm", ptBr)
private val time = DateTimeFormatter.ofPattern("HH:mm", ptBr)

fun Long.epochDayShort(): String = LocalDate.ofEpochDay(this).format(shortDate)
fun Long.epochDayLong(): String = LocalDate.ofEpochDay(this).format(longDate)
fun dateRange(start: Long, end: Long): String =
    if (start == end) start.epochDayLong() else "${start.epochDayShort()} a ${end.epochDayShort()}"

fun Long.millisDateTime(): String = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).format(dateTime)
fun Long.millisTime(): String = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).format(time)

fun String.firstName(): String = trim().substringBefore(' ')
fun String.initials(): String = trim().split(' ').filter { it.isNotBlank() }.let { parts ->
    (parts.firstOrNull()?.take(1).orEmpty() + if (parts.size > 1) parts.last().take(1) else "").uppercase(ptBr)
}

fun plural(n: Int, one: String, many: String) = if (n == 1) "$n $one" else "$n $many"
