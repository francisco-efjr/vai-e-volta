package com.example.vaivoltaapp.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.vaivoltaapp.data.local.AppDatabase
import com.example.vaivoltaapp.data.local.ItemEntity
import com.example.vaivoltaapp.data.local.LoanEntity
import com.example.vaivoltaapp.data.local.SeedData
import com.example.vaivoltaapp.data.repository.LoanException
import com.example.vaivoltaapp.data.repository.LocalItemRepository
import com.example.vaivoltaapp.data.repository.LocalLoanRepository
import com.example.vaivoltaapp.data.sync.SyncGateway
import com.example.vaivoltaapp.domain.LoanAction
import com.example.vaivoltaapp.domain.LoanStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

private class FixedClock(var today: Long) : AppClock {
    override fun nowMillis() = today * 86_400_000L
    override fun todayEpochDay() = today
}

private class RecordingSync : SyncGateway {
    val loans = mutableListOf<LoanEntity>()
    override suspend fun itemChanged(item: ItemEntity) {}
    override suspend fun loanChanged(loan: LoanEntity) { loans += loan }
}

/** Regras do fluxo de empréstimo contra um Room real (em memória), com a mesma semente do app. */
@RunWith(AndroidJUnit4::class)
class LoanRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: LocalLoanRepository
    private val clock = FixedClock(20_000)
    private val sync = RecordingSync()
    private val demo = SeedData.DEMO_USER_ID
    private val maria = SeedData.MARIA_ID
    private val joao = SeedData.JOAO_ID

    @Before fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java).build()
        SeedData(db, clock).seedIfEmpty()
        repo = LocalLoanRepository(db, clock, sync)
    }

    @After fun tearDown() = db.close()

    private suspend fun expectError(contains: String, block: suspend () -> Unit) {
        try { block(); fail("Esperava LoanException") } catch (e: LoanException) { assertTrue(e.message, e.message!!.contains(contains)) }
    }

    @Test fun pedido_congela_preco_e_gera_mensagens() = runBlocking {
        val id = repo.request("item-01", demo, clock.today + 1, clock.today + 3, "Preciso para uma reforma")
        val loan = db.loans().get(id)!!
        assertEquals(LoanStatus.REQUESTED, loan.status)
        assertEquals(1500L, loan.dailyPriceCents)
        assertEquals(maria, loan.ownerId)
        val msgs = repo.messages(id).first()
        assertEquals(listOf(true, false), msgs.map { it.system })
        assertEquals(id, sync.loans.single().id)
    }

    @Test fun nao_pede_o_proprio_objeto_nem_data_passada() = runBlocking {
        expectError("próprio") { repo.request("item-07", demo, clock.today + 1, clock.today + 2, "") }
        expectError("já passou") { repo.request("item-01", demo, clock.today - 1, clock.today + 2, "") }
        expectError("depois") { repo.request("item-01", demo, clock.today + 3, clock.today + 2, "") }
    }

    @Test fun bloqueia_datas_ja_reservadas() = runBlocking {
        // Semente: caixa de som (item-03) aprovada de hoje+1 a hoje+2.
        expectError("já está reservado") { repo.request("item-03", joao, clock.today + 2, clock.today + 5, "") }
        repo.request("item-03", joao, clock.today + 3, clock.today + 5, "") // logo depois: ok
        Unit
    }

    @Test fun fluxo_completo_com_multa() = runBlocking {
        val id = repo.request("item-01", demo, clock.today, clock.today + 2, "")
        expectError("não está disponível") { repo.perform(id, demo, LoanAction.APPROVE) } // quem pediu não aprova
        repo.perform(id, maria, LoanAction.APPROVE)
        repo.perform(id, maria, LoanAction.HAND_OVER)
        clock.today += 5 // devolveu 3 dias depois do combinado
        repo.perform(id, maria, LoanAction.RETURN)
        val loan = db.loans().get(id)!!
        assertEquals(LoanStatus.RETURNED, loan.status)
        assertEquals(clock.today, loan.returnedEpochDay)
        repo.review(id, demo, 5, "Ótima")
        expectError("já avaliou") { repo.review(id, demo, 4, "De novo") }
        assertEquals(listOf(LoanStatus.REQUESTED, LoanStatus.APPROVED, LoanStatus.ACTIVE, LoanStatus.RETURNED), sync.loans.map { it.status })
    }

    @Test fun nao_aprova_dois_pedidos_no_mesmo_periodo() = runBlocking {
        val a = repo.request("item-02", demo, clock.today + 1, clock.today + 4, "")
        val b = repo.request("item-02", joao, clock.today + 3, clock.today + 6, "")
        repo.perform(a, maria, LoanAction.APPROVE)
        expectError("já aprovou outro pedido") { repo.perform(b, maria, LoanAction.APPROVE) }
        repo.perform(b, maria, LoanAction.DECLINE)
        assertEquals(LoanStatus.DECLINED, db.loans().get(b)!!.status)
    }

    @Test fun semente_concorrente_nao_duplica() = runBlocking {
        val fresh = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java).build()
        val seed = SeedData(fresh, clock)
        kotlinx.coroutines.coroutineScope { repeat(4) { launch(kotlinx.coroutines.Dispatchers.IO) { seed.seedIfEmpty() } } }
        assertEquals(3, fresh.users().count())
        fresh.close()
    }

    @Test fun nao_aprova_nem_entrega_com_data_vencida() = runBlocking {
        val a = repo.request("item-01", demo, clock.today, clock.today + 1, "")
        val b = repo.request("item-02", demo, clock.today + 1, clock.today + 2, "")
        repo.perform(b, maria, LoanAction.APPROVE)
        clock.today += 1 // o início de "a" ficou no passado
        expectError("já passou") { repo.perform(a, maria, LoanAction.APPROVE) }
        repo.perform(a, maria, LoanAction.DECLINE) // recusar continua possível
        clock.today += 2 // o fim de "b" ficou no passado
        expectError("já passou") { repo.perform(b, maria, LoanAction.HAND_OVER) }
        repo.perform(b, maria, LoanAction.CANCEL)
        Unit
    }

    @Test fun so_o_dono_pausa_o_anuncio() = runBlocking {
        val items = LocalItemRepository(db.items(), db.categories(), db.reviews(), clock, sync)
        try { items.setActive(joao, "item-01", false); fail("Esperava recusa") } catch (_: IllegalArgumentException) {}
        assertTrue(db.items().get("item-01")!!.active)
        items.setActive(maria, "item-01", false)
        assertEquals(false, db.items().get("item-01")!!.active)
    }

    @Test fun estranho_nao_mexe_nem_conversa() = runBlocking {
        expectError("não participa") { repo.perform("loan-02", joao, LoanAction.RETURN) }
        expectError("não participa") { repo.sendMessage("loan-02", joao, "oi") }
    }
}
