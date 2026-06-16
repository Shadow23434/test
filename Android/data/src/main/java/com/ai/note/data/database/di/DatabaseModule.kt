package com.ai.note.data.database.di

import android.content.Context
import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.database.PetsAppDatabase
import com.ai.note.data.database.dao.FavoriteCatDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.asExecutor

@Module
@InstallIn(SingletonComponent::class)
interface DatabaseModule {
  companion object {
    @Provides
    @Singleton
    fun providePetsAppDatabase(
      @ApplicationContext appContext: Context,
      appCoroutineDispatchers: AppCoroutineDispatchers,
    ): PetsAppDatabase = PetsAppDatabase.getInstance(
      context = appContext,
      queryExecutor = appCoroutineDispatchers.io.asExecutor(),
    )

    @Provides
    fun provideFavoriteCatDao(petsAppDatabase: PetsAppDatabase): FavoriteCatDao = petsAppDatabase.favoriteCatDao()
  }
}
