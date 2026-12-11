package com.example.vaivoltaapp.ui

import com.example.vaivoltaapp.data.local.LoanCard
import com.example.vaivoltaapp.data.local.LoanEntity
import com.example.vaivoltaapp.domain.LoanStatus
import com.example.vaivoltaapp.ui.home.HomeViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeAttentionTest {
    private fun card(id: String, status: LoanStatus, end: Long) = LoanCard(
        LoanEntity(id, "item", "owner", "me", end - 3, end, status, 1000, 500, 0),
        "Serra", emptyList(), "tools", "Maria Souza", "", "João Lima", "", 0,
    )

    @Test fun `atrasado vem primeiro e e urgente`() {
        val today = 100L
        val list = HomeViewModel.attentionFor(
            lent = listOf(card("pedido", LoanStatus.REQUESTED, 110)),
            borrowed = listOf(card("ok", LoanStatus.ACTIVE, 105), card("late", LoanStatus.ACTIVE, 98)),
            today = today,
        )
        assertEquals(listOf("late", "pedido"), list.map { it.loanId })
        assertTrue(list.first().urgent)
        assertTrue(list.first().detail.startsWith("Atrasado há 2 dias"))
    }

    @Test fun `ultimo dia avisa sem ser urgente`() {
        val list = HomeViewModel.attentionFor(emptyList(), listOf(card("hoje", LoanStatus.ACTIVE, 100)), 100)
        assertEquals("Devolva Serra hoje", list.single().title)
    }
}
