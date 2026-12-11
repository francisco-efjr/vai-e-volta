package com.example.vaivoltaapp.domain

/**
 * Ciclo de vida de um empréstimo. Substitui os códigos 0–4 do app de 2021
 * (Publicado, Aguardando Aprovação, Atribuído, Devolvido, Cancelado).
 *
 * REQUESTED → APPROVED → ACTIVE → RETURNED
 *          ↘ DECLINED  ↘ CANCELLED
 */
enum class LoanStatus {
    REQUESTED, APPROVED, ACTIVE, RETURNED, DECLINED, CANCELLED;

    val isOpen: Boolean get() = this == REQUESTED || this == APPROVED || this == ACTIVE
    /** Bloqueia o calendário do objeto. */
    val holdsDates: Boolean get() = this == APPROVED || this == ACTIVE
}

enum class LoanAction { APPROVE, DECLINE, CANCEL, HAND_OVER, RETURN }

enum class Role { OWNER, BORROWER }

object LoanRules {
    /** Ações que cada papel pode tomar em cada estado. Única fonte da regra, usada pela UI e pelo repositório. */
    fun allowedActions(status: LoanStatus, role: Role): List<LoanAction> = when (status) {
        LoanStatus.REQUESTED -> if (role == Role.OWNER) listOf(LoanAction.APPROVE, LoanAction.DECLINE) else listOf(LoanAction.CANCEL)
        LoanStatus.APPROVED -> if (role == Role.OWNER) listOf(LoanAction.HAND_OVER, LoanAction.CANCEL) else listOf(LoanAction.CANCEL)
        LoanStatus.ACTIVE -> if (role == Role.OWNER) listOf(LoanAction.RETURN) else emptyList()
        LoanStatus.RETURNED, LoanStatus.DECLINED, LoanStatus.CANCELLED -> emptyList()
    }

    fun next(status: LoanStatus, action: LoanAction): LoanStatus = when (action) {
        LoanAction.APPROVE -> LoanStatus.APPROVED.takeIf { status == LoanStatus.REQUESTED }
        LoanAction.DECLINE -> LoanStatus.DECLINED.takeIf { status == LoanStatus.REQUESTED }
        LoanAction.CANCEL -> LoanStatus.CANCELLED.takeIf { status == LoanStatus.REQUESTED || status == LoanStatus.APPROVED }
        LoanAction.HAND_OVER -> LoanStatus.ACTIVE.takeIf { status == LoanStatus.APPROVED }
        LoanAction.RETURN -> LoanStatus.RETURNED.takeIf { status == LoanStatus.ACTIVE }
    } ?: throw IllegalStateException("Ação $action não vale para empréstimo $status")

    /** Dois intervalos fechados [a1,a2] e [b1,b2] (epochDay) se cruzam? */
    fun overlaps(a1: Long, a2: Long, b1: Long, b2: Long): Boolean = a1 <= b2 && b1 <= a2
}
