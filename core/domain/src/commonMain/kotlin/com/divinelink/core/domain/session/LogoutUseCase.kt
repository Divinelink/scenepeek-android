package com.divinelink.core.domain.session

import com.divinelink.core.commons.domain.DispatcherProvider
import com.divinelink.core.commons.domain.UseCase
import com.divinelink.core.data.auth.AuthRepository
import com.divinelink.core.data.session.repository.SessionRepository
import com.divinelink.core.data.shared.UserDataRepository
import com.divinelink.core.datastore.SessionStorage
import com.divinelink.core.datastore.auth.accessToken

class LogoutUseCase(
  private val repository: SessionRepository,
  private val authRepository: AuthRepository,
  private val sessionStorage: SessionStorage,
  private val userDataRepository: UserDataRepository,
  val dispatcher: DispatcherProvider,
) : UseCase<Unit, Unit>(dispatcher.default) {

  override suspend fun execute(parameters: Unit) {
    val accessToken: String? = sessionStorage.savedState.accessToken

    if (accessToken == null) {
      clearData()
    } else {
      repository
        .deleteSession(accessToken)
        .onSuccess {
          clearData()
        }
        .onFailure {
          clearData()
        }
    }
  }

  private suspend fun clearData() {
    authRepository.clearTMDBSession()
    userDataRepository.clear()
  }
}
