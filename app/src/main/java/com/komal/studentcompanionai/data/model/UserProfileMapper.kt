package com.komal.studentcompanionai.data.model

import com.komal.studentcompanionai.domain.model.UserProfile

// DTO -> Domain
fun UserProfileDto.toDomain(): UserProfile {
    return UserProfile(
        uid = uid,
        name = name,
        email = email
    )
}

// Domain -> DTO
fun UserProfile.toDto(): UserProfileDto {
    return UserProfileDto(
        uid = uid,
        name = name,
        email = email
    )
}