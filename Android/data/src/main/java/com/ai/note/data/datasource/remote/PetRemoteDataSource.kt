package com.ai.note.data.datasource.remote

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.mapper.either.RemoteErrorMapper
import com.ai.note.data.mapper.either.catchingApiException
import com.ai.note.data.remote.PetService
import com.ai.note.data.remote.response.CatResponse
import com.ai.note.domain.model.AppError.ApiException
import com.github.michaelbull.result.Result
import javax.inject.Inject
import kotlinx.coroutines.withContext

interface PetRemoteDataSource {
  suspend fun getListPets(page: Int, limit: Int): Result<List<CatResponse>, ApiException>
}

class PetRemoteDataSourceImpl @Inject constructor(
  private val coroutineDispatchers: AppCoroutineDispatchers,
  private val remoteErrorMapper: RemoteErrorMapper,
  private val petService: PetService,
) : PetRemoteDataSource {

  override suspend fun getListPets(page: Int, limit: Int): Result<List<CatResponse>, ApiException> = withContext(
    coroutineDispatchers.io,
  ) {
    catchingApiException(remoteErrorMapper) {
      petService.getListPets(
        page = page,
        limit = limit,
      )
    }
  }
}
