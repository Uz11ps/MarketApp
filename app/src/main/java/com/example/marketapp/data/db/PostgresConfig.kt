package com.example.marketapp.data.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.KotlinPlugin
import org.jdbi.v3.sqlobject.SqlObjectPlugin
import org.jdbi.v3.sqlobject.kotlin.KotlinSqlObjectPlugin
import java.util.concurrent.TimeUnit
import javax.sql.DataSource

/**
 * Конфигурация подключения к PostgreSQL базе данных
 */
object PostgresConfig {
    private const val DB_HOST = "localhost"
    private const val DB_PORT = 5433
    private const val DB_NAME = "MarketWillberis"
    private const val DB_USER = "postgres"
    private const val DB_PASSWORD = "123"
    
    private var dataSource: HikariDataSource? = null
    private var jdbiInstance: Jdbi? = null
    
    /**
     * Получение пула соединений с базой данных
     */
    @Synchronized
    fun getDataSource(): DataSource {
        if (dataSource == null) {
            val config = HikariConfig().apply {
                jdbcUrl = "jdbc:postgresql://$DB_HOST:$DB_PORT/$DB_NAME"
                username = DB_USER
                password = DB_PASSWORD
                driverClassName = "org.postgresql.Driver"
                
                // Настройки пула соединений
                maximumPoolSize = 10
                minimumIdle = 2
                idleTimeout = TimeUnit.MINUTES.toMillis(10)
                maxLifetime = TimeUnit.MINUTES.toMillis(30)
                connectionTimeout = TimeUnit.SECONDS.toMillis(30)
                leakDetectionThreshold = TimeUnit.SECONDS.toMillis(60)
                
                // Проверка соединений
                connectionTestQuery = "SELECT 1"
                
                // Дополнительные настройки
                addDataSourceProperty("cachePrepStmts", "true")
                addDataSourceProperty("prepStmtCacheSize", "250")
                addDataSourceProperty("prepStmtCacheSqlLimit", "2048")
            }
            
            dataSource = HikariDataSource(config)
        }
        
        return dataSource!!
    }
    
    /**
     * Получение экземпляра Jdbi для работы с базой данных
     */
    @Synchronized
    fun getJdbi(): Jdbi {
        if (jdbiInstance == null) {
            jdbiInstance = Jdbi.create(getDataSource()).apply {
                installPlugin(SqlObjectPlugin())
                installPlugin(KotlinPlugin())
                installPlugin(KotlinSqlObjectPlugin())
            }
        }
        
        return jdbiInstance!!
    }
    
    /**
     * Закрытие соединений с базой данных
     */
    fun close() {
        dataSource?.close()
        dataSource = null
        jdbiInstance = null
    }
} 