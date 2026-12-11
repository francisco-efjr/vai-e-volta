package com.example.vaivoltaapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoanRulesTest {
    @Test fun `dono aprova ou recusa pedido, quem pediu so cancela`() {
        assertEquals(listOf(LoanAction.APPROVE, LoanAction.DECLINE), LoanRules.allowedActions(LoanStatus.REQUESTED, Role.OWNER))
        assertEquals(listOf(LoanAction.CANCEL), LoanRules.allowedActions(LoanStatus.REQUESTED, Role.BORROWER))
    }

    @Test fun `so o dono confirma entrega e devolucao`() {
        assertTrue(LoanAction.HAND_OVER in LoanRules.allowedActions(LoanStatus.APPROVED, Role.OWNER))
        assertFalse(LoanAction.HAND_OVER in LoanRules.allowedActions(LoanStatus.APPROVED, Role.BORROWER))
        assertEquals(listOf(LoanAction.RETURN), LoanRules.allowedActions(LoanStatus.ACTIVE, Role.OWNER))
        assertTrue(LoanRules.allowedActions(LoanStatus.ACTIVE, Role.BORROWER).isEmpty())
    }

    @Test fun `estados finais nao tem acoes`() {
        for (s in listOf(LoanStatus.RETURNED, LoanStatus.DECLINED, LoanStatus.CANCELLED)) for (r in Role.entries) {
            assertTrue("$s/$r", LoanRules.allowedActions(s, r).isEmpty())
        }
    }

    @Test fun `caminho feliz`() {
        var s = LoanStatus.REQUESTED
        s = LoanRules.next(s, LoanAction.APPROVE); assertEquals(LoanStatus.APPROVED, s)
        s = LoanRules.next(s, LoanAction.HAND_OVER); assertEquals(LoanStatus.ACTIVE, s)
        s = LoanRules.next(s, LoanAction.RETURN); assertEquals(LoanStatus.RETURNED, s)
    }

    @Test(expected = IllegalStateException::class)
    fun `nao devolve o que nao foi entregue`() { LoanRules.next(LoanStatus.APPROVED, LoanAction.RETURN) }

    @Test(expected = IllegalStateException::class)
    fun `nao cancela emprestimo em andamento`() { LoanRules.next(LoanStatus.ACTIVE, LoanAction.CANCEL) }

    @Test fun `toda acao permitida tem transicao valida`() {
        for (s in LoanStatus.entries) for (r in Role.entries) for (a in LoanRules.allowedActions(s, r)) LoanRules.next(s, a)
    }

    @Test fun `sobreposicao de datas inclui as pontas`() {
        assertTrue(LoanRules.overlaps(1, 5, 5, 9))
        assertTrue(LoanRules.overlaps(3, 4, 1, 9))
        assertFalse(LoanRules.overlaps(1, 4, 5, 9))
        assertFalse(LoanRules.overlaps(10, 12, 5, 9))
    }

    @Test fun `so aprovado e em andamento seguram datas`() {
        assertEquals(setOf(LoanStatus.APPROVED, LoanStatus.ACTIVE), LoanStatus.entries.filter { it.holdsDates }.toSet())
    }
}
