package com.ai.note.data.repository

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.datasource.remote.PetRemoteDataSource
import com.ai.note.data.mapper.toCatDomain
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Cat
import com.ai.note.domain.repository.HomeRepository
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.map
import javax.inject.Inject
import kotlinx.coroutines.withContext

class HomeRepositoryImpl @Inject constructor(
  private val appCoroutineDispatchers: AppCoroutineDispatchers,
  private val petRemoteDataSource: PetRemoteDataSource,
) : HomeRepository {
  override suspend fun getListPets(page: Int, limit: Int): Result<List<Cat>, AppError> =
    withContext(appCoroutineDispatchers.io) {
      petRemoteDataSource.getListPets(
        page = page,
        limit = limit,
      ).map { listResponse -> listResponse.map { it.toCatDomain() } }
    }
}
