package ru.aparts.taskservice.dto

import jakarta.validation.constraints.NotNull
import ru.aparts.taskservice.model.TaskStatus

data class UpdateStatusRequest(
    @field:NotNull(message = "Status must not be null")
    val status: TaskStatus
)
