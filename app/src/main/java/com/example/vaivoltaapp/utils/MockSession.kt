package com.example.vaivoltaapp.utils

import com.example.vaivoltaapp.BuildConfig
import com.example.vaivoltaapp.model.ModelCategory
import com.example.vaivoltaapp.model.ModelLoanHistory
import com.example.vaivoltaapp.model.ModelObject
import com.google.firebase.auth.FirebaseAuth

/**
 * Bypass de login + "banco" em memória para desenvolvimento.
 *
 * Com LOGIN_BYPASS ligado, o botão LOGIN não chama o Firebase: entra direto no
 * dashboard com o usuário mock, e as telas leem/escrevem nos mapas abaixo em vez
 * do Realtime Database. Os mapas usam as mesmas chaves dos nós "Users" e "Objects"
 * do Firebase. Tudo fica só na memória: fechar o app volta aos dados iniciais.
 *
 * Só vale em build debug; no release, BuildConfig.DEBUG é false.
 */
object MockSession {

    /** Mude para false para usar o login real do Firebase também no debug. */
    val LOGIN_BYPASS = BuildConfig.DEBUG

    /** true depois que o usuário entrou pelo bypass (até fazer logout). */
    var active = false

    const val USER_ID = "mock-user-001"
    private const val OTHER_USER_ID = "mock-user-002"

    /** uid do usuário logado: o mock quando ativo, senão o do Firebase. */
    fun uid(auth: FirebaseAuth): String? = if (active) USER_ID else auth.uid

    // ---------- Categories ----------

    val categories = listOf(
        ModelCategory("mock-cat-1", "Ferramentas", 0L, USER_ID),
        ModelCategory("mock-cat-2", "Eletrônicos", 0L, USER_ID),
        ModelCategory("mock-cat-3", "Esportes", 0L, USER_ID),
        ModelCategory("mock-cat-4", "Livros", 0L, USER_ID),
    )

    fun categoryName(categoryId: String): String =
        categories.firstOrNull { it.id == categoryId }?.category ?: "-"

    // ---------- Users ----------

    val users: MutableMap<String, MutableMap<String, Any?>> = linkedMapOf(
        USER_ID to mutableMapOf(
            "uid" to USER_ID,
            "email" to "mock@vaievolta.dev",
            "firstName" to "Usuário",
            "lastName" to "Teste",
            "phoneNumber" to "(11) 99999-0000",
            "cpf" to "000.000.000-00",
            "userType" to "user",
            "profileImage" to "",
            "timestamp" to 0L,
        ),
        OTHER_USER_ID to mutableMapOf(
            "uid" to OTHER_USER_ID,
            "email" to "maria@vaievolta.dev",
            "firstName" to "Maria",
            "lastName" to "Souza",
            "phoneNumber" to "(11) 98888-1111",
            "cpf" to "111.111.111-11",
            "userType" to "user",
            "profileImage" to "",
            "timestamp" to 0L,
        ),
    )

    val currentUser: MutableMap<String, Any?> get() = users.getValue(USER_ID)

    fun userField(uid: String, key: String): Any? = users[uid]?.get(key)

    // ---------- Objects ----------

    private const val DAY = 24L * 60 * 60 * 1000
    private val now = System.currentTimeMillis()

    /** Status: 0 Publicado, 1 Aguardando Aprovação, 2 Atribuído, 3 Devolvido, 4 Cancelado. */
    val objects: LinkedHashMap<String, MutableMap<String, Any?>> = linkedMapOf()

