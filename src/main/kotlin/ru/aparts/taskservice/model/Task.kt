package ru.aparts.taskservice.model

import java.time.OffsetDateTime

data class Task(
    val id: Long = 0,
    val title: String,
    val description: String? = null,
    val status: TaskStatus,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    val updatedAt: OffsetDateTime = OffsetDateTime.now()
)
