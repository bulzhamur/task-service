package ru.aparts.taskservice.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import ru.aparts.taskservice.model.TaskStatus

data class UpdateTaskRequest(
    @field:NotBlank(message = "Заголовок не может быть пустым")
    @field:Size(min = 3, max = 100, message = "Заголовок должен содержать от 3 до 100 символов")
    val title: String,

    val description: String? = null,

    @field:NotNull(message = "Статус не может быть пустым")
    val status: TaskStatus
)
