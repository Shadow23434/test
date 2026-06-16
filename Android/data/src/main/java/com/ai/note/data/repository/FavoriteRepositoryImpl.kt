package com.ai.note.data.repository

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.datasource.local.FavoriteLocalDataSource
import com.ai.note.data.mapper.toCatDomain
import com.ai.note.data.mapper.toFavoriteCatEntity
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Cat
import com.ai.note.domain.repository.FavoriteRepository
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.map
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FavoriteRepositoryImpl @Inject constructor(
  private val appCoroutineDispatchers: AppCoroutineDispatchers,
  private val favoriteLocalDataSource: FavoriteLocalDataSource,
) : FavoriteRepository {

  override fun observeFavorite(): Flow<Result<List<Cat>, AppError>> =
    favoriteLocalDataSource.observerAllFavorite().map { result ->
      result.map { list ->
        list.map { catEntity ->
          catEntity.toCatDomain()
        }
      }
    }

  override suspend fun insertFavorite(cat: Cat): Result<Long, AppError> = withContext(appCoroutineDispatchers.io) {
    favoriteLocalDataSource.insertFavorite(cat.toFavoriteCatEntity())
  }

  override suspend fun deleteFavorite(cat: Cat): Result<Unit, AppError> = withContext(appCoroutineDispatchers.io) {
    favoriteLocalDataSource.deleteFavorite(cat.toFavoriteCatEntity())
  }
}
