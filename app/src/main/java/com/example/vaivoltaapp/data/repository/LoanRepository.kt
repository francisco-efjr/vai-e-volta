package com.example.vaivoltaapp.data.repository

import androidx.room.withTransaction
import com.example.vaivoltaapp.data.AppClock
import com.example.vaivoltaapp.data.local.AppDatabase
import com.example.vaivoltaapp.data.local.LoanCard
import com.example.vaivoltaapp.data.local.LoanEntity
import com.example.vaivoltaapp.data.local.MessageEntity
import com.example.vaivoltaapp.data.local.ReviewEntity
import com.example.vaivoltaapp.data.sync.SyncGateway
import com.example.vaivoltaapp.domain.LoanAction
import com.example.vaivoltaapp.domain.LoanRules
import com.example.vaivoltaapp.domain.LoanStatus
import com.example.vaivoltaapp.domain.Role
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

/** Erro de regra de negócio com texto pronto para o usuário (o que houve + o que fazer). */
class LoanException(message: String) : Exception(message)

interface LoanRepository {
    fun loan(loanId: String): Flow<LoanCard?>
    fun borrowed(userId: String): Flow<List<LoanCard>>
    fun lent(userId: String): Flow<List<LoanCard>>
    fun pendingRequests(userId: String): Flow<Int>
    fun holdingLoans(itemId: String): Flow<List<LoanEntity>>
    fun openLoanFor(itemId: String, userId: String): Flow<LoanEntity?>
    fun messages(loanId: String): Flow<List<MessageEntity>>
    fun myReview(loanId: String, userId: String): Flow<ReviewEntity?>

    /** Cria o pedido. Lança [LoanException] se as datas forem inválidas ou já estiverem reservadas. */
    suspend fun request(itemId: String, borrowerId: String, startEpochDay: Long, endEpochDay: Long, message: String): String
    suspend fun perform(loanId: String, userId: String, action: LoanAction)
    suspend fun sendMessage(loanId: String, senderId: String, text: String)
    suspend fun review(loanId: String, authorId: String, rating: Int, comment: String)
}

