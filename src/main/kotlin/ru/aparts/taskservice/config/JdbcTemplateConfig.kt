package ru.aparts.taskservice.config

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.core.JdbcTemplate
import javax.sql.DataSource

@Configuration
open class JdbcTemplateConfig(private val dataSource: DataSource) {

    @Bean
    @Qualifier("myJdbcTemplate")
    open fun jdbcTemplate(): JdbcTemplate {
        return JdbcTemplate(dataSource)
    }
}
