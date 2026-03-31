package ru.aparts.taskservice.dto

import java.time.LocalDateTime

data class ValidationErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val errors: List<FieldError>,
    val timestamp: LocalDateTime
)