class LocalLoanRepository @Inject constructor(
    private val db: AppDatabase,
    private val clock: AppClock,
    private val sync: SyncGateway,
) : LoanRepository {
    private val loans = db.loans()
    private val fmt = DateTimeFormatter.ofPattern("dd/MM", Locale.forLanguageTag("pt-BR"))

    override fun loan(loanId: String) = loans.observeCard(loanId)
    override fun borrowed(userId: String) = loans.observeBorrowed(userId)
    override fun lent(userId: String) = loans.observeLent(userId)
    override fun pendingRequests(userId: String) = loans.observePendingForOwner(userId)
    override fun holdingLoans(itemId: String) = loans.observeHolding(itemId)
    override fun openLoanFor(itemId: String, userId: String) = loans.observeOpenFor(itemId, userId)
    override fun messages(loanId: String) = db.messages().observe(loanId)
    override fun myReview(loanId: String, userId: String) = db.reviews().observeMine(loanId, userId)

    override suspend fun request(itemId: String, borrowerId: String, startEpochDay: Long, endEpochDay: Long, message: String): String {
        val loan = db.withTransaction {
            val item = db.items().get(itemId) ?: throw LoanException("Esse anúncio não existe mais.")
            if (!item.active) throw LoanException("Esse anúncio foi pausado pelo dono.")
            if (item.ownerId == borrowerId) throw LoanException("Você não pode pedir emprestado o seu próprio objeto.")
            if (startEpochDay < clock.todayEpochDay()) throw LoanException("A retirada não pode ser em uma data que já passou.")
            if (endEpochDay < startEpochDay) throw LoanException("A devolução precisa ser no dia da retirada ou depois.")
            val clash = loans.holding(itemId).firstOrNull { LoanRules.overlaps(startEpochDay, endEpochDay, it.startEpochDay, it.endEpochDay) }
            if (clash != null) {
                throw LoanException(
                    "O objeto já está reservado de ${day(clash.startEpochDay)} a ${day(clash.endEpochDay)}. Escolha outras datas."
                )
            }
            val now = clock.nowMillis()
            val entity = LoanEntity(
                id = "loan-" + UUID.randomUUID(), itemId = itemId, ownerId = item.ownerId, borrowerId = borrowerId,
                startEpochDay = startEpochDay, endEpochDay = endEpochDay, status = LoanStatus.REQUESTED,
                dailyPriceCents = item.dailyPriceCents, lateFeeCents = item.lateFeeCents, requestedAt = now,
            )
            loans.insert(entity)
            system(entity.id, borrowerId, "Pedido enviado", now)
            if (message.isNotBlank()) {
                db.messages().insert(MessageEntity(loanId = entity.id, senderId = borrowerId, text = message.trim(), sentAt = now + 1))
            }
            entity
        }
        sync.loanChanged(loan)
        return loan.id
    }

    override suspend fun perform(loanId: String, userId: String, action: LoanAction) {
        val updated = db.withTransaction {
            val loan = loans.get(loanId) ?: throw LoanException("Esse empréstimo não existe mais.")
            val role = when (userId) {
                loan.ownerId -> Role.OWNER
                loan.borrowerId -> Role.BORROWER
                else -> throw LoanException("Você não participa desse empréstimo.")
            }
            if (action !in LoanRules.allowedActions(loan.status, role)) {
                throw LoanException("Essa ação não está disponível agora. Atualize a tela e confira o status.")
            }
            val today = clock.todayEpochDay()
            if (action == LoanAction.APPROVE && loan.startEpochDay < today) {
                throw LoanException("A data de retirada já passou. Recuse este pedido; a pessoa pode pedir de novo com novas datas.")
            }
            if (action == LoanAction.HAND_OVER && loan.endEpochDay < today) {
                throw LoanException("A data de devolução já passou. Cancele e combine um novo pedido.")
            }
            if (action == LoanAction.APPROVE) {
                val clash = loans.holding(loan.itemId).firstOrNull {
                    it.id != loan.id && LoanRules.overlaps(loan.startEpochDay, loan.endEpochDay, it.startEpochDay, it.endEpochDay)
                }
                if (clash != null) {
                    throw LoanException("Você já aprovou outro pedido de ${day(clash.startEpochDay)} a ${day(clash.endEpochDay)}. Recuse este ou cancele o outro.")
                }
            }
            val now = clock.nowMillis()
            val next = LoanRules.next(loan.status, action)
            val changed = when (action) {
                LoanAction.APPROVE -> loan.copy(status = next, approvedAt = now)
                LoanAction.HAND_OVER -> loan.copy(status = next, handedOverAt = now)
                LoanAction.RETURN -> loan.copy(status = next, returnedAt = now, returnedEpochDay = clock.todayEpochDay(), closedAt = now)
                LoanAction.DECLINE, LoanAction.CANCEL -> loan.copy(status = next, closedAt = now)
            }
            loans.upsert(changed)
            system(loan.id, userId, systemText(action), now)
            changed
        }
        sync.loanChanged(updated)
    }

    override suspend fun sendMessage(loanId: String, senderId: String, text: String) {
        val body = text.trim()
        if (body.isEmpty()) return
        val loan = loans.get(loanId) ?: throw LoanException("Esse empréstimo não existe mais.")
        if (senderId != loan.ownerId && senderId != loan.borrowerId) throw LoanException("Você não participa dessa conversa.")
        db.messages().insert(MessageEntity(loanId = loanId, senderId = senderId, text = body.take(MAX_MESSAGE), sentAt = clock.nowMillis()))
    }

    override suspend fun review(loanId: String, authorId: String, rating: Int, comment: String) {
        require(rating in 1..5) { "Nota de 1 a 5" }
        val loan = loans.get(loanId) ?: throw LoanException("Esse empréstimo não existe mais.")
        if (loan.status != LoanStatus.RETURNED) throw LoanException("Dá para avaliar depois que o objeto for devolvido.")
        if (authorId != loan.borrowerId) throw LoanException("Quem avalia o objeto é quem pegou emprestado.")
        try {
            db.reviews().insert(
                ReviewEntity(loanId = loanId, itemId = loan.itemId, authorId = authorId, rating = rating, comment = comment.trim(), createdAt = clock.nowMillis())
            )
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            throw LoanException("Você já avaliou esse empréstimo.")
        }
    }

    private suspend fun system(loanId: String, by: String, text: String, at: Long) =
        db.messages().insert(MessageEntity(loanId = loanId, senderId = by, text = text, sentAt = at, system = true))

    private fun systemText(action: LoanAction) = when (action) {
        LoanAction.APPROVE -> "Pedido aprovado"
        LoanAction.DECLINE -> "Pedido recusado"
        LoanAction.CANCEL -> "Empréstimo cancelado"
        LoanAction.HAND_OVER -> "Objeto entregue"
        LoanAction.RETURN -> "Devolução confirmada"
    }

    private fun day(epochDay: Long) = LocalDate.ofEpochDay(epochDay).format(fmt)

    companion object {
        const val MAX_MESSAGE = 1000
    }
}
