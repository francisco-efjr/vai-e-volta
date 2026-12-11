package com.example.vaivoltaapp.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.vaivoltaapp.domain.LoanStatus
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/**
 * Esquema local (Room é a fonte da verdade). Diferenças para o Firebase de 2021:
 * - CPF saiu (minimização de dados: o app não precisa dele).
 * - Senha só como hash PBKDF2 + sal.
 * - Status do empréstimo é enum com nome, não número mágico.
 * - Dinheiro em centavos (Long), datas de empréstimo em epochDay.
 */
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val city: String,
    val bio: String = "",
    val avatarUri: String? = null,
    val passwordHash: String,
    val passwordSalt: String,
    val createdAt: Long,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    /** Chave do ícone em ui/common/CategoryIcons.kt. */
    val iconKey: String,
    val position: Int,
)

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["ownerId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = CategoryEntity::class, parentColumns = ["id"], childColumns = ["categoryId"]),
    ],
    indices = [Index("ownerId"), Index("categoryId")],
)
data class ItemEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val categoryId: String,
    val title: String,
    val description: String,
    val dailyPriceCents: Long,
    val lateFeeCents: Long,
    /** URIs locais (file://) das fotos, na ordem de exibição. */
    val photos: List<String> = emptyList(),
    val city: String,
    val active: Boolean = true,
    val viewCount: Int = 0,
    val createdAt: Long,
)

@Entity(
    tableName = "loans",
    foreignKeys = [
        ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["borrowerId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("itemId"), Index("borrowerId"), Index("ownerId")],
)
data class LoanEntity(
    @PrimaryKey val id: String,
    val itemId: String,
    val ownerId: String,
    val borrowerId: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val status: LoanStatus,
    /** Preços congelados no pedido: editar o anúncio depois não muda o combinado. */
    val dailyPriceCents: Long,
    val lateFeeCents: Long,
    val requestedAt: Long,
    val approvedAt: Long? = null,
    val handedOverAt: Long? = null,
    val returnedAt: Long? = null,
    val returnedEpochDay: Long? = null,
    val closedAt: Long? = null,
)

@Entity(
    tableName = "messages",
    foreignKeys = [ForeignKey(entity = LoanEntity::class, parentColumns = ["id"], childColumns = ["loanId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("loanId")],
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val loanId: String,
    val senderId: String,
    val text: String,
    val sentAt: Long,
    /** Mensagem automática do sistema ("Pedido aprovado"), mostrada centralizada. */
    val system: Boolean = false,
)

@Entity(
    tableName = "reviews",
    foreignKeys = [ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("itemId"), Index(value = ["loanId", "authorId"], unique = true)],
)
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val loanId: String,
    val itemId: String,
    val authorId: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long,
)

@Entity(
    tableName = "favorites",
    primaryKeys = ["userId", "itemId"],
    foreignKeys = [ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("itemId")],
)
data class FavoriteEntity(val userId: String, val itemId: String, val createdAt: Long)

// ---------- Projeções de leitura (imutáveis, prontas para a UI) ----------

data class ItemCard(
    @Embedded val item: ItemEntity,
    val ownerName: String,
    val categoryName: String,
    val categoryIconKey: String,
    val rating: Double?,
    val reviewCount: Int,
    val isFavorite: Boolean,
    val isLent: Boolean,
)

data class LoanCard(
    @Embedded val loan: LoanEntity,
    val itemTitle: String,
    val itemPhotos: List<String>,
    val categoryIconKey: String,
    val ownerName: String,
    val ownerPhone: String,
    val borrowerName: String,
    val borrowerPhone: String,
    val messageCount: Int,
)

data class ReviewWithAuthor(
    @Embedded val review: ReviewEntity,
    val authorName: String,
)

class Converters {
    private val list = ListSerializer(String.serializer())
    @TypeConverter fun fromList(value: List<String>): String = Json.encodeToString(list, value)
    @TypeConverter fun toList(value: String): List<String> = if (value.isBlank()) emptyList() else Json.decodeFromString(list, value)
}
