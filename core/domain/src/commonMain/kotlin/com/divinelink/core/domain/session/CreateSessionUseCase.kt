package com.divinelink.core.domain.session

import com.divinelink.core.commons.domain.DispatcherProvider
import com.divinelink.core.commons.domain.UseCase
import com.divinelink.core.data.auth.AuthRepository
import com.divinelink.core.data.session.repository.SessionRepository
import com.divinelink.core.datastore.SessionStorage

class CreateSessionUseCase(
  private val repository: SessionRepository,
  private val authRepository: AuthRepository,
  private val storage: SessionStorage,
  val dispatcher: DispatcherProvider,
) : UseCase<Unit, Unit>(dispatcher.default) {

  override suspend fun execute(parameters: Unit) {
    val requestToken = repository.retrieveRequestToken().getOrNull()

    if (requestToken?.token == null) {
      authRepository.clearTMDBSession()
      repository.clearRequestToken()
      return
    }

    repository.createAccessToken(requestToken.token).fold(
      onSuccess = { accessToken ->
        repository.createSession(accessToken = accessToken.accessToken).fold(
          onSuccess = { session ->
            storage.setAccessToken(
              sessionId = session.id,
              accessToken = accessToken,
            )

            repository.clearRequestToken()
          },
          onFailure = {
            authRepository.clearTMDBSession()
            repository.clearRequestToken()
          },
        )
      },
      onFailure = {
        authRepository.clearTMDBSession()
        repository.clearRequestToken()
      },
    )
  }
}
