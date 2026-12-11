package com.example.vaivoltaapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoanPricingTest {
    @Test fun `mesmo dia conta uma diaria`() = assertEquals(1, LoanPricing.rentalDays(100, 100))

    @Test fun `conta retirada e devolucao`() = assertEquals(4, LoanPricing.rentalDays(100, 103))

    @Test(expected = IllegalArgumentException::class)
    fun `devolucao antes da retirada e invalida`() { LoanPricing.rentalDays(10, 9) }

    @Test fun `sem atraso nao tem multa`() {
        val q = LoanPricing.quote(100, 103, 2500, 1000, returnedOrTodayEpochDay = 103)
        assertEquals(0, q.lateDays)
        assertEquals(10_000, q.totalCents)
    }

    @Test fun `atraso cobra multa por dia`() {
        // Caso da semente: serra de R$ 18/dia, 9 diárias, 2 dias de atraso a R$ 6.
        val q = LoanPricing.quote(0, 8, 1800, 600, returnedOrTodayEpochDay = 10)
        assertEquals(9, q.days)
        assertEquals(16_200, q.rentalCents)
        assertEquals(2, q.lateDays)
        assertEquals(1_200, q.fineCents)
        assertEquals(17_400, q.totalCents)
    }

    @Test fun `devolver antes do prazo nao gera desconto nem multa negativa`() {
        assertEquals(0, LoanPricing.quote(0, 8, 1800, 600, returnedOrTodayEpochDay = 3).fineCents)
    }

    @Test fun `parse de valores em reais`() {
        assertEquals(1500L, parseBrlToCents("15"))
        assertEquals(1550L, parseBrlToCents("15,5"))
        assertEquals(1550L, parseBrlToCents("15,50"))
        assertEquals(123456L, parseBrlToCents("1.234,56"))
        assertEquals(0L, parseBrlToCents("0"))
        assertNull(parseBrlToCents(""))
        assertNull(parseBrlToCents("-3"))
        assertNull(parseBrlToCents("1,234"))
        assertNull(parseBrlToCents("abc"))
    }

    @Test fun `ponto do teclado numerico vale como virgula`() {
        // Muitos teclados decimais só têm ".": "15.50" é R$ 15,50, não R$ 1.550,00.
        assertEquals(1550L, parseBrlToCents("15.50"))
        assertEquals(1550L, parseBrlToCents("15.5"))
        assertEquals(123400L, parseBrlToCents("1.234")) // 3 dígitos depois do ponto: milhar
        assertEquals(123456L, parseBrlToCents("1.234,56"))
    }

    @Test fun `valor absurdo e recusado`() {
        assertEquals(1_000_000L, parseBrlToCents("10.000,00"))
        assertNull(parseBrlToCents("10.000,01"))
        assertNull(parseBrlToCents("99999999999999999999"))
    }

    @Test fun `formata em reais`() = assertEquals("R$ 15,00", 1500L.formatBrl())
}
