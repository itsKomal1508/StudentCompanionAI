package com.komal.studentcompanionai.domain.model

import com.komal.studentcompanionai.domain.model.UserProfile

data class UserProfileDto(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: Long = 0L
)

fun UserProfileDto.toDomain(): UserProfile {
    return UserProfile(
        uid = uid,
        name = name,
        email = email,
        createdAt = createdAt
    )
}

fun UserProfile.toDto(): UserProfileDto {
    return UserProfileDto(
        uid = uid,
        name = name,
        email = email,
        createdAt = createdAt
    )
}