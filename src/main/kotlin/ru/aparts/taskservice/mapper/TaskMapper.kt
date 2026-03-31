package ru.aparts.taskservice.mapper

import ru.aparts.taskservice.dto.TaskResponse
import ru.aparts.taskservice.model.Task

object TaskMapper {

    fun toDto(task: Task): TaskResponse {
        return TaskResponse(
            id = task.id,
            title = task.title,
            description = task.description,
            status = task.status,
            createdAt = task.createdAt,
            updatedAt = task.updatedAt
        )
    }

    fun toModel(taskResponse: TaskResponse): Task {
        return Task(
            id = taskResponse.id,
            title = taskResponse.title,
            description = taskResponse.description,
            status = taskResponse.status,
            createdAt = taskResponse.createdAt,
            updatedAt = taskResponse.updatedAt
        )
    }
}
