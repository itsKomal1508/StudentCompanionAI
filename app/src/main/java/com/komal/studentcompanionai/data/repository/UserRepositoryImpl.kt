package com.komal.studentcompanionai.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.komal.studentcompanionai.data.model.UserProfileDto
import com.komal.studentcompanionai.data.model.toDomain
import com.komal.studentcompanionai.data.model.toDto
import com.komal.studentcompanionai.domain.model.UserProfile
import com.komal.studentcompanionai.domain.repository.UserRepository
import kotlinx.coroutines.tasks.await

class UserRepositoryImpl : UserRepository {

    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun saveUserProfile(userProfile: UserProfile): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(userProfile.uid)
                .set(userProfile.toDto())
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserProfile(uid: String): Result<UserProfile> {
        return try {
            val snapshot = firestore.collection("users")
                .document(uid)
                .get()
                .await()

            val dto = snapshot.toObject(UserProfileDto::class.java)

            if (dto != null) {
                Result.success(dto.toDomain())
            } else {
                Result.failure(Exception("User profile not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}