package com.skripsi.stocksaham.domain.usecase

import com.google.firebase.auth.FirebaseUser
import com.skripsi.stocksaham.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository
) {

    suspend operator fun invoke(email: String, password: String): Result<FirebaseUser> {
        return authRepository.loginWithEmail(email, password)
    }
}

