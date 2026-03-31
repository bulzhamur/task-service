package ru.aparts.taskservice.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.kotlin.core.publisher.onErrorResume
import ru.aparts.taskservice.dto.*
import ru.aparts.taskservice.mapper.TaskMapper
import ru.aparts.taskservice.model.Task
import ru.aparts.taskservice.model.TaskStatus
import ru.aparts.taskservice.service.TaskService
import java.time.OffsetDateTime

@RestController
@RequestMapping("/api/tasks")
class TaskController(private val taskService: TaskService) {

    @GetMapping
    fun getAllTasks(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(required = false) status: TaskStatus?
    ): Flux<TaskResponse> {
        return taskService.getAllTasks(page, size, status)
            .map { TaskMapper.toDto(it) }
    }

    @GetMapping("/{id}")
    fun getTaskById(@PathVariable id: Long): Mono<ResponseEntity<TaskResponse>> {
        return taskService.getTaskById(id)
            .map { TaskMapper.toDto(it) }
            .map { ResponseEntity.ok(it) }
            .onErrorResume(NoSuchElementException::class) {
                Mono.just(ResponseEntity.notFound().build())
            }
    }

    @PostMapping
    fun createTask(
        @Valid @RequestBody request: CreateTaskRequest
    ): Mono<ResponseEntity<TaskResponse>> {
        val status = request.status ?: TaskStatus.NEW

        val now = OffsetDateTime.now()
        val task = Task(
            title = request.title,
            description = request.description,
            status = status,
            createdAt = now,
            updatedAt = now
        )
        return taskService.createTask(task)
            .map { TaskMapper.toDto(it) }
            .map { ResponseEntity.status(HttpStatus.CREATED).body(it) }
    }

    @PutMapping("/{id}")
    fun updateTask(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateTaskRequest
    ): Mono<ResponseEntity<TaskResponse>> {
        val task = ru.aparts.taskservice.model.Task(
            id = id,
            title = request.title,
            description = request.description,
            status = request.status,
            updatedAt = OffsetDateTime.now()
        )
        return taskService.updateTask(id, task)
            .map { TaskMapper.toDto(it) }
            .map { ResponseEntity.ok(it) }
            .onErrorResume(NoSuchElementException::class) {
                Mono.just(ResponseEntity.notFound().build())
            }
    }

    @PatchMapping("/{id}/status")
    fun updateTaskStatus(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateStatusRequest
    ): Mono<ResponseEntity<TaskResponse>> {
        return taskService.updateTaskStatus(id, request.status)
            .map { TaskMapper.toDto(it) }
            .map { ResponseEntity.ok(it) }
            .onErrorResume(NoSuchElementException::class) {
                Mono.just(ResponseEntity.notFound().build())
            }
    }

    @DeleteMapping("/{id}")
    fun deleteTask(@PathVariable id: Long): Mono<ResponseEntity<Void>> {
        return taskService.deleteTask(id)
            .map { deleted ->
                if (deleted) ResponseEntity.noContent().build()
                else ResponseEntity.notFound().build()
            }
    }
}
