package ru.aparts.taskservice.service

import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import ru.aparts.taskservice.model.Task
import ru.aparts.taskservice.model.TaskStatus
import ru.aparts.taskservice.repository.TaskRepository

@Service
class TaskService(private val taskRepository: TaskRepository) {

    fun getAllTasks(page: Int, size: Int, status: TaskStatus?): Flux<Task> {
        return Flux.fromIterable(taskRepository.findAll(page, size, status))
    }

    fun getTaskById(id: Long): Mono<Task> {
        return Mono.fromCallable { taskRepository.findById(id) }
            .flatMap { task ->
                if (task != null) Mono.just(task)
                else Mono.error(NoSuchElementException("Task not found with id: $id"))
            }
    }

    fun createTask(task: Task): Mono<Task> {
        return Mono.fromCallable { taskRepository.save(task) }
    }

    fun updateTask(id: Long, task: Task): Mono<Task> {
        return Mono.fromCallable { taskRepository.findById(id) }
            .flatMap { existingTask ->
                if (existingTask != null) {
                    Mono.fromCallable { taskRepository.update(task.copy(id = id)) }
                        .flatMap { updatedTask ->
                            if (updatedTask != null) Mono.just(updatedTask)
                            else Mono.error(RuntimeException("Failed to update task"))
                        }
                } else {
                    Mono.error(NoSuchElementException("Task not found with id: $id"))
                }
            }
    }

    fun updateTaskStatus(id: Long, status: TaskStatus): Mono<Task> {
        return Mono.fromCallable { taskRepository.updateStatus(id, status) }
            .flatMap { updatedTask ->
                if (updatedTask != null) Mono.just(updatedTask)
                else Mono.error(NoSuchElementException("Task not found with id: $id"))
            }
    }

    fun deleteTask(id: Long): Mono<Boolean> {
        return Mono.fromCallable { taskRepository.deleteById(id) }
    }
}