    init {
        // Anunciados por outra pessoa, disponíveis para alugar
        addObject("mock-obj-1", OTHER_USER_ID, "", "Furadeira Bosch", "Furadeira de impacto 650W, acompanha maleta e brocas.", "mock-cat-1", "R$ 15,00", "R$ 5,00", 0, now - 10 * DAY)
        addObject("mock-obj-2", OTHER_USER_ID, "", "Escada de alumínio", "Escada 7 degraus, aguenta até 120 kg.", "mock-cat-1", "R$ 10,00", "R$ 3,00", 0, now - 8 * DAY)
        addObject("mock-obj-3", OTHER_USER_ID, "", "Caixa de som JBL", "Caixa bluetooth, bateria para 12h.", "mock-cat-2", "R$ 20,00", "R$ 8,00", 0, now - 6 * DAY)
        addObject("mock-obj-4", OTHER_USER_ID, "", "Projetor Epson", "Projetor 3000 lumens com cabo HDMI.", "mock-cat-2", "R$ 45,00", "R$ 15,00", 0, now - 5 * DAY)
        addObject("mock-obj-5", OTHER_USER_ID, "", "Bicicleta aro 29", "Mountain bike 21 marchas, com capacete.", "mock-cat-3", "R$ 30,00", "R$ 10,00", 0, now - 4 * DAY)
        addObject("mock-obj-6", OTHER_USER_ID, "", "Box Harry Potter", "Coleção completa, 7 livros.", "mock-cat-4", "R$ 5,00", "R$ 2,00", 0, now - 3 * DAY)

        // Anunciados pelo usuário mock
        addObject("mock-obj-7", USER_ID, "", "Barraca de camping", "Barraca para 4 pessoas, impermeável.", "mock-cat-3", "R$ 25,00", "R$ 10,00", 0, now - 7 * DAY)
        addObject("mock-obj-8", USER_ID, OTHER_USER_ID, "Notebook Dell", "Notebook i5, 8 GB RAM, com carregador.", "mock-cat-2", "R$ 60,00", "R$ 20,00", 2, now - 20 * DAY,
            dateSolicitation = now - 5 * DAY, dateAcceptance = now - 4 * DAY, dateLoan = now - 4 * DAY, previsionDateDevolution = now + 3 * DAY)

        // Alugados pelo usuário mock
        addObject("mock-obj-9", OTHER_USER_ID, USER_ID, "Serra tico-tico", "Serra elétrica 500W.", "mock-cat-1", "R$ 18,00", "R$ 6,00", 2, now - 15 * DAY,
            dateSolicitation = now - 3 * DAY, dateAcceptance = now - 2 * DAY, dateLoan = now - 2 * DAY, previsionDateDevolution = now + 5 * DAY)
        addObject("mock-obj-10", OTHER_USER_ID, USER_ID, "Prancha de surf", "Prancha 6'2\" com quilhas.", "mock-cat-3", "R$ 35,00", "R$ 12,00", 3, now - 40 * DAY,
            dateSolicitation = now - 30 * DAY, dateAcceptance = now - 29 * DAY, dateLoan = now - 29 * DAY, previsionDateDevolution = now - 22 * DAY, dateDevolution = now - 22 * DAY)
    }

    fun addObject(
        id: String,
        userLocator: String,
        userLessee: String,
        name: String,
        description: String,
        categoryId: String,
        pricePerDay: String,
        priceFineADay: String,
        status: Long,
        datePublication: Long,
        dateSolicitation: Long = 0L,
        dateAcceptance: Long = 0L,
        dateLoan: Long = 0L,
        previsionDateDevolution: Long = 0L,
        dateDevolution: Long = 0L,
    ) {
        objects[id] = mutableMapOf(
            "id" to id,
            "userLocator" to userLocator,
            "userLessee" to userLessee,
            "userRequestingObject" to "",
            "objectName" to name,
            "objectDescription" to description,
            "categoryId" to categoryId,
            "categoryName" to categoryName(categoryId),
            "pricePerDay" to pricePerDay,
            "priceFineADay" to priceFineADay,
            "status" to status,
            "nameStatus" to statusName(status),
            "timestamp" to datePublication,
            "datePublication" to datePublication,
            "dateSolicitation" to dateSolicitation,
            "dateAcceptance" to dateAcceptance,
            "dateLoan" to dateLoan,
            "previsionDateDevolution" to previsionDateDevolution,
            "dateDevolution" to dateDevolution,
            "viewsCount" to 0L,
            "downloadsCount" to 0L,
        )
    }

    fun objectField(objectId: String, key: String): Any? = objects[objectId]?.get(key)

    fun statusName(status: Long) = when (status) {
        0L -> "Publicado"
        1L -> "Aguardando Aprovação"
        2L -> "Atribuido"
        3L -> "Devolvido"
        4L -> "Cancelado"
        else -> "$status"
    }

    fun objectModels(): List<ModelObject> = objects.values.map { o ->
        ModelObject(
            o.str("id"), o.str("userLocator"), o.str("userLessee"), o.str("userRequestingObject"),
            o.str("objectName"), o.str("objectDescription"), o.str("categoryId"), o.str("categoryName"),
            o.str("pricePerDay"), o.str("priceFineADay"), o.long("status"), o.long("timestamp"),
            o.long("viewsCount"), o.long("downloadsCount"),
        )
    }

    fun loanHistoryModels(): List<ModelLoanHistory> = objects.values.map { o ->
        ModelLoanHistory(
            o.str("id"), o.str("userLocator"), o.str("userLessee"), o.str("userRequestingObject"),
            o.str("objectName"), o.str("objectDescription"), o.str("categoryId"), o.str("categoryName"),
            o.str("pricePerDay"), o.str("priceFineADay"), o.long("status"), o.long("datePublication"),
            o.long("dateSolicitation"), o.long("dateAcceptance"), o.long("dateLoan"),
            o.long("previsionDateDevolution"), o.long("dateDevolution"), o.long("viewsCount"),
            o.long("downloadsCount"),
        )
    }

    private fun Map<String, Any?>.str(key: String) = this[key]?.toString() ?: ""
    private fun Map<String, Any?>.long(key: String) = (this[key] as? Number)?.toLong() ?: 0L
}
