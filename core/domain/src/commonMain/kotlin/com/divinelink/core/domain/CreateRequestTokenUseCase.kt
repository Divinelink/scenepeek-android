package com.divinelink.core.domain

import com.divinelink.core.commons.data
import com.divinelink.core.commons.domain.DispatcherProvider
import com.divinelink.core.commons.domain.UseCase
import com.divinelink.core.data.auth.AuthRepository
import com.divinelink.core.data.session.repository.SessionRepository

class CreateRequestTokenUseCase(
  private val repository: SessionRepository,
  private val authRepository: AuthRepository,
  val dispatcher: DispatcherProvider,
) : UseCase<Unit, String>(dispatcher.default) {

  override suspend fun execute(parameters: Unit): String {
    authRepository.clearTMDBSession()

    val result = repository
      .createRequestToken()
      .onSuccess { result ->
        repository.setRequestToken(result)

        result.token
      }

    return result.data.token
  }
}
