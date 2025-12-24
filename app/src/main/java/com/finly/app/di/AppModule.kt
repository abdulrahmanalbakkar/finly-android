package com.finly.app.di

import android.app.Application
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
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.CategoryRepository
import com.finly.app.domain.repository.TransactionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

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

                        val expenseEntities = CategoryConstants.expenseCategories.map {
                            CategoryEntity(name = it, type = TransactionType.EXPENSE.name)
                        }
                        val incomeEntities = CategoryConstants.incomeCategories.map {
                            CategoryEntity(name = it, type = TransactionType.INCOME.name)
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
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao() // <--- New Provider

    @Provides
    @Singleton
    fun provideTransactionRepository(dao: TransactionDao): TransactionRepository {
        return TransactionRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(dao: CategoryDao): CategoryRepository { // <--- New Repository
        return CategoryRepositoryImpl(dao)
    }
}