package com.example.vaivoltaapp.data.repository

import com.example.vaivoltaapp.data.AppClock
import com.example.vaivoltaapp.data.local.CategoryDao
import com.example.vaivoltaapp.data.local.CategoryEntity
import com.example.vaivoltaapp.data.local.FavoriteEntity
import com.example.vaivoltaapp.data.local.ItemCard
import com.example.vaivoltaapp.data.local.ItemDao
import com.example.vaivoltaapp.data.local.ItemEntity
import com.example.vaivoltaapp.data.local.ReviewDao
import com.example.vaivoltaapp.data.local.ReviewWithAuthor
import com.example.vaivoltaapp.data.sync.SyncGateway
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

data class ItemDraft(
    val id: String?,
    val title: String,
    val description: String,
    val categoryId: String,
    val dailyPriceCents: Long,
    val lateFeeCents: Long,
    val photos: List<String>,
    val city: String,
)

interface ItemRepository {
    fun categories(): Flow<List<CategoryEntity>>
    fun recent(userId: String, limit: Int = 20): Flow<List<ItemCard>>
    fun byCategory(userId: String, categoryId: String): Flow<List<ItemCard>>
    fun search(userId: String, query: String, categoryId: String?): Flow<List<ItemCard>>
    fun ownedBy(userId: String): Flow<List<ItemCard>>
    fun favorites(userId: String): Flow<List<ItemCard>>
    fun item(userId: String, itemId: String): Flow<ItemCard?>
    fun reviews(itemId: String): Flow<List<ReviewWithAuthor>>
    suspend fun get(itemId: String): ItemEntity?
    suspend fun registerView(itemId: String)
    suspend fun toggleFavorite(userId: String, itemId: String)
    suspend fun save(ownerId: String, draft: ItemDraft): String
    suspend fun setActive(userId: String, itemId: String, active: Boolean)
}

class LocalItemRepository @Inject constructor(
    private val items: ItemDao,
    private val categories: CategoryDao,
    private val reviews: ReviewDao,
    private val clock: AppClock,
    private val sync: SyncGateway,
) : ItemRepository {
    override fun categories() = categories.observeAll()
    override fun recent(userId: String, limit: Int) = items.observeRecent(userId, limit)
    override fun byCategory(userId: String, categoryId: String) = items.observeByCategory(userId, categoryId)
    override fun search(userId: String, query: String, categoryId: String?) = items.search(userId, query.trim(), categoryId)
    override fun ownedBy(userId: String) = items.observeOwnedBy(userId)
    override fun favorites(userId: String) = items.observeFavorites(userId)
    override fun item(userId: String, itemId: String) = items.observeCard(userId, itemId)
    override fun reviews(itemId: String) = reviews.observeForItem(itemId)
    override suspend fun get(itemId: String) = items.get(itemId)
    override suspend fun registerView(itemId: String) = items.incrementViews(itemId)

    override suspend fun toggleFavorite(userId: String, itemId: String) {
        if (items.isFavorite(userId, itemId)) items.removeFavorite(userId, itemId)
        else items.addFavorite(FavoriteEntity(userId, itemId, clock.nowMillis()))
    }

    override suspend fun save(ownerId: String, draft: ItemDraft): String {
        val existing = draft.id?.let { items.get(it) }
        require(existing == null || existing.ownerId == ownerId) { "Só o dono edita o anúncio" }
        val entity = ItemEntity(
            id = existing?.id ?: ("item-" + UUID.randomUUID()),
            ownerId = ownerId,
            categoryId = draft.categoryId,
            title = draft.title.trim(),
            description = draft.description.trim(),
            dailyPriceCents = draft.dailyPriceCents,
            lateFeeCents = draft.lateFeeCents,
            photos = draft.photos,
            city = draft.city.trim(),
            active = existing?.active ?: true,
            viewCount = existing?.viewCount ?: 0,
            createdAt = existing?.createdAt ?: clock.nowMillis(),
        )
        items.upsert(entity)
        sync.itemChanged(entity)
        return entity.id
    }

    override suspend fun setActive(userId: String, itemId: String, active: Boolean) {
        val item = items.get(itemId) ?: return
        require(item.ownerId == userId) { "Só o dono pausa o anúncio" }
        items.setActive(itemId, active)
        items.get(itemId)?.let { sync.itemChanged(it) }
    }
}
