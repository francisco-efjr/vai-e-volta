package com.example.vaivoltaapp.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.vaivoltaapp.data.AppClock
import com.example.vaivoltaapp.data.SystemAppClock
import com.example.vaivoltaapp.data.local.AppDatabase
import com.example.vaivoltaapp.data.local.UserDao
import com.example.vaivoltaapp.data.repository.ItemRepository
import com.example.vaivoltaapp.data.repository.LoanRepository
import com.example.vaivoltaapp.data.repository.LocalItemRepository
import com.example.vaivoltaapp.data.repository.LocalLoanRepository
import com.example.vaivoltaapp.data.repository.LocalSessionRepository
import com.example.vaivoltaapp.data.repository.LocalUserRepository
import com.example.vaivoltaapp.data.repository.SessionRepository
import com.example.vaivoltaapp.data.repository.UserRepository
import com.example.vaivoltaapp.data.sync.FirestoreSync
import com.example.vaivoltaapp.data.sync.SyncGateway
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.sessionStore: DataStore<Preferences> by preferencesDataStore(name = "session")

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME).build()

    @Provides fun userDao(db: AppDatabase): UserDao = db.users()
    @Provides fun itemDao(db: AppDatabase) = db.items()
    @Provides fun categoryDao(db: AppDatabase) = db.categories()
    @Provides fun reviewDao(db: AppDatabase) = db.reviews()

    @Provides @Singleton
    fun dataStore(@ApplicationContext context: Context): DataStore<Preferences> = context.sessionStore
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {
    @Binds abstract fun clock(impl: SystemAppClock): AppClock
    @Binds abstract fun session(impl: LocalSessionRepository): SessionRepository
    @Binds abstract fun users(impl: LocalUserRepository): UserRepository
    @Binds abstract fun items(impl: LocalItemRepository): ItemRepository
    @Binds abstract fun loans(impl: LocalLoanRepository): LoanRepository
    @Binds abstract fun sync(impl: FirestoreSync): SyncGateway
}
