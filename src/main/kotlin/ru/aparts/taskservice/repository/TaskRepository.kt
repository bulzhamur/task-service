package ru.aparts.taskservice.repository

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import ru.aparts.taskservice.model.Task
import ru.aparts.taskservice.model.TaskStatus
import java.sql.ResultSet
import java.time.OffsetDateTime

@Repository
class TaskRepository(private val jdbcTemplate: JdbcTemplate) {

    private fun mapRow(rs: ResultSet, rowNum: Int): Task {
        return Task(
            id = rs.getLong("id"),
            title = rs.getString("title"),
            description = rs.getString("description"),
            status = TaskStatus.valueOf(rs.getString("status")),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime().atOffset(OffsetDateTime.now().offset),
            updatedAt = rs.getTimestamp("updated_at").toLocalDateTime().atOffset(OffsetDateTime.now().offset)
        )
    }

    fun findAll(page: Int, size: Int, status: TaskStatus?): List<Task> {
        val sql = StringBuilder("SELECT id, title, description, status, created_at, updated_at FROM tasks")
        val params = mutableListOf<Any>()

        if (status != null) {
            sql.append(" WHERE status = ?")
            params.add(status.name)
        }

        sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?")
        params.add(size)
        params.add(page * size)

        return jdbcTemplate.query(sql.toString())
            .params(params)
            .query { rs, rowNum -> mapRow(rs, rowNum) }
            .list()
    }

    fun findById(id: Long): Task? {
        return jdbcTemplate.sql("SELECT id, title, description, status, created_at, updated_at FROM tasks WHERE id = ?")
            .param(id)
            .query { rs, _ -> mapRow(rs, 0) }
            .optional()
            .orElse(null)
    }

    fun save(task: Task): Task {
        val id = jdbcTemplate.sql(
            """
            INSERT INTO tasks (title, description, status, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id
            """.trimIndent()
        )
            .param(task.title)
            .param(task.description)
            .param(task.status.name)
            .param(task.createdAt)
            .param(task.updatedAt)
            .query(Long::class.java)
            .single()

        return task.copy(id = id)
    }

    fun update(task: Task): Task? {
        val now = OffsetDateTime.now()
        val updatedCount = jdbcTemplate.sql(
            """
            UPDATE tasks 
            SET title = ?, description = ?, status = ?, updated_at = ?
            WHERE id = ?
            """.trimIndent()
        )
            .param(task.title)
            .param(task.description)
            .param(task.status.name)
            .param(now)
            .param(task.id)
            .update()

        return if (updatedCount > 0) task.copy(updatedAt = now) else null
    }

    fun updateStatus(id: Long, status: TaskStatus): Task? {
        val now = OffsetDateTime.now()
        val updatedCount = jdbcTemplate.sql(
            "UPDATE tasks SET status = ?, updated_at = ? WHERE id = ?"
        )
            .param(status.name)
            .param(now)
            .param(id)
            .update()

        return if (updatedCount > 0) findById(id) else null
    }

    fun deleteById(id: Long): Boolean {
        val deletedCount = jdbcTemplate.sql("DELETE FROM tasks WHERE id = ?")
            .param(id)
            .update()
        return deletedCount > 0
    }

    fun count(status: TaskStatus?): Long {
        val sql = if (status != null) "SELECT COUNT(*) FROM tasks WHERE status = ?" else "SELECT COUNT(*) FROM tasks"
        return if (status != null) {
            jdbcTemplate.sql(sql).param(status.name).query(Long::class.java).single()
        } else {
            jdbcTemplate.sql(sql).query(Long::class.java).single()
        }
    }
}
