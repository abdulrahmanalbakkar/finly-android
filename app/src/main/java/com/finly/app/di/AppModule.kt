package com.finly.app.di

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.finly.app.common.CategoryConstants
import com.finly.app.data.local.AppDatabase
import com.finly.app.data.local.dao.CategoryDao
import com.finly.app.data.local.dao.TransactionDao
import com.finly.app.data.local.entity.CategoryEntity
import com.finly.app.data.repository.CategoryRepositoryImpl
import com.finly.app.data.repository.TransactionRepositoryImpl
import com.finly.app.data.repository.UserPreferencesRepositoryImpl
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.CategoryRepository
import com.finly.app.domain.repository.TransactionRepository
import com.finly.app.domain.repository.UserPreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

// Extension property for DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideUserPreferencesRepository(
        dataStore: DataStore<Preferences>
    ): UserPreferencesRepository {
        return UserPreferencesRepositoryImpl(dataStore)
    }

    @Provides
    @Singleton
    fun provideDatabase(
        app: Application,
        categoryDaoProvider: Provider<CategoryDao>
    ): AppDatabase {
        return Room.databaseBuilder(
            app,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // --- PRE-POPULATE DEFAULT CATEGORIES ---
                    CoroutineScope(Dispatchers.IO).launch {
                        val dao = categoryDaoProvider.get()

                        val expenseEntities = CategoryConstants.expenseCategories.mapIndexed { index, name ->
                            CategoryEntity(
                                name = name, 
                                type = TransactionType.EXPENSE.name,
                                isDefault = true,
                                sortOrder = index
                            )
                        }
                        val incomeEntities = CategoryConstants.incomeCategories.mapIndexed { index, name ->
                            CategoryEntity(
                                name = name, 
                                type = TransactionType.INCOME.name,
                                isDefault = true,
                                sortOrder = index
                            )
                        }

                        dao.insertAll(expenseEntities + incomeEntities)
                    }
                }
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    @Singleton
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()

    @Provides
    @Singleton
    fun provideTransactionRepository(dao: TransactionDao): TransactionRepository {
        return TransactionRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(dao: CategoryDao): CategoryRepository {
        return CategoryRepositoryImpl(dao)
    }
}