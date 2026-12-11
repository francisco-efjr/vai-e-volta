package com.example.vaivoltaapp.data.sync

import com.example.vaivoltaapp.data.local.ItemEntity
import com.example.vaivoltaapp.data.local.LoanEntity

/**
 * Ponto único de saída para a nuvem. O Room continua a fonte da verdade: a sincronização
 * só espelha anúncios e empréstimos, e falha de rede nunca quebra o fluxo local.
 */
interface SyncGateway {
    suspend fun itemChanged(item: ItemEntity)
    suspend fun loanChanged(loan: LoanEntity)
}
