package com.example.vaivoltaapp.domain

import java.text.NumberFormat
import java.util.Locale

/**
 * Cálculo do valor de um empréstimo. Dinheiro sempre em centavos (Long), nunca Double.
 *
 * - Diárias: do dia da retirada ao dia combinado de devolução, contando os dois (mínimo 1).
 * - Atraso: dias depois da data combinada até a devolução real (ou até hoje, se ainda está com a pessoa).
 * - Multa: [lateFeeCents] por dia de atraso.
 */
data class LoanQuote(
    val days: Int,
    val dailyPriceCents: Long,
    val rentalCents: Long,
    val lateDays: Int,
    val lateFeeCents: Long,
    val fineCents: Long,
) {
    val totalCents: Long get() = rentalCents + fineCents
}

object LoanPricing {
    fun rentalDays(startEpochDay: Long, endEpochDay: Long): Int {
        require(endEpochDay >= startEpochDay) { "A devolução não pode ser antes da retirada" }
        return (endEpochDay - startEpochDay + 1).toInt()
    }

    fun lateDays(endEpochDay: Long, returnedOrTodayEpochDay: Long): Int =
        (returnedOrTodayEpochDay - endEpochDay).coerceAtLeast(0).toInt()

    fun quote(
        startEpochDay: Long,
        endEpochDay: Long,
        dailyPriceCents: Long,
        lateFeeCents: Long,
        returnedOrTodayEpochDay: Long? = null,
    ): LoanQuote {
        val days = rentalDays(startEpochDay, endEpochDay)
        val late = returnedOrTodayEpochDay?.let { lateDays(endEpochDay, it) } ?: 0
        return LoanQuote(
            days = days,
            dailyPriceCents = dailyPriceCents,
            rentalCents = days * dailyPriceCents,
            lateDays = late,
            lateFeeCents = lateFeeCents,
            fineCents = late * lateFeeCents,
        )
    }
}

private val brl: NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))

/** 1500 → "R$ 15,00" (com espaço não separável, como o Locale gera). */
fun Long.formatBrl(): String = brl.format(this / 100.0)

/** Maior valor aceito num campo de preço: R$ 10.000,00. */
const val MAX_PRICE_CENTS = 1_000_000L

/**
 * "15", "15,5", "15,50", "R$ 1.234,56" → centavos. Null se inválido, negativo ou acima de [MAX_PRICE_CENTS].
 * Sem vírgula, um único ponto com até 2 dígitos depois é decimal ("15.50" do teclado numérico);
 * com 3 dígitos depois é milhar ("1.234").
 */
fun parseBrlToCents(input: String): Long? {
    var clean = input.replace("R$", "").replace(" ", "").replace("\u00A0", "").replace("\u202F", "")
    if (clean.isBlank()) return null
    clean = if (',' in clean) {
        clean.replace(".", "").replace(",", ".")
    } else {
        val dots = clean.count { it == '.' }
        if (dots == 1 && clean.substringAfter('.').length <= 2) clean else clean.replace(".", "")
    }
    val value = clean.toBigDecimalOrNull() ?: return null
    if (value.signum() < 0 || value.scale() > 2) return null
    if (value > java.math.BigDecimal(MAX_PRICE_CENTS).movePointLeft(2)) return null
    return value.movePointRight(2).toLong()
}
