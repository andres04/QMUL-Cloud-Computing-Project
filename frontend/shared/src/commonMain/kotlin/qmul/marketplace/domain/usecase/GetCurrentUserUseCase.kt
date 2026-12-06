package qmul.marketplace.domain.usecase

import qmul.marketplace.domain.model.User
import qmul.marketplace.domain.repository.AuthRepository

class GetCurrentUserUseCase(
    val authRepository: AuthRepository
) {
    operator fun invoke(): User? {
        return authRepository.getCurrentUser()
    }
}
