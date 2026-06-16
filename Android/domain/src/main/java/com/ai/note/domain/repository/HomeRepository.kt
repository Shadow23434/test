package com.ai.note.domain.repository

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Cat
import com.github.michaelbull.result.Result

interface HomeRepository {
  suspend fun getListPets(page: Int, limit: Int): Result<List<Cat>, AppError>
}
