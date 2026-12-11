package com.example.vaivoltaapp.data.local

import androidx.room.withTransaction
import com.example.vaivoltaapp.data.AppClock
import com.example.vaivoltaapp.domain.LoanStatus
import com.example.vaivoltaapp.domain.PasswordHasher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dados de exemplo (fictícios) gravados na primeira abertura. São os mesmos objetos do mock de 2021,
 * agora com empréstimos em todos os estados para dar para testar o fluxo inteiro sem rede.
 */
@Singleton
class SeedData @Inject constructor(private val db: AppDatabase, private val clock: AppClock) {

    private val mutex = Mutex()

    /** Idempotente e serializado: o app e o botão "Conta Demo" podem chamar ao mesmo tempo. */
    suspend fun seedIfEmpty() = mutex.withLock {
        if (db.users().count() > 0) return@withLock
        db.withTransaction { seed() }
    }

    private suspend fun seed() {
        val now = clock.nowMillis()
        val today = clock.todayEpochDay()
        val day = 86_400_000L

        db.categories().upsert(
            listOf(
                CategoryEntity(CAT_TOOLS, "Ferramentas", "tools", 0),
                CategoryEntity(CAT_ELECTRONICS, "Eletrônicos", "electronics", 1),
                CategoryEntity(CAT_SPORTS, "Esportes e lazer", "sports", 2),
                CategoryEntity(CAT_BOOKS, "Livros", "books", 3),
                CategoryEntity(CAT_PARTY, "Festas e eventos", "party", 4),
                CategoryEntity(CAT_KIDS, "Infantil", "kids", 5),
            )
        )

        fun user(id: String, name: String, email: String, phone: String, city: String, bio: String, password: String): UserEntity {
            val salt = PasswordHasher.newSalt()
            return UserEntity(id, name, email, phone, city, bio, null, PasswordHasher.hash(password, salt), salt, now - 300 * day)
        }
        db.users().insert(user(DEMO_USER_ID, "Alex Rocha", DEMO_EMAIL, "(81) 99999-0001", "Recife, PE", "Conta de demonstração do Vai&Volta.", DEMO_PASSWORD))
        db.users().insert(user(MARIA_ID, "Maria Souza", "maria@vaievolta.dev", "(81) 99999-0002", "Recife, PE", "Empresto o que estiver parado em casa.", "maria-${now}"))
        db.users().insert(user(JOAO_ID, "João Lima", "joao@vaievolta.dev", "(81) 99999-0003", "Olinda, PE", "", "joao-${now}"))

        fun item(id: String, owner: String, cat: String, title: String, desc: String, daily: Long, fee: Long, ageDays: Int, city: String = "Recife, PE") =
            ItemEntity(id, owner, cat, title, desc, daily, fee, emptyList(), city, true, (ageDays * 3) % 40, now - ageDays * day)

        listOf(
            item("item-01", MARIA_ID, CAT_TOOLS, "Furadeira Bosch", "Furadeira de impacto 650 W. Acompanha maleta e jogo de brocas para madeira, metal e concreto.", 1500, 500, 10),
            item("item-02", MARIA_ID, CAT_TOOLS, "Escada de alumínio", "Escada de 7 degraus, aguenta até 120 kg. Dobrável, cabe no porta-malas.", 1000, 300, 8),
            item("item-03", MARIA_ID, CAT_ELECTRONICS, "Caixa de som JBL", "Caixa bluetooth à prova d'água, bateria para 12 horas.", 2000, 800, 6),
            item("item-04", JOAO_ID, CAT_ELECTRONICS, "Projetor Epson", "Projetor de 3000 lumens com cabo HDMI e controle.", 4500, 1500, 5, "Olinda, PE"),
            item("item-05", JOAO_ID, CAT_SPORTS, "Bicicleta aro 29", "Mountain bike de 21 marchas. Vai com capacete e cadeado.", 3000, 1000, 4, "Olinda, PE"),
            item("item-06", MARIA_ID, CAT_BOOKS, "Box Harry Potter", "Coleção completa com os 7 livros, capa dura.", 500, 200, 3),
            item("item-07", DEMO_USER_ID, CAT_SPORTS, "Barraca de camping", "Barraca para 4 pessoas, impermeável, com sobreteto.", 2500, 1000, 7),
            item("item-08", DEMO_USER_ID, CAT_ELECTRONICS, "Notebook Dell", "Notebook i5 com 8 GB de RAM e carregador.", 6000, 2000, 20),
            item("item-09", MARIA_ID, CAT_TOOLS, "Serra tico-tico", "Serra elétrica de 500 W com 3 lâminas.", 1800, 600, 15),
            item("item-10", MARIA_ID, CAT_SPORTS, "Prancha de surf", "Prancha 6'2\" com quilhas e leash.", 3500, 1200, 40),
            item("item-11", JOAO_ID, CAT_PARTY, "Kit de mesas e cadeiras", "4 mesas dobráveis e 16 cadeiras de plástico.", 8000, 2500, 2, "Olinda, PE"),
            item("item-12", JOAO_ID, CAT_KIDS, "Carrinho de bebê", "Carrinho reclinável com capota, até 15 kg.", 2200, 700, 1, "Olinda, PE"),
        ).forEach { db.items().upsert(it) }

        fun loan(id: String, itemId: String, owner: String, borrower: String, start: Long, end: Long, status: LoanStatus, daily: Long, fee: Long, requestedDaysAgo: Int) =
            LoanEntity(
                id = id, itemId = itemId, ownerId = owner, borrowerId = borrower,
                startEpochDay = start, endEpochDay = end, status = status, dailyPriceCents = daily, lateFeeCents = fee,
                requestedAt = now - requestedDaysAgo * day,
                approvedAt = if (status != LoanStatus.REQUESTED) now - (requestedDaysAgo - 1) * day else null,
                handedOverAt = if (status == LoanStatus.ACTIVE || status == LoanStatus.RETURNED) start * day + 15 * HOUR else null,
                returnedAt = if (status == LoanStatus.RETURNED) end * day + 15 * HOUR else null,
                returnedEpochDay = if (status == LoanStatus.RETURNED) end else null,
                closedAt = if (status == LoanStatus.RETURNED) end * day + 15 * HOUR else null,
            )

        // Você emprestou o notebook para a Maria (em andamento, no prazo).
        db.loans().insert(loan("loan-01", "item-08", DEMO_USER_ID, MARIA_ID, today - 5, today + 2, LoanStatus.ACTIVE, 6000, 2000, 7))
        // Você está com a serra da Maria, 2 dias atrasado: mostra a multa.
        db.loans().insert(loan("loan-02", "item-09", MARIA_ID, DEMO_USER_ID, today - 10, today - 2, LoanStatus.ACTIVE, 1800, 600, 12))
        // Prancha devolvida: dá para avaliar.
        db.loans().insert(loan("loan-03", "item-10", MARIA_ID, DEMO_USER_ID, today - 40, today - 35, LoanStatus.RETURNED, 3500, 1200, 42))
        // João pediu sua barraca: você aprova ou recusa.
        db.loans().insert(loan("loan-04", "item-07", DEMO_USER_ID, JOAO_ID, today + 3, today + 6, LoanStatus.REQUESTED, 2500, 1000, 0))
        // Maria aprovou a caixa de som: falta a retirada.
        db.loans().insert(loan("loan-05", "item-03", MARIA_ID, DEMO_USER_ID, today + 1, today + 2, LoanStatus.APPROVED, 2000, 800, 1))

        suspend fun msg(loan: String, from: String, text: String, minutesAgo: Long, system: Boolean = false) =
            db.messages().insert(MessageEntity(loanId = loan, senderId = from, text = text, sentAt = now - minutesAgo * 60_000, system = system))
        msg("loan-01", MARIA_ID, "Oi! Posso buscar o notebook hoje às 18h?", 7 * 24 * 60)
        msg("loan-01", DEMO_USER_ID, "Pode sim, deixo na portaria.", 7 * 24 * 60 - 30)
        msg("loan-02", MARIA_ID, "A serra já devia ter voltado. Consegue devolver amanhã?", 60)
        msg("loan-04", JOAO_ID, "Oi! Queria a barraca para um acampamento no fim de semana.", 20)
        msg("loan-05", MARIA_ID, "Aprovado! Combinamos a retirada amanhã de manhã?", 90)

        db.reviews().insert(ReviewEntity(loanId = "seed-r1", itemId = "item-01", authorId = JOAO_ID, rating = 5, comment = "Furadeira ótima, veio com todas as brocas.", createdAt = now - 20 * day))
        db.reviews().insert(ReviewEntity(loanId = "seed-r2", itemId = "item-03", authorId = JOAO_ID, rating = 4, comment = "Som alto e bateria boa.", createdAt = now - 12 * day))
        db.reviews().insert(ReviewEntity(loanId = "seed-r3", itemId = "item-05", authorId = MARIA_ID, rating = 5, comment = "Bike muito bem cuidada.", createdAt = now - 9 * day))

        db.items().addFavorite(FavoriteEntity(DEMO_USER_ID, "item-04", now - day))
    }

    companion object {
        private const val HOUR = 3_600_000L
        const val DEMO_USER_ID = "u-demo"
        const val DEMO_EMAIL = "demo@vaievolta.dev"
        /** Senha fictícia da conta demo local (só existe no banco do aparelho). */
        const val DEMO_PASSWORD = "vaievolta123"
        const val MARIA_ID = "u-maria"
        const val JOAO_ID = "u-joao"
        const val CAT_TOOLS = "cat-tools"
        const val CAT_ELECTRONICS = "cat-electronics"
        const val CAT_SPORTS = "cat-sports"
        const val CAT_BOOKS = "cat-books"
        const val CAT_PARTY = "cat-party"
        const val CAT_KIDS = "cat-kids"
    }
}
