package com.example.marketapp

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

object DatabaseHelper {
    private const val DB_URL = "jdbc:sqlserver://192.168.1.57:1433;databaseName=Market;encrypt=false;trustServerCertificate=true"
    private const val DB_USER = "market_user"  // Укажите созданного пользователя
    private const val DB_PASSWORD = "StrongPassword123"  // Укажите пароль пользователя

    fun getConnection(): Connection? {
        return try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver")
            DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)
        } catch (e: SQLException) {
            e.printStackTrace()
            null
        } catch (e: ClassNotFoundException) {
            e.printStackTrace()
            null
        }
    }
}
