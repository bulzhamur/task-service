package ru.aparts.taskservice.repository

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.PreparedStatementSetter
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Component
import ru.aparts.taskservice.model.Task
import ru.aparts.taskservice.model.TaskStatus
import java.sql.ResultSet
import java.time.OffsetDateTime

@Component
open class TaskRepository(@Qualifier("myJdbcTemplate") private val jdbcTemplate: JdbcTemplate) {

    private val rowMapper = RowMapper<Task> { rs: ResultSet, _: Int ->
        Task(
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

        if (status != null) {
            sql.append(" WHERE status = ?")
        }

        sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?")

        return jdbcTemplate.query(
            sql.toString(), PreparedStatementSetter { ps ->
                var paramIndex = 1
                if (status != null) {
                    ps.setString(paramIndex++, status.name)
                }
                ps.setInt(paramIndex++, size)
                ps.setInt(paramIndex++, page * size)
            },
            rowMapper
        )
    }

    fun findById(id: Long): Task? {
        return jdbcTemplate.query(
            "SELECT id, title, description, status, created_at, updated_at FROM tasks WHERE id = ?",
            rowMapper,
            id
        ).firstOrNull()
    }

    fun save(task: Task): Task {
        val sql = """
            INSERT INTO tasks (title, description, status, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id
        """.trimIndent()

        val id = jdbcTemplate.queryForObject(
            sql,
            Long::class.java,
            task.title,
            task.description,
            task.status.name,
            task.createdAt,
            task.updatedAt
        )

        return task.copy(id = id!!)
    }

    fun update(task: Task): Task? {
        val now = OffsetDateTime.now()
        val updatedCount = jdbcTemplate.update(
            """
            UPDATE tasks
            SET title = ?, description = ?, status = ?, updated_at = ?
            WHERE id = ?
            """.trimIndent(),
            task.title,
            task.description,
            task.status.name,
            now,
            task.id
        )

        return if (updatedCount > 0) task.copy(updatedAt = now) else null
    }

    fun updateStatus(id: Long, status: TaskStatus): Task? {
        val now = OffsetDateTime.now()
        val updatedCount = jdbcTemplate.update(
            "UPDATE tasks SET status = ?, updated_at = ? WHERE id = ?",
            status.name,
            now,
            id
        )

        return if (updatedCount > 0) findById(id) else null
    }

    fun deleteById(id: Long): Boolean {
        val deletedCount = jdbcTemplate.update("DELETE FROM tasks WHERE id = ?", id)
        return deletedCount > 0
    }

    fun count(status: TaskStatus?): Long {
        val sql = if (status != null) "SELECT COUNT(*) FROM tasks WHERE status = ?" else "SELECT COUNT(*) FROM tasks"
        return if (status != null) {
            jdbcTemplate.queryForObject(sql, Long::class.java, status.name)
        } else {
            jdbcTemplate.queryForObject(sql, Long::class.java)
        }
    }
}
