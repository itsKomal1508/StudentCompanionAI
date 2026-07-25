package com.komal.studentcompanionai.data.model

data class NoteDto(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val userId: String = "",
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)