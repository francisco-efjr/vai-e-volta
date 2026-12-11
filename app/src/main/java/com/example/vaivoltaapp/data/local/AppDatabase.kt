package com.example.vaivoltaapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Versão 1 do banco novo. Esquema exportado em app/schemas/ (versionado no git).
 * Ao mudar entidades: suba a versão, escreva a Migration e o teste em androidTest/MigrationTest.
 */
@Database(
    entities = [
        UserEntity::class, CategoryEntity::class, ItemEntity::class, LoanEntity::class,
        MessageEntity::class, ReviewEntity::class, FavoriteEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun users(): UserDao
    abstract fun categories(): CategoryDao
    abstract fun items(): ItemDao
    abstract fun loans(): LoanDao
    abstract fun messages(): MessageDao
    abstract fun reviews(): ReviewDao

    companion object {
        const val NAME = "vaievolta.db"
    }
}
