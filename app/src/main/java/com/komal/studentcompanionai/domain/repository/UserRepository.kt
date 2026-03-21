package com.komal.studentcompanionai.domain.repository

import com.komal.studentcompanionai.domain.model.UserProfile

interface UserRepository {
    suspend fun saveUserProfile(userProfile: UserProfile): Result<Unit>
    suspend fun getUserProfile(uid: String): Result<UserProfile>
}