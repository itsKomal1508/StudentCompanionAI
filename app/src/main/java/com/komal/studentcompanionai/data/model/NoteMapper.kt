package com.komal.studentcompanionai.data.model

import com.komal.studentcompanionai.domain.model.Note

// DTO -> Domain
fun NoteDto.toDomain(): Note = Note(
    id = id,
    title = title,
    content = content,
    userId = userId,
    tags = tags,
    createdAt = createdAt,
    updatedAt = updatedAt
)

// Domain -> DTO
fun Note.toDto(): NoteDto = NoteDto(
    id = id,
    title = title,
    content = content,
    userId = userId,
    tags = tags,
    createdAt = createdAt,
    updatedAt = updatedAt
)