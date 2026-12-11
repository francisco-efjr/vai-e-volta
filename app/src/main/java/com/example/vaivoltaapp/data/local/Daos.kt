package com.example.vaivoltaapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

private const val ITEM_CARD = """
    SELECT i.*, u.name AS ownerName, c.name AS categoryName, c.iconKey AS categoryIconKey,
      (SELECT AVG(r.rating) FROM reviews r WHERE r.itemId = i.id) AS rating,
      (SELECT COUNT(*) FROM reviews r WHERE r.itemId = i.id) AS reviewCount,
      EXISTS(SELECT 1 FROM favorites f WHERE f.itemId = i.id AND f.userId = :userId) AS isFavorite,
      EXISTS(SELECT 1 FROM loans l WHERE l.itemId = i.id AND l.status = 'ACTIVE') AS isLent
    FROM items i
    JOIN users u ON u.id = i.ownerId
    JOIN categories c ON c.id = i.categoryId
"""

private const val LOAN_CARD = """
    SELECT l.*, i.title AS itemTitle, i.photos AS itemPhotos, c.iconKey AS categoryIconKey,
      o.name AS ownerName, o.phone AS ownerPhone, b.name AS borrowerName, b.phone AS borrowerPhone,
      (SELECT COUNT(*) FROM messages m WHERE m.loanId = l.id AND m.system = 0) AS messageCount
    FROM loans l
    JOIN items i ON i.id = l.itemId
    JOIN categories c ON c.id = i.categoryId
    JOIN users o ON o.id = l.ownerId
    JOIN users b ON b.id = l.borrowerId
"""

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id") fun observe(id: String): Flow<UserEntity?>
    @Query("SELECT * FROM users WHERE id = :id") suspend fun get(id: String): UserEntity?
    @Query("SELECT * FROM users WHERE email = :email COLLATE NOCASE") suspend fun byEmail(email: String): UserEntity?
    @Query("SELECT COUNT(*) FROM users") suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(user: UserEntity)
    @Upsert suspend fun upsert(user: UserEntity)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY position") fun observeAll(): Flow<List<CategoryEntity>>
    @Query("SELECT * FROM categories WHERE id = :id") suspend fun get(id: String): CategoryEntity?
    @Upsert suspend fun upsert(items: List<CategoryEntity>)
}

@Dao
interface ItemDao {
    @Query("$ITEM_CARD WHERE i.active = 1 AND i.ownerId != :userId ORDER BY i.createdAt DESC LIMIT :limit")
    fun observeRecent(userId: String, limit: Int): Flow<List<ItemCard>>

    @Query("$ITEM_CARD WHERE i.active = 1 AND i.ownerId != :userId AND i.categoryId = :categoryId ORDER BY i.createdAt DESC")
    fun observeByCategory(userId: String, categoryId: String): Flow<List<ItemCard>>

    @Query(
        """$ITEM_CARD WHERE i.active = 1 AND i.ownerId != :userId
        AND (:categoryId IS NULL OR i.categoryId = :categoryId)
        AND (:query = '' OR i.title LIKE '%' || :query || '%' OR i.description LIKE '%' || :query || '%' OR c.name LIKE '%' || :query || '%')
        ORDER BY i.createdAt DESC"""
    )
    fun search(userId: String, query: String, categoryId: String?): Flow<List<ItemCard>>

    @Query("$ITEM_CARD WHERE i.ownerId = :userId ORDER BY i.createdAt DESC")
    fun observeOwnedBy(userId: String): Flow<List<ItemCard>>

    @Query("$ITEM_CARD JOIN favorites fav ON fav.itemId = i.id AND fav.userId = :userId ORDER BY fav.createdAt DESC")
    fun observeFavorites(userId: String): Flow<List<ItemCard>>

    @Query("$ITEM_CARD WHERE i.id = :itemId")
    fun observeCard(userId: String, itemId: String): Flow<ItemCard?>

    @Query("SELECT * FROM items WHERE id = :id") suspend fun get(id: String): ItemEntity?
    @Upsert suspend fun upsert(item: ItemEntity)
    @Query("UPDATE items SET viewCount = viewCount + 1 WHERE id = :id") suspend fun incrementViews(id: String)
    @Query("UPDATE items SET active = :active WHERE id = :id") suspend fun setActive(id: String, active: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun addFavorite(f: FavoriteEntity)
    @Query("DELETE FROM favorites WHERE userId = :userId AND itemId = :itemId") suspend fun removeFavorite(userId: String, itemId: String)
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND itemId = :itemId)") suspend fun isFavorite(userId: String, itemId: String): Boolean
}

@Dao
interface LoanDao {
    @Query("$LOAN_CARD WHERE l.id = :id") fun observeCard(id: String): Flow<LoanCard?>
    @Query("$LOAN_CARD WHERE l.borrowerId = :userId ORDER BY l.requestedAt DESC") fun observeBorrowed(userId: String): Flow<List<LoanCard>>
    @Query("$LOAN_CARD WHERE l.ownerId = :userId ORDER BY l.requestedAt DESC") fun observeLent(userId: String): Flow<List<LoanCard>>
    @Query("SELECT COUNT(*) FROM loans WHERE ownerId = :userId AND status = 'REQUESTED'") fun observePendingForOwner(userId: String): Flow<Int>

    @Query("SELECT * FROM loans WHERE id = :id") suspend fun get(id: String): LoanEntity?
    @Query("SELECT * FROM loans WHERE itemId = :itemId AND status IN ('APPROVED','ACTIVE') ORDER BY startEpochDay")
    fun observeHolding(itemId: String): Flow<List<LoanEntity>>
    @Query("SELECT * FROM loans WHERE itemId = :itemId AND status IN ('APPROVED','ACTIVE')")
    suspend fun holding(itemId: String): List<LoanEntity>
    @Query("SELECT * FROM loans WHERE itemId = :itemId AND borrowerId = :userId AND status IN ('REQUESTED','APPROVED','ACTIVE') LIMIT 1")
    fun observeOpenFor(itemId: String, userId: String): Flow<LoanEntity?>

    @Insert suspend fun insert(loan: LoanEntity)
    @Upsert suspend fun upsert(loan: LoanEntity)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE loanId = :loanId ORDER BY sentAt, id") fun observe(loanId: String): Flow<List<MessageEntity>>
    @Insert suspend fun insert(message: MessageEntity): Long
}

@Dao
interface ReviewDao {
    @Query(
        """SELECT r.*, u.name AS authorName FROM reviews r JOIN users u ON u.id = r.authorId
        WHERE r.itemId = :itemId ORDER BY r.createdAt DESC"""
    )
    fun observeForItem(itemId: String): Flow<List<ReviewWithAuthor>>

    @Query("SELECT * FROM reviews WHERE loanId = :loanId AND authorId = :authorId")
    fun observeMine(loanId: String, authorId: String): Flow<ReviewEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(review: ReviewEntity)
}
