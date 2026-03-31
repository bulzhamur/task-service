package ru.aparts.taskservice.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import ru.aparts.taskservice.model.TaskStatus

data class CreateTaskRequest(
    @field:NotBlank(message = "Заголовок не может быть пустым")
    @field:Size(min = 3, max = 100, message = "Заголовок должен содержать от 3 до 100 символов")
    val title: String,

    val description: String? = null,

    val status: TaskStatus? = null
)
