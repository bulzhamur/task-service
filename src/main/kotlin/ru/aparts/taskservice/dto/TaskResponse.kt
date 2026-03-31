package ru.aparts.taskservice.dto

import ru.aparts.taskservice.model.TaskStatus
import java.time.OffsetDateTime

data class TaskResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val status: TaskStatus,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime
)
