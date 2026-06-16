
package com.ai.note.data.datasource.local

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.database.FavoriteCatEntity
import com.ai.note.data.database.dao.FavoriteCatDao
import com.ai.note.data.mapper.either.LocalErrorMapper
import com.ai.note.data.mapper.either.catchingLocalStorageException
import com.ai.note.domain.model.AppError.LocalStorageException
import com.github.michaelbull.result.Result
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

interface FavoriteLocalDataSource {
  fun observerAllFavorite(): Flow<Result<List<FavoriteCatEntity>, LocalStorageException>>

  suspend fun insertFavorite(favoriteCatEntity: FavoriteCatEntity): Result<Long, LocalStorageException>

  suspend fun deleteFavorite(favoriteCatEntity: FavoriteCatEntity): Result<Unit, LocalStorageException>
}

class FavoriteLocalDataSourceImpl @Inject constructor(
  private val appCoroutineDispatchers: AppCoroutineDispatchers,
  private val localErrorMapper: LocalErrorMapper,
  private val favoriteDao: FavoriteCatDao,
) : FavoriteLocalDataSource {

  override fun observerAllFavorite(): Flow<Result<List<FavoriteCatEntity>, LocalStorageException>> = favoriteDao
    .observeAll()
    .catchingLocalStorageException(localErrorMapper)

  override suspend fun insertFavorite(favoriteCatEntity: FavoriteCatEntity): Result<Long, LocalStorageException> =
    withContext(appCoroutineDispatchers.io) {
      catchingLocalStorageException(localErrorMapper) {
        favoriteDao.insert(favoriteCatEntity)
      }
    }

  override suspend fun deleteFavorite(favoriteCatEntity: FavoriteCatEntity): Result<Unit, LocalStorageException> =
    withContext(appCoroutineDispatchers.io) {
      catchingLocalStorageException(localErrorMapper) {
        favoriteDao.delete(favoriteCatEntity)
      }
    }
}
