package com.komal.studentcompanionai.domain.model

data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val userId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)