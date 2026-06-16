package com.ai.note.domain.repository

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Cat
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
  fun observeFavorite(): Flow<Result<List<Cat>, AppError>>

  suspend fun insertFavorite(cat: Cat): Result<Long, AppError>

  suspend fun deleteFavorite(cat: Cat): Result<Unit, AppError>
}
